package com.restaurant.order_service.controller;

import com.restaurant.order_service.dto.OrderResponse;
import com.restaurant.order_service.dto.UpdateOrderStatusRequest;
import com.restaurant.order_service.entity.Order;
import com.restaurant.order_service.service.OrderQueryService;
import com.restaurant.order_service.service.OrderStatusService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/staff/orders")
@Tag(name = "Staff orders", description = "Kitchen list, status changes, cancel, and paid marking")
@SecurityRequirement(name = "bearerAuth")
public class StaffOrderController {

    private final OrderQueryService orderQueryService;
    private final OrderStatusService orderStatusService;

    public StaffOrderController(OrderQueryService orderQueryService, OrderStatusService orderStatusService) {
        this.orderQueryService = orderQueryService;
        this.orderStatusService = orderStatusService;
    }

    @GetMapping
    @Operation(summary = "List kitchen orders with optional branch and status filters")
    public Page<OrderResponse> listOrders(
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) Order.Status status,
            @PageableDefault(size = 10) Pageable pageable
    ) {
        return orderQueryService.listForStaff(branchId, status, pageable);
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "Get one kitchen order")
    public OrderResponse getOrder(@PathVariable Long orderId) {
        return orderQueryService.getForStaff(orderId);
    }

    @PatchMapping("/{orderId}/status")
    @Operation(summary = "Move a kitchen order to the next status")
    public OrderResponse updateStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody UpdateOrderStatusRequest request
    ) {
        return orderStatusService.updateStatus(orderId, request.status());
    }

    @PostMapping("/{orderId}/cancel")
    @Operation(summary = "Cancel a kitchen order")
    public OrderResponse cancelOrder(@PathVariable Long orderId) {
        return orderStatusService.cancelForStaff(orderId);
    }

    @PostMapping("/{orderId}/paid")
    @Operation(summary = "Mark a kitchen order paid")
    public OrderResponse markPaid(@PathVariable Long orderId) {
        return orderStatusService.markPaidForStaff(orderId);
    }
}
