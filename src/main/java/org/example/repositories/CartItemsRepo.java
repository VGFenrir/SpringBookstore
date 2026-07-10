package org.example.repositories;

import org.example.models.CartItem;
import org.example.models.DTO.CartItemInfo;

import java.util.List;
import java.util.Optional;

public interface CartItemsRepo {
    Optional<CartItem> findById(String cartItemId);

    void remove(CartItem cartItem);

    void clearCart(String cartId);

    CartItem updateQuantity(String cartItemId, int quantity);

    List<CartItemInfo> findByCartId(String cartId);

    CartItem addToCart(CartItem cartItem);

    Optional<CartItem> findByCartIdAndBookId(String id, String s);

    boolean existsByBookId(String id);
}
