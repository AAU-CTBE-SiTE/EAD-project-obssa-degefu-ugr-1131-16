package com.restaurant.payment_service.repository;

import com.restaurant.payment_service.entity.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findFirstByOrderIdOrderByIdDesc(Long orderId);

    Optional<Payment> findByProviderReference(String providerReference);

    Optional<Payment> findByCustomerUserIdAndIdempotencyKey(Long customerUserId, String idempotencyKey);

    Page<Payment> findByCustomerUserId(Long customerUserId, Pageable pageable);

    Page<Payment> findByBranchId(Long branchId, Pageable pageable);
}
