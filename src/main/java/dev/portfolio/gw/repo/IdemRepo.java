package dev.portfolio.gw.repo;

import dev.portfolio.gw.domain.IdempotencyKeyEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IdemRepo extends JpaRepository<IdempotencyKeyEntity, Long> {
    Optional<IdempotencyKeyEntity> findByIdempotencyKeyAndScope(String idempotencyKey, String scope);
}
