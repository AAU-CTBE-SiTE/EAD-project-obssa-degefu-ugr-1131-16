package com.restaurant.payment_service.controller;

import com.restaurant.payment_service.dto.PaymentResponse;
import com.restaurant.payment_service.service.PaymentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/staff/payments")
public class StaffPaymentController {

    private final PaymentService paymentService;

    public StaffPaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping
    public List<PaymentResponse> list(@RequestParam(required = false) Long branchId) {
        return paymentService.listForStaff(branchId);
    }

    @GetMapping("/{paymentId}")
    public PaymentResponse get(@PathVariable Long paymentId) {
        return paymentService.getForStaff(paymentId);
    }

    @GetMapping("/orders/{orderId}")
    public PaymentResponse getByOrder(@PathVariable Long orderId) {
        return paymentService.getForStaffByOrderId(orderId);
    }

    @PostMapping("/{paymentId}/receive")
    public PaymentResponse receiveCash(@PathVariable Long paymentId) {
        return paymentService.receiveCash(paymentId);
    }
}
