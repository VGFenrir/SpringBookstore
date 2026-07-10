package org.example.repositories.implementation;

import lombok.RequiredArgsConstructor;
import org.example.models.DTO.OrderInfo;
import org.example.models.Order;
import org.example.models.OrderStatus;
import org.example.repositories.JPA.OrdersJpaRepo;
import org.example.repositories.OrdersRepo;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class OrdersRepoAdapter implements OrdersRepo {

    private final OrdersJpaRepo delegate;

    @Override
    public List<OrderInfo> findByUserId(String userId) {
        return delegate.findByUserId(userId);
    }

    @Override
    public OrderInfo updateOrderStatus(String orderId, OrderStatus status) {
        Order order = delegate.findById(orderId).orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(status);

        return delegate.save(order).toDTO();
    }

    @Override
    public Optional<Order> findById(String orderId) {
        return delegate.findById(orderId);
    }

    @Override
    public Order push(Order order) {
        return delegate.save(order);
    }

    @Override
    public List<OrderInfo> findByUserIdAndPayment_Status(String id, String status) {
        return delegate.findByUserIdAndPayment_Status(id, status);
    }

    @Override
    public List<OrderInfo> findByUserIdAndStatusIn(String userId, List<String> statusList) {
        return delegate.findByUserIdAndStatusIn(userId,statusList);
    }
}
