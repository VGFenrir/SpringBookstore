package org.example.models;

import jakarta.persistence.*;
import lombok.*;
import org.example.models.DTO.CartInfo;

import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "Cart")
@AllArgsConstructor
@NoArgsConstructor
public class Cart {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    public CartInfo toDTO() {
        String id = this.id;
        return  new CartInfo(id,this.user.getId());
    }
}
