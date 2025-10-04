package dev.portfolio.gw.web;

import dev.portfolio.gw.domain.OrderEntity;
import dev.portfolio.gw.dto.OrderDtos;
import dev.portfolio.gw.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping
    public OrderDtos.OrderRes create(@RequestBody @Valid OrderDtos.CreateOrderReq req) {
        OrderEntity o = orderService.create(req);
        return new OrderDtos.OrderRes(o.getId(), o.getAmount(), o.getCurrency(), o.getMerchantId(), o.getNotes(), o.getStatus());
    }

    @GetMapping("/{id}")
    public OrderDtos.OrderRes get(@PathVariable UUID id) {
        OrderEntity o = orderService.get(id);
        return new OrderDtos.OrderRes(o.getId(), o.getAmount(), o.getCurrency(), o.getMerchantId(), o.getNotes(), o.getStatus());
    }
}
