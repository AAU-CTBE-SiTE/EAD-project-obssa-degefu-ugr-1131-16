package com.restaurant.payment_service.service;

import com.restaurant.payment_service.client.OrderClient;
import com.restaurant.payment_service.dto.CreatePaymentResult;
import com.restaurant.payment_service.dto.PaymentResponse;
import com.restaurant.payment_service.entity.Payment;
import com.restaurant.payment_service.repository.PaymentRepository;
import com.restaurant.payment_service.security.AccessTokenResolver;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class PaymentWriter {

    private final PaymentRepository paymentRepository;
    private final OrderClient orderClient;
    private final AccessTokenResolver accessTokenResolver;

    public PaymentWriter(
            PaymentRepository paymentRepository,
            OrderClient orderClient,
            AccessTokenResolver accessTokenResolver
    ) {
        this.paymentRepository = paymentRepository;
        this.orderClient = orderClient;
        this.accessTokenResolver = accessTokenResolver;
    }

    @Transactional
    public CreatePaymentResult saveNew(Payment payment) {
        Payment saved = paymentRepository.saveAndFlush(payment);
        if (saved.getStatus() == Payment.Status.PAID) {
            notifyOrderPaidAfterCommit(saved.getOrderId());
        }
        return new CreatePaymentResult(PaymentResponse.from(saved), true);
    }

    @Transactional
    public Payment markPaid(Payment payment) {
        Payment saved = paymentRepository.saveAndFlush(payment);
        notifyOrderPaidAfterCommit(saved.getOrderId());
        return saved;
    }

    @Transactional
    public Payment markPaidFromWebhook(Payment payment) {
        Payment saved = paymentRepository.saveAndFlush(payment);
        Long orderId = saved.getOrderId();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                orderClient.markPaidInternal(orderId);
            }
        });
        return saved;
    }

    @Transactional
    public Payment markFailed(Payment payment) {
        return paymentRepository.saveAndFlush(payment);
    }

    private void notifyOrderPaidAfterCommit(Long orderId) {
        String accessToken = accessTokenResolver.currentToken();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                orderClient.markPaidForCustomer(accessToken, orderId);
            }
        });
    }
}
