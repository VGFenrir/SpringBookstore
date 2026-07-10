package org.example.models.DTO;

public record BookInfo(String id, String name, String author, int year, String ISBN, int stock, int price) {
}
