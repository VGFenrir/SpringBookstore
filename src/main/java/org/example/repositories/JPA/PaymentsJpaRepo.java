package org.example.repositories.JPA;

import org.example.models.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentsJpaRepo extends JpaRepository<Payment,String> {
    Optional<Payment> findByStripeSessionId(String stripeSessionId);
    Optional<Payment>findByOrder_Id(String orderId);
}
