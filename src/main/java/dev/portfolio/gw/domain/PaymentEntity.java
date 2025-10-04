package dev.portfolio.gw.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payments")
@Getter @Setter @Builder
@NoArgsConstructor @AllArgsConstructor
public class PaymentEntity {
    @Id
    @GeneratedValue
    private UUID id;

    private UUID orderId;
    private String method; // UPI_INTENT (for now)
    private String status; // CREATED, AUTHORIZED, FAILED
    private Long amount;
    private String pspRef;
    private String merchantWebhookUrl;

    private Instant createdAt;
    private Instant updatedAt;
}
