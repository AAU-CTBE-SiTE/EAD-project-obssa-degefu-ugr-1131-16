package com.restaurant.restaurant_service.repository;

import com.restaurant.restaurant_service.entity.Branch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BranchRepository extends JpaRepository<Branch, Long> {

    Page<Branch> findByCityIgnoreCase(String city, Pageable pageable);

    Page<Branch> findByActive(boolean active, Pageable pageable);

    Page<Branch> findByCityIgnoreCaseAndActive(String city, boolean active, Pageable pageable);

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndBranchIdNot(String code, Long branchId);
}
