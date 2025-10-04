package dev.portfolio.gw.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "orders")
@Getter @Setter @Builder
@NoArgsConstructor @AllArgsConstructor
public class OrderEntity {
    @Id
    @GeneratedValue
    private UUID id;

    private Long amount; // in minor units (paise)
    private String currency;
    private String merchantId;
    private String notes;
    private String status; // CREATED, PAID, FAILED

    private Instant createdAt;
}
