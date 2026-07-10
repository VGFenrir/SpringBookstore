package org.example.repositories;

import org.example.models.Cart;
import org.example.models.CartItem;
import org.example.models.User;

import java.util.Optional;

public interface CartRepo {
    Optional<Cart> findByUserId(String userId);

    Cart createCart(Cart cart);
}
