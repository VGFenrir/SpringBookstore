package org.example.repositories.JPA;

import org.example.models.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartsJpaRepo extends JpaRepository<Cart, String> {
    Optional<Cart> findByUserId(String userId);
}
