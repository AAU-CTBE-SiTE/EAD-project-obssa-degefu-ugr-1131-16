package com.restaurant.order_service.controller;

import com.restaurant.order_service.dto.OrderResponse;
import com.restaurant.order_service.entity.Order;
import com.restaurant.order_service.service.OrderQueryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/staff/orders")
public class StaffOrderController {

    private final OrderQueryService orderQueryService;

    public StaffOrderController(OrderQueryService orderQueryService) {
        this.orderQueryService = orderQueryService;
    }

    @GetMapping
    public List<OrderResponse> listOrders(
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) Order.Status status
    ) {
        return orderQueryService.listForStaff(branchId, status);
    }

    @GetMapping("/{orderId}")
    public OrderResponse getOrder(@PathVariable Long orderId) {
        return orderQueryService.getForStaff(orderId);
    }
}
