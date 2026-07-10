package org.example.repositories;

import org.example.models.DTO.OrderInfo;
import org.example.models.Order;
import org.example.models.OrderItem;
import org.example.models.OrderStatus;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OrdersRepo {
    List<OrderInfo> findByUserId(String userId);

    OrderInfo updateOrderStatus(String orderId, OrderStatus status);

    Optional<Order> findById(String orderId);

    Order push(Order order);

    List<OrderInfo> findByUserIdAndPayment_Status(String id, String pending);

    List<OrderInfo> findByUserIdAndStatusIn(String id, List<String> pending);
}
