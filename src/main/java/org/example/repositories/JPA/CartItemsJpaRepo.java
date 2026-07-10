package org.example.repositories.JPA;

import org.example.models.CartItem;
import org.example.models.DTO.CartItemInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CartItemsJpaRepo extends JpaRepository<CartItem, String> {
    List<CartItemInfo> findByCartId(String cartId);

    Optional<CartItem> findByCartIdAndBookId(String cartId, String bookId);

    @Modifying
    @Query("delete from CartItem c where c.cart.id = ?1")
    void deleteWhereCartId(String cartId);

    List<CartItem> findByBookId(String bookId);

    boolean existsByBookId(String id);
}
