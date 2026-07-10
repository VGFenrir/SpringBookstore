package org.example.repositories.implementation;

import lombok.RequiredArgsConstructor;
import org.example.models.Payment;
import org.example.repositories.JPA.PaymentsJpaRepo;
import org.example.repositories.PaymentsRepo;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class PaymentsRepoAdapter implements PaymentsRepo {
    private final PaymentsJpaRepo delegate;

    @Override
    public List<Payment> findAll() {
        return delegate.findAll();
    }

    @Override
    public Optional<Payment> findById(String id) {
        return delegate.findById(id);
    }

    @Override
    public Optional<Payment> findByStripeSessionId(String stripeSessionId) {
        return delegate.findByStripeSessionId(stripeSessionId);
    }

    @Override
    public Optional<Payment> findByOrderId(String orderId) {
        return delegate.findByOrder_Id(orderId);
    }

    @Override
    public Payment save(Payment payment) {
        return delegate.save(payment);
    }
}
