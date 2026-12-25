package com.restaurant.restaurant_service.repository;

import com.restaurant.restaurant_service.entity.Branch;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BranchRepository extends JpaRepository<Branch, Long> {

    List<Branch> findByCityIgnoreCase(String city, Sort sort);

    List<Branch> findByActive(boolean active, Sort sort);

    List<Branch> findByCityIgnoreCaseAndActive(String city, boolean active, Sort sort);

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndBranchIdNot(String code, Long branchId);
}
