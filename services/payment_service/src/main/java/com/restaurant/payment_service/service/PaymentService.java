package com.restaurant.payment_service.service;

import com.restaurant.payment_service.client.OrderClient;
import com.restaurant.payment_service.client.OrderClientResponse;
import com.restaurant.payment_service.dto.CreatePaymentRequest;
import com.restaurant.payment_service.dto.PaymentResponse;
import com.restaurant.payment_service.entity.Payment;
import com.restaurant.payment_service.exception.BadRequestException;
import com.restaurant.payment_service.exception.ConflictException;
import com.restaurant.payment_service.exception.ResourceNotFoundException;
import com.restaurant.payment_service.repository.PaymentRepository;
import com.restaurant.payment_service.security.AccessTokenResolver;
import com.restaurant.payment_service.security.JwtUsers;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Instant;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderClient orderClient;
    private final AccessTokenResolver accessTokenResolver;

    public PaymentService(
            PaymentRepository paymentRepository,
            OrderClient orderClient,
            AccessTokenResolver accessTokenResolver
    ) {
        this.paymentRepository = paymentRepository;
        this.orderClient = orderClient;
        this.accessTokenResolver = accessTokenResolver;
    }

    @Transactional
    public PaymentResponse create(Jwt jwt, CreatePaymentRequest request) {
        Long customerUserId = JwtUsers.userId(jwt);
        OrderClientResponse order = orderClient.getMyOrder(accessTokenResolver.currentToken(), request.orderId());

        if ("CANCELLED".equals(order.status())) {
            throw new ConflictException("Cancelled orders cannot be paid");
        }
        if ("PAID".equals(order.paymentStatus())) {
            throw new ConflictException("Order " + order.id() + " is already paid");
        }
        if (paymentRepository.findByOrderId(order.id()).isPresent()) {
            throw new ConflictException("Order " + order.id() + " already has a payment");
        }

        Payment.FulfillmentType fulfillmentType = Payment.FulfillmentType.valueOf(order.fulfillmentType());
        if (request.method() == Payment.Method.CASH && fulfillmentType != Payment.FulfillmentType.PICKUP) {
            throw new BadRequestException("Cash payment is only allowed for pickup orders");
        }

        Instant now = Instant.now();
        Payment payment = new Payment();
        payment.setOrderId(order.id());
        payment.setCustomerUserId(customerUserId);
        payment.setBranchId(order.branchId());
        payment.setFulfillmentType(fulfillmentType);
        payment.setAmount(order.total());
        payment.setMethod(request.method());
        payment.setCreatedAt(now);
        payment.setUpdatedAt(now);

        if (request.method() == Payment.Method.SIMULATED) {
            payment.setStatus(Payment.Status.PAID);
            payment.setPaidAt(now);
        } else {
            payment.setStatus(Payment.Status.PENDING);
        }

        Payment saved = paymentRepository.save(payment);
        if (saved.getStatus() == Payment.Status.PAID) {
            notifyOrderPaidAfterCommit(saved.getOrderId(), false);
        }
        return PaymentResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public Page<PaymentResponse> listMine(Jwt jwt, Pageable pageable) {
        return paymentRepository.findByCustomerUserId(JwtUsers.userId(jwt), withDefaultSort(pageable))
                .map(PaymentResponse::from);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getMine(Jwt jwt, Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment " + paymentId + " was not found"));
        if (!payment.getCustomerUserId().equals(JwtUsers.userId(jwt))) {
            throw new ResourceNotFoundException("Payment " + paymentId + " was not found");
        }
        return PaymentResponse.from(payment);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getMineByOrderId(Jwt jwt, Long orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment for order " + orderId + " was not found"));
        if (!payment.getCustomerUserId().equals(JwtUsers.userId(jwt))) {
            throw new ResourceNotFoundException("Payment for order " + orderId + " was not found");
        }
        return PaymentResponse.from(payment);
    }

    @Transactional(readOnly = true)
    public Page<PaymentResponse> listForStaff(Long branchId, Pageable pageable) {
        Pageable sortedPageable = withDefaultSort(pageable);
        Page<Payment> payments = branchId == null
                ? paymentRepository.findAll(sortedPageable)
                : paymentRepository.findByBranchId(branchId, sortedPageable);
        return payments.map(PaymentResponse::from);
    }

    private Pageable withDefaultSort(Pageable pageable) {
        if (pageable.getSort().isSorted()) {
            return pageable;
        }
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    @Transactional(readOnly = true)
    public PaymentResponse getForStaff(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment " + paymentId + " was not found"));
        return PaymentResponse.from(payment);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getForStaffByOrderId(Long orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment for order " + orderId + " was not found"));
        return PaymentResponse.from(payment);
    }

    @Transactional
    public PaymentResponse receiveCash(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment " + paymentId + " was not found"));
        if (payment.getMethod() != Payment.Method.CASH) {
            throw new ConflictException("Only cash payments can be marked as received");
        }
        if (payment.getStatus() == Payment.Status.PAID) {
            throw new ConflictException("Payment " + paymentId + " is already paid");
        }

        Instant now = Instant.now();
        payment.setStatus(Payment.Status.PAID);
        payment.setPaidAt(now);
        payment.setUpdatedAt(now);
        Payment saved = paymentRepository.save(payment);
        notifyOrderPaidAfterCommit(saved.getOrderId(), true);
        return PaymentResponse.from(saved);
    }

    private void notifyOrderPaidAfterCommit(Long orderId, boolean staffCall) {
        String accessToken = accessTokenResolver.currentToken();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                if (staffCall) {
                    orderClient.markPaidForStaff(accessToken, orderId);
                } else {
                    orderClient.markPaidForCustomer(accessToken, orderId);
                }
            }
        });
    }
}
