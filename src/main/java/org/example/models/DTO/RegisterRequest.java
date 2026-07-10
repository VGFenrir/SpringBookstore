package org.example.models.DTO;

public record RegisterRequest(String login, String password, String name, String surname, String dateOfBirth) {
}
