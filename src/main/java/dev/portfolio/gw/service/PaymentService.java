package dev.portfolio.gw.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.portfolio.gw.domain.PaymentEntity;
import dev.portfolio.gw.dto.PaymentDtos;
import dev.portfolio.gw.repo.PaymentRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentRepo repo;
    private final OrderService orderService;
    private final WebhookService webhookService;
    private final ObjectMapper om = new ObjectMapper();

    public PaymentEntity create(PaymentDtos.CreatePaymentReq req) {
        var order = orderService.get(req.orderId());
        PaymentEntity p = PaymentEntity.builder()
                .orderId(req.orderId())
                .method(req.method())
                .status("CREATED")
                .amount(order.getAmount())
                .pspRef("PSP-" + UUID.randomUUID())
                .merchantWebhookUrl(req.merchantWebhookUrl())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        p = repo.save(p);

        // Simulate UPI Intent authorization asynchronously (instant success/failure demo)
        // For demo, authorize if amount is not ending with 13; otherwise fail.
        boolean success = (p.getAmount() % 100) != 13;
        try {
            Map<String, Object> payload = Map.of(
                    "event", success ? "payment.authorized" : "payment.failed",
                    "payment_id", p.getId().toString(),
                    "order_id", p.getOrderId().toString(),
                    "amount", p.getAmount(),
                    "method", p.getMethod(),
                    "psp_ref", p.getPspRef(),
                    "status", success ? "AUTHORIZED" : "FAILED",
                    "created_at", p.getCreatedAt().toString()
            );
            String json = om.writeValueAsString(payload);
            p.setStatus(success ? "AUTHORIZED" : "FAILED");
            p.setUpdatedAt(Instant.now());
            repo.save(p);

            if (success) orderService.markPaid(p.getOrderId());

            webhookService.enqueue(order.getMerchantId(),
                    success ? "payment.authorized" : "payment.failed",
                    json,
                    p.getMerchantWebhookUrl());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return p;
    }

    public PaymentEntity get(UUID id) {
        return repo.findById(id).orElseThrow();
    }
}
