package org.example.services;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.models.*;
import org.example.models.DTO.*;
import org.example.repositories.OrderItemsRepo;
import org.example.repositories.OrdersRepo;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class OrderManagementService {
    private final OrdersRepo ordersRepo;
    private final OrderItemsRepo orderItemsRepo;
    private final PaymentManagementService paymentManagementService;
    private final CartManagementService cartManagementService;
    private final BookManagementService bookManagementService;


    public List<OrderItemInfo> getOrderItems(String orderId) {
        return orderItemsRepo.findByOrderId(orderId);
    }

    private OrderItem orderItemFromCartItem(CartItem cartItem , Order order){
        Book book = cartItem.getBook();
        return OrderItem.builder()
                .id(null)
                .order(order)
                .book(book)
                .quantity(cartItem.getQuantity())
                .priceAtPurchase(book.getPrice())
                .build();
    }

    private List<OrderItem> createOrderItems(Order order, List<CartItemInfo> cartItems, Cart cart){
        List<OrderItem> orderItems = new ArrayList<>();
        List<String> bookIds = new ArrayList<>();
        for(CartItemInfo cartItem: cartItems){
            bookIds.add(cartItem.bookId());
        }

        List<Book> books = bookManagementService.getAllById(bookIds);
        Map<String,Book> bookMap = books.stream().collect(Collectors.toMap(Book::getId, book -> book));

        for(CartItemInfo cartItemInfo: cartItems){
            Book book = bookMap.get(cartItemInfo.bookId());
            if(book == null) throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "There is a book id in cart which is not present in the database");
            if(book.getStock() - cartItemInfo.quantity() < 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "There are not enough books in stock");
            CartItem cartItem = cartItemInfo.toCartItem(cart,book);
            orderItems.add(orderItemFromCartItem(cartItem,order));
            book.setStock(book.getStock() - cartItem.getQuantity());
            //bookManagementService.setQuantity(book.getId(), book.getStock() - cartItem.getQuantity());
        }
        return orderItemsRepo.push(orderItems);
    }

    public Optional<Order> createOrderFromCart(Cart cart) {
        List<CartItemInfo> cartItems = cartManagementService.getCartItems(cart.getId());
        if(cartItems.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No items in cart");

        Order order = Order.builder()
                .id(null)
                .user(cart.getUser())
                .payment(null)
                .date(LocalDate.now().toString())
                .status(OrderStatus.PENDING)
                .build();

        if(ordersRepo.push(order) == null) throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong while creating order from cart");
        List<OrderItem> orderItems = createOrderItems(order,cartItems,cart);
        if(orderItems.isEmpty()) throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong while creating order items");
        return Optional.of(order);
    }

    public List<OrderInfo> getOrdersByUserId(String userId) {
        return ordersRepo.findByUserId(userId);
    }

    public OrderInfo updateOrderStatus(String orderId, String status) {
        try {
            String statusHigh = status.toUpperCase();
            OrderStatus orderStatus = OrderStatus.valueOf(statusHigh);
            return ordersRepo.updateOrderStatus(orderId, orderStatus);
        }
        catch(IllegalArgumentException e){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unrecognized status");
        }
    }

    public Optional<Order> getOrderById(String orderId) {
        return ordersRepo.findById(orderId);
    }

    public String checkoutOrder(Order order, String userId) {
        validateOrder(userId, order);
        if(order.getPayment() != null && !order.getPayment().getStatus().equals(PaymentStatus.FAILED)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Payment already assigned to the order");
        return paymentManagementService.createCheckoutSession(order);
    }
    
    private void validateOrder(String userId, Order order){
        if(!order.getUser().getId().equals(userId)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "The order is not associated with the user");
    }
}
