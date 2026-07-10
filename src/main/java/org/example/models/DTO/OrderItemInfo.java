package org.example.models.DTO;

public record OrderItemInfo(String id, String orderId, String bookId, int quantity, int priceAtPurchase) {
}
