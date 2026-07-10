package org.example.repositories;

import org.example.models.Role;
import org.example.models.User;

import java.util.List;
import java.util.Optional;

public interface UsersRepo {
    List<User> findAll();
    Optional<User> findById(String id);
    Optional<User> findByUsername(String username);
    User save(User user);
    void remove(User user);
}
