package com.restaurant.restaurant_service.repository;

import com.restaurant.restaurant_service.entity.BranchMenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BranchMenuItemRepository extends JpaRepository<BranchMenuItem, Long> {

    @Query("""
            SELECT bmi
            FROM BranchMenuItem bmi
            JOIN FETCH bmi.foodItem f
            JOIN FETCH f.category
            WHERE bmi.branch.branchId = :branchId
            ORDER BY f.category.displayOrder, f.name
            """)
    List<BranchMenuItem> findMenuByBranchId(@Param("branchId") Long branchId);
}
