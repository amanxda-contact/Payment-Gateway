package dev.portfolio.gw.repo;

import dev.portfolio.gw.domain.PaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PaymentRepo extends JpaRepository<PaymentEntity, UUID> {}
