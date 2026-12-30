package com.restaurant.order_service.controller;

import com.restaurant.order_service.dto.OrderResponse;
import com.restaurant.order_service.security.InternalSecretVerifier;
import com.restaurant.order_service.service.OrderStatusService;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Hidden
@RestController
@RequestMapping("/api/v1/internal/orders")
public class InternalOrderController {

    private final OrderStatusService orderStatusService;
    private final InternalSecretVerifier internalSecretVerifier;

    public InternalOrderController(
            OrderStatusService orderStatusService,
            InternalSecretVerifier internalSecretVerifier
    ) {
        this.orderStatusService = orderStatusService;
        this.internalSecretVerifier = internalSecretVerifier;
    }

    @PostMapping("/{orderId}/paid")
    public OrderResponse markPaid(
            @RequestHeader(value = "X-Internal-Secret", required = false) String internalSecret,
            @PathVariable Long orderId
    ) {
        internalSecretVerifier.require(internalSecret);
        return orderStatusService.markPaidInternal(orderId);
    }
}
