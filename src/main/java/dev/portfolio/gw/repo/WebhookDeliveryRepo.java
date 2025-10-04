package dev.portfolio.gw.repo;

import dev.portfolio.gw.domain.WebhookDeliveryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface WebhookDeliveryRepo extends JpaRepository<WebhookDeliveryEntity, UUID> {
    List<WebhookDeliveryEntity> findByStatusAndNextAttemptAtBefore(String status, Instant before);
}
