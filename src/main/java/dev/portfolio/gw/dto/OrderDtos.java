package dev.portfolio.gw.dto;

import jakarta.validation.constraints.*;
import java.util.UUID;

public class OrderDtos {
    public record CreateOrderReq(
        @NotNull Long amount,
        @NotBlank String currency,
        @NotBlank String merchantId,
        String notes
    ) {}

    public record OrderRes(
        UUID id, Long amount, String currency, String merchantId, String notes, String status
    ) {}
}
