package dev.portfolio.gw.service;

import dev.portfolio.gw.domain.OrderEntity;
import dev.portfolio.gw.dto.OrderDtos;
import dev.portfolio.gw.repo.OrderRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepo orderRepo;

    public OrderEntity create(OrderDtos.CreateOrderReq req) {
        OrderEntity o = OrderEntity.builder()
                .amount(req.amount())
                .currency(req.currency())
                .merchantId(req.merchantId())
                .notes(req.notes())
                .status("CREATED")
                .createdAt(Instant.now())
                .build();
        return orderRepo.save(o);
    }

    public OrderEntity get(java.util.UUID id) {
        return orderRepo.findById(id).orElseThrow();
    }

    public void markPaid(java.util.UUID id) {
        OrderEntity o = get(id);
        o.setStatus("PAID");
        orderRepo.save(o);
    }

    public Long amountOf(java.util.UUID id) {
        return get(id).getAmount();
    }
}
