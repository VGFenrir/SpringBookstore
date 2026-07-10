package org.example.repositories;

import org.example.models.Payment;

import java.util.List;
import java.util.Optional;

public interface PaymentsRepo {
    List<Payment> findAll();
    Optional<Payment> findById(String id);
    Optional<Payment> findByStripeSessionId(String stripeSessionId);
    Optional<Payment> findByOrderId(String orderId);
    Payment save(Payment payment);
}
