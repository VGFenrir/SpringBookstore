package org.example.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.sql.Timestamp;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "Payments")
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @OneToOne
    @JoinColumn(name="order_id")
    @JsonIgnore
    private Order order;

    private long amount;
    private String currency;
    private String stripeSessionId;
    private PaymentStatus status;
    private String createdAt;
    private String paidAt;
}
