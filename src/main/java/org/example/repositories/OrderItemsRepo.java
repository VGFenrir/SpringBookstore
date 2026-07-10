package org.example.repositories;

import org.example.models.DTO.OrderItemInfo;
import org.example.models.OrderItem;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemsRepo {
    List<OrderItemInfo> findByOrderId(String orderId);

    List<OrderItem> push(List<OrderItem> orderItems);

    boolean existsByBookId(String id);
}
