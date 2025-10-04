package dev.portfolio.gw.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "webhook_deliveries")
@Getter @Setter @Builder
@NoArgsConstructor @AllArgsConstructor
public class WebhookDeliveryEntity {
    @Id
    @GeneratedValue
    private UUID id;

    private String merchantId;
    private String eventType; // payment.authorized, payment.failed
    @Lob
    private String payload;

    private String targetUrl;
    private Integer attempt;
    private String status; // PENDING, SENT, FAILED
    private Instant nextAttemptAt;
    private String signature;
    private String lastError;
}
