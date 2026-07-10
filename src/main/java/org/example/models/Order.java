package org.example.models;

import jakarta.persistence.*;
import lombok.*;
import org.example.models.DTO.OrderInfo;


@Getter
@Setter
@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "Orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    @OneToOne(mappedBy = "order",cascade = CascadeType.ALL)
    private Payment payment;
    private String date;
    private OrderStatus status;

    public OrderInfo toDTO() {
        String paymentId  = payment == null ? null : payment.getId();
        return new OrderInfo(this.id,this.user.getId(), paymentId, this.date, this.status);
    }
}
