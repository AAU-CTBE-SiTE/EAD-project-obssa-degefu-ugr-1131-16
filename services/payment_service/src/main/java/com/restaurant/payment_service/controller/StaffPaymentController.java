package com.restaurant.payment_service.controller;

import com.restaurant.payment_service.dto.PaymentResponse;
import com.restaurant.payment_service.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/staff/payments")
@Tag(name = "Staff payments", description = "Kitchen payment list and cash receive")
@SecurityRequirement(name = "bearerAuth")
public class StaffPaymentController {

    private final PaymentService paymentService;

    public StaffPaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping
    @Operation(summary = "List payments with an optional branch filter")
    public Page<PaymentResponse> list(
            @RequestParam(required = false) Long branchId,
            @PageableDefault(size = 10) Pageable pageable
    ) {
        return paymentService.listForStaff(branchId, pageable);
    }

    @GetMapping("/{paymentId}")
    @Operation(summary = "Get one payment")
    public PaymentResponse get(@PathVariable Long paymentId) {
        return paymentService.getForStaff(paymentId);
    }

    @GetMapping("/orders/{orderId}")
    @Operation(summary = "Get the payment for an order")
    public PaymentResponse getByOrder(@PathVariable Long orderId) {
        return paymentService.getForStaffByOrderId(orderId);
    }

    @PostMapping("/{paymentId}/receive")
    @Operation(summary = "Receive a cash payment")
    public PaymentResponse receiveCash(@PathVariable Long paymentId) {
        return paymentService.receiveCash(paymentId);
    }
}
