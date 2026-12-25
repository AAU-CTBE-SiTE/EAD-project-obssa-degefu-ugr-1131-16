package com.restaurant.customer_service.repository;

import com.restaurant.customer_service.entity.SavedAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SavedAddressRepository extends JpaRepository<SavedAddress, Long> {

    List<SavedAddress> findByUserIdOrderByIdAsc(Long userId);

    Optional<SavedAddress> findByIdAndUserId(Long id, Long userId);

    long countByUserId(Long userId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update SavedAddress address set address.defaultAddress = false where address.userId = :userId and address.defaultAddress = true")
    void clearDefaultForUser(@Param("userId") Long userId);
}
