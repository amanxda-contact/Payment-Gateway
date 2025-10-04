package dev.portfolio.gw.repo;

import dev.portfolio.gw.domain.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OrderRepo extends JpaRepository<OrderEntity, UUID> {}
