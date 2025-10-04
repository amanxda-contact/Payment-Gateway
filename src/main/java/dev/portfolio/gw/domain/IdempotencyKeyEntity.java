package dev.portfolio.gw.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "idempotency_keys", uniqueConstraints = @UniqueConstraint(columnNames = {"idempotencyKey","scope"}))
@Getter @Setter @Builder
@NoArgsConstructor @AllArgsConstructor
public class IdempotencyKeyEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String idempotencyKey;
    private String scope; // e.g., PAYMENTS_CREATE:orderId
    @Lob
    private String responseJson;
    private Instant createdAt;
}
