package com.restaurant.order_service.controller;

import com.restaurant.order_service.dto.OrderResponse;
import com.restaurant.order_service.dto.PlaceOrderRequest;
import com.restaurant.order_service.service.OrderPlacementService;
import com.restaurant.order_service.service.OrderQueryService;
import com.restaurant.order_service.service.OrderStatusService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderPlacementService orderPlacementService;
    private final OrderQueryService orderQueryService;
    private final OrderStatusService orderStatusService;

    public OrderController(
            OrderPlacementService orderPlacementService,
            OrderQueryService orderQueryService,
            OrderStatusService orderStatusService
    ) {
        this.orderPlacementService = orderPlacementService;
        this.orderQueryService = orderQueryService;
        this.orderStatusService = orderStatusService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse placeOrder(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody PlaceOrderRequest request) {
        return orderPlacementService.place(jwt, request);
    }

    @GetMapping
    public Page<OrderResponse> listMyOrders(
            @AuthenticationPrincipal Jwt jwt,
            @PageableDefault(size = 10) Pageable pageable
    ) {
        return orderQueryService.listMine(jwt, pageable);
    }

    @GetMapping("/{orderId}")
    public OrderResponse getMyOrder(@AuthenticationPrincipal Jwt jwt, @PathVariable Long orderId) {
        return orderQueryService.getMine(jwt, orderId);
    }

    @PostMapping("/{orderId}/cancel")
    public OrderResponse cancelMyOrder(@AuthenticationPrincipal Jwt jwt, @PathVariable Long orderId) {
        return orderStatusService.cancelMine(jwt, orderId);
    }

    @PostMapping("/{orderId}/paid")
    public OrderResponse markPaid(@AuthenticationPrincipal Jwt jwt, @PathVariable Long orderId) {
        return orderStatusService.markPaidForCustomer(jwt, orderId);
    }
}
