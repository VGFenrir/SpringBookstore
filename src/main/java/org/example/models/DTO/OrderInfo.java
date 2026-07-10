package org.example.models.DTO;

import org.example.models.OrderStatus;

public record OrderInfo(String id, String userId, String paymentId, String date, OrderStatus status ) {
}
