package org.example.services;

import com.stripe.Stripe;
import com.stripe.exception.EventDataObjectDeserializationException;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.models.*;
import org.example.models.DTO.OrderItemInfo;
import org.example.repositories.OrderItemsRepo;
import org.example.repositories.OrdersRepo;
import org.example.repositories.PaymentsRepo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class PaymentManagementService {

    private final OrdersRepo ordersRepo;
    private final PaymentsRepo paymentsRepo;
    private final OrderItemsRepo orderItemsRepo;
    private final BookManagementService bookManagementService;

    @Value("${stripe.api-key}")
    private String apiKey;

    @Value("${stripe.webhook-secret}")
    private String webhookSecret;

    @Value("${stripe.success-url}")
    private String successUrl;

    @Value("${stripe.cancel-url}")
    private String cancelUrl;

    @PostConstruct
    public void initStripe(){
        Stripe.apiKey = this.apiKey;
    }

    public String createCheckoutSession(String orderId){
        Order order = ordersRepo.findById(orderId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Bad order ID"));
        return createCheckoutSession(order);
    }

    public String createCheckoutSession(Order order){
        if(order.getPayment() != null && !order.getPayment().getStatus().equals(PaymentStatus.FAILED)) throw new ResponseStatusException(HttpStatus.CONFLICT, "There is a payment assigned for this order");
        //Stripe.apiKey = apiKey;
        long amount = getFinalPrice(order);

        SessionCreateParams.LineItem.PriceData.ProductData productData = SessionCreateParams.LineItem.PriceData.ProductData.builder().setName("Book order: "+order.getId()).build();
        SessionCreateParams.LineItem.PriceData priceData = SessionCreateParams.LineItem.PriceData.builder().setCurrency("pln").setUnitAmount(amount).setProductData(productData).build();
        SessionCreateParams.LineItem lineItem = SessionCreateParams.LineItem.builder().setQuantity(1L).setPriceData(priceData).build();
        SessionCreateParams params = SessionCreateParams.builder().setMode(SessionCreateParams.Mode.PAYMENT).setSuccessUrl(successUrl).setCancelUrl(cancelUrl).addLineItem(lineItem).putMetadata("orderId", order.getId()).build();

        try {
            Session session = Session.create(params);

            Payment payment = paymentsRepo.findByOrderId(order.getId()).orElseGet(() -> Payment.builder().id(null).order(order).createdAt(LocalDateTime.now().toString()).build());

            payment.setAmount(amount);
            payment.setCurrency("pln");
            payment.setStripeSessionId(session.getId());
            payment.setStatus(PaymentStatus.PENDING);

            paymentsRepo.save(payment);
            return session.getUrl();
        } catch (StripeException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Stripe checkout returned an error: "+e.getCause());
        }
    }

    private Long getFinalPrice(Order order){
        List<OrderItemInfo> orderItems = new ArrayList<>();
        orderItems = orderItemsRepo.findByOrderId(order.getId());
        if(orderItems.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No items in order");

        long price = 0;
        for(OrderItemInfo orderItem : orderItems){
            price += (long) orderItem.priceAtPurchase() * orderItem.quantity();
        }
        return price;
    }

    public void handleWebhook(String payload, String signature){
        //Stripe.apiKey = apiKey;
        Event event;

        try{
            event = Webhook.constructEvent(payload,signature,webhookSecret);
        }
        catch (SignatureVerificationException e){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Bad Stripe webhook signature");
        }

        switch(event.getType()){
            case "checkout.session.completed":
                handlePaymentSuccess(event);
                break;
            case "checkout.session.expired":
                handlePaymentExpired(event);
                break;
            default:
                return;
        }
    }

    private void handlePaymentSuccess(Event event){
        Session session;

        if(event.getDataObjectDeserializer().getObject().isPresent()){
            session = (Session) event.getDataObjectDeserializer().getObject().get();
        }
        else{
            try {
                session = (Session) event.getDataObjectDeserializer().deserializeUnsafe();
            }
            catch(EventDataObjectDeserializationException e){
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Cannot read Stripe session");
            }
        }
        String stripeSessionId = session.getId();

        Payment payment = paymentsRepo.findByStripeSessionId(stripeSessionId).orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Cannot find payment associated with Stripe session"));

        if(payment.getStatus() == PaymentStatus.PAID){
            return;
        }
        payment.setStatus(PaymentStatus.PAID);
        ordersRepo.updateOrderStatus(payment.getOrder().getId(),OrderStatus.PAID);
        payment.setPaidAt(LocalDateTime.now().toString());
        paymentsRepo.save(payment);
    }

    private void handlePaymentExpired(Event event){
        Session session;

        if(event.getDataObjectDeserializer().getObject().isPresent()){
            session = (Session) event.getDataObjectDeserializer().getObject().get();
        }
        else{
            try {
                session = (Session) event.getDataObjectDeserializer().deserializeUnsafe();
            }
            catch(EventDataObjectDeserializationException e){
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Cannot read Stripe session");
            }
        }
        String stripeSessionId = session.getId();

        Payment payment = paymentsRepo.findByStripeSessionId(stripeSessionId).orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Cannot find payment associated with Stripe session"));

        if(payment.getStatus() != PaymentStatus.PENDING){
            return;
        }
        payment.setStatus(PaymentStatus.FAILED);
        ordersRepo.updateOrderStatus(payment.getOrder().getId(),OrderStatus.FAILED);
        paymentsRepo.save(payment);


        List<OrderItemInfo> orderItems = orderItemsRepo.findByOrderId(payment.getOrder().getId());
        List<String> booksIds = new ArrayList<>();
        for(OrderItemInfo orderItem: orderItems){
            booksIds.add(orderItem.bookId());
        }
        List<Book> books = bookManagementService.getAllById(booksIds);
        Map<String,Book> bookMap = books.stream().collect(Collectors.toMap(Book::getId, book -> book));

        for(OrderItemInfo orderItemInfo: orderItems) {
            Book book = bookMap.get(orderItemInfo.bookId());
            if(book != null) book.setStock(book.getStock() + orderItemInfo.quantity());
        }
    }
}
