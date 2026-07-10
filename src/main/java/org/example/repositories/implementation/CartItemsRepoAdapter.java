package org.example.repositories.implementation;

import lombok.RequiredArgsConstructor;
import org.example.models.CartItem;
import org.example.models.DTO.CartItemInfo;
import org.example.repositories.CartItemsRepo;
import org.example.repositories.JPA.CartItemsJpaRepo;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CartItemsRepoAdapter implements CartItemsRepo {
    private final CartItemsJpaRepo delegate;

    @Override
    public Optional<CartItem> findById(String cartItemId) {
        return delegate.findById(cartItemId);
    }

    @Override
    public void remove(CartItem cartItem) {
        delegate.delete(cartItem);
    }

    @Override
    public void clearCart(String cartId) {
        delegate.deleteWhereCartId(cartId);
    }

    @Override
    public CartItem updateQuantity(String cartItemId, int quantity) {
        CartItem item = delegate.findById(cartItemId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));
        item.setQuantity(quantity);
        return delegate.save(item);
    }

    @Override
    public List<CartItemInfo> findByCartId(String cartId) {
        return delegate.findByCartId(cartId);
    }

    @Override
    public CartItem addToCart(CartItem cartItem) {
        return delegate.save(cartItem);
    }

    @Override
    public Optional<CartItem> findByCartIdAndBookId(String cartId, String bookId) {
        return delegate.findByCartIdAndBookId(cartId,bookId);
    }

    @Override
    public boolean existsByBookId(String id) {
        return delegate.existsByBookId(id);
    }
}
