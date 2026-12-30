package com.restaurant.order_service.controller;

import com.restaurant.order_service.dto.OrderResponse;
import com.restaurant.order_service.dto.PlaceOrderRequest;
import com.restaurant.order_service.service.OrderPlacementService;
import com.restaurant.order_service.service.OrderQueryService;
import com.restaurant.order_service.service.OrderStatusService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
@Tag(name = "Customer orders", description = "Place, list, read, cancel, and mark a customer order paid")
@SecurityRequirement(name = "bearerAuth")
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
    @Operation(summary = "Place a pickup or delivery order")
    public ResponseEntity<OrderResponse> placeOrder(
            @AuthenticationPrincipal Jwt jwt,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody PlaceOrderRequest request
    ) {
        var result = orderPlacementService.place(jwt, request, idempotencyKey);
        HttpStatus status = result.created() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(result.order());
    }

    @GetMapping
    @Operation(summary = "List the current customer's orders")
    public Page<OrderResponse> listMyOrders(
            @AuthenticationPrincipal Jwt jwt,
            @PageableDefault(size = 10) Pageable pageable
    ) {
        return orderQueryService.listMine(jwt, pageable);
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "Get one of the current customer's orders")
    public OrderResponse getMyOrder(@AuthenticationPrincipal Jwt jwt, @PathVariable Long orderId) {
        return orderQueryService.getMine(jwt, orderId);
    }

    @PostMapping("/{orderId}/cancel")
    @Operation(summary = "Cancel one of the current customer's orders")
    public OrderResponse cancelMyOrder(@AuthenticationPrincipal Jwt jwt, @PathVariable Long orderId) {
        return orderStatusService.cancelMine(jwt, orderId);
    }

    @PostMapping("/{orderId}/paid")
    @Operation(summary = "Mark one of the current customer's orders paid")
    public OrderResponse markPaid(@AuthenticationPrincipal Jwt jwt, @PathVariable Long orderId) {
        return orderStatusService.markPaidForCustomer(jwt, orderId);
    }
}
