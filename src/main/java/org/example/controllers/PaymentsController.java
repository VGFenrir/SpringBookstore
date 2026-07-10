package org.example.controllers;

import com.stripe.Stripe;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.example.services.PaymentManagementService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("api/payments")
@RequiredArgsConstructor
public class PaymentsController {
    private final PaymentManagementService paymentManagementService;

    @PostMapping("/checkout/{orderId}")
    public ResponseEntity<Map<String,String>> createCheckoutSession(@PathVariable String orderId){
        String url = paymentManagementService.createCheckoutSession(orderId);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("url", url));
    }

    @GetMapping("/success")
    public ResponseEntity<String> paymentSuccess(@RequestParam(value = "session_id") String sessionId){
        return ResponseEntity.ok("Thank you for your patronage!\nThe payment is being processed on our server right now.");
    }

    @PostMapping("/webhook")
    public ResponseEntity<Void> handleWebhook(@RequestBody String payload, @RequestHeader("Stripe-Signature") String signature){
        paymentManagementService.handleWebhook(payload,signature);
        return ResponseEntity.ok().build();
    }
}
