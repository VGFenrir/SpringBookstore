package org.example.repositories.implementation;

import lombok.RequiredArgsConstructor;
import org.example.models.Cart;
import org.example.repositories.CartRepo;
import org.example.repositories.JPA.CartsJpaRepo;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CartsRepoAdapter implements CartRepo {
    private final CartsJpaRepo delegate;

    @Override
    public Optional<Cart> findByUserId(String userId) {
        return delegate.findByUserId(userId);
    }

    @Override
    public Cart createCart(Cart cart) {
        return delegate.save(cart);
    }
}
