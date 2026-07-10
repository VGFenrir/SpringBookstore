package org.example.models.DTO;

import org.example.models.Role;
import org.example.models.User;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.sql.Timestamp;
import java.util.Set;
import java.util.UUID;

public record UserInfo(String id, String username, String password, String name, String surname, String dateOfBirth, String dateOfJoining, Set<Role> roles) {
    public User toUser(PasswordEncoder passwordEncoder){
        return User.builder()
                .id(id)
                .username(username)
                .passwordHash(passwordEncoder.encode(password))
                .name(name)
                .surname(surname)
                .dateOfBirth(dateOfBirth)
                .dateOfJoining(dateOfJoining)
                .roles(roles)
                .build();
    }
}
