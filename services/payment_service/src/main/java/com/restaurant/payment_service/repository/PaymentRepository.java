package com.restaurant.payment_service.repository;

import com.restaurant.payment_service.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByOrderId(Long orderId);

    List<Payment> findByCustomerUserIdOrderByCreatedAtDesc(Long customerUserId);

    List<Payment> findByBranchIdOrderByCreatedAtDesc(Long branchId);

    List<Payment> findAllByOrderByCreatedAtDesc();
}
