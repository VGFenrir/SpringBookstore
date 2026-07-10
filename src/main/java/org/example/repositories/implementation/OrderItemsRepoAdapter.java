package org.example.repositories.implementation;

import lombok.RequiredArgsConstructor;
import org.example.models.DTO.OrderItemInfo;
import org.example.models.OrderItem;
import org.example.models.OrderStatus;
import org.example.repositories.JPA.OrderItemsJpaRepo;
import org.example.repositories.OrderItemsRepo;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class OrderItemsRepoAdapter implements OrderItemsRepo {

    private final OrderItemsJpaRepo delegate;

    @Override
    public List<OrderItemInfo> findByOrderId(String orderId) {
        return delegate.findByOrderId(orderId);
    }

    @Override
    public List<OrderItem> push(List<OrderItem> orderItems) {
        return delegate.saveAll(orderItems);
    }

    @Override
    public boolean existsByBookId(String id) {
        return delegate.existsByBookId(id);
    }
}
