package dev.portfolio.gw.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.portfolio.gw.domain.PaymentEntity;
import dev.portfolio.gw.dto.PaymentDtos;
import dev.portfolio.gw.service.IdempotencyService;
import dev.portfolio.gw.service.PaymentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final IdempotencyService idem;
    private final ObjectMapper om = new ObjectMapper();

    @PostMapping
    public ResponseEntity<?> create(@RequestBody @Valid PaymentDtos.CreatePaymentReq req,
                                    HttpServletRequest http) throws Exception {
        String idemKey = Optional.ofNullable(http.getHeader("Idempotency-Key"))
                .orElseThrow(() -> new IllegalArgumentException("Idempotency-Key header is required"));
        String scope = "PAYMENTS_CREATE:" + req.orderId();

        var cached = idem.findResponse(idemKey, scope);
        if (cached.isPresent()) {
            return ResponseEntity.ok(om.readValue(cached.get(), Map.class));
        }

        PaymentEntity p = paymentService.create(req);
        Map<String, Object> res = Map.of(
                "id", p.getId().toString(),
                "orderId", p.getOrderId().toString(),
                "method", p.getMethod(),
                "status", p.getStatus(),
                "amount", p.getAmount(),
                "pspRef", p.getPspRef()
        );
        idem.saveResponse(idemKey, scope, res);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/{id}")
    public PaymentDtos.PaymentRes get(@PathVariable UUID id) {
        PaymentEntity p = paymentService.get(id);
        return new PaymentDtos.PaymentRes(p.getId(), p.getOrderId(), p.getMethod(), p.getStatus(), p.getAmount(), p.getPspRef());
    }
}
