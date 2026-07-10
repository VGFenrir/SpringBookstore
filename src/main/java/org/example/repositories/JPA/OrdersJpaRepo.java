package org.example.repositories.JPA;

import org.example.models.DTO.OrderInfo;
import org.example.models.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface OrdersJpaRepo extends JpaRepository<Order,String> {
    List<OrderInfo> findByUserId(String userId);
    
    List<OrderInfo> findByUserIdAndPayment_Status(String id, String status);

    List<OrderInfo> findByUserIdAndStatusIn(String userId, List<String> statusList);
}
