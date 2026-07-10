package org.example.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.models.DTO.CartItemInfo;

import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "CartItems")
@AllArgsConstructor
@NoArgsConstructor
public class CartItem {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    @ManyToOne
    @JoinColumn(name = "cart_id")
    private Cart cart;
    @ManyToOne
    @JoinColumn(name = "book_id")
    private Book book;
    private int quantity;

    public CartItemInfo toDTO() {
        String id = this.id;
        return new CartItemInfo(id, cart.getId(), book.getId(), quantity);
    }
}
