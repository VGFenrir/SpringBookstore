package org.example.repositories.JPA;

import org.example.models.DTO.OrderItemInfo;
import org.example.models.OrderItem;
import org.example.models.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderItemsJpaRepo extends JpaRepository<OrderItem, String> {
    List<OrderItemInfo> findByOrderId(String orderId);

    List<OrderItem> findByBookIdAndOrder_StatusIs(String id, OrderStatus orderStatus);

    boolean existsByBookId(String id);
}
