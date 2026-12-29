package com.restaurant.order_service.repository;

import com.restaurant.order_service.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("""
            SELECT o
            FROM Order o
            LEFT JOIN FETCH o.items
            WHERE o.id = :orderId
            """)
    Optional<Order> findByIdWithItems(@Param("orderId") Long orderId);

    Page<Order> findByCustomerUserId(Long customerUserId, Pageable pageable);

    @Query("""
            SELECT o
            FROM Order o
            LEFT JOIN FETCH o.items
            WHERE o.customerUserId = :customerUserId
              AND o.idempotencyKey = :idempotencyKey
            """)
    Optional<Order> findByCustomerUserIdAndIdempotencyKeyWithItems(
            @Param("customerUserId") Long customerUserId,
            @Param("idempotencyKey") String idempotencyKey
    );

    @Query("""
            SELECT DISTINCT o
            FROM Order o
            LEFT JOIN FETCH o.items
            WHERE o.id IN :orderIds
            """)
    List<Order> findByIdInWithItems(@Param("orderIds") Collection<Long> orderIds);

    @Query("""
            SELECT o
            FROM Order o
            LEFT JOIN FETCH o.items
            WHERE o.id = :orderId
              AND o.customerUserId = :customerUserId
            """)
    Optional<Order> findByIdAndCustomerUserIdWithItems(
            @Param("orderId") Long orderId,
            @Param("customerUserId") Long customerUserId
    );

    @Query("""
            SELECT o
            FROM Order o
            WHERE (:branchId IS NULL OR o.branchId = :branchId)
              AND (:status IS NULL OR o.status = :status)
            """)
    Page<Order> findStaffOrders(
            @Param("branchId") Long branchId,
            @Param("status") Order.Status status,
            Pageable pageable
    );
}
