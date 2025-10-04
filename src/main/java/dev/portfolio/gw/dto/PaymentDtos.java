package dev.portfolio.gw.dto;

import jakarta.validation.constraints.*;
import java.util.UUID;

public class PaymentDtos {
    public record CreatePaymentReq(
        @NotNull UUID orderId,
        @NotBlank String method, // UPI_INTENT
        String vpa,
        @NotBlank String merchantWebhookUrl
    ) {}

    public record PaymentRes(
        UUID id, UUID orderId, String method, String status, Long amount, String pspRef
    ) {}
}
