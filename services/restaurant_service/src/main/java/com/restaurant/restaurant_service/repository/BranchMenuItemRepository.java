package com.restaurant.restaurant_service.repository;

import com.restaurant.restaurant_service.entity.BranchMenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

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

    @Query("""
            SELECT bmi
            FROM BranchMenuItem bmi
            JOIN FETCH bmi.foodItem f
            JOIN FETCH f.category
            WHERE bmi.branch.branchId = :branchId
              AND f.id = :foodItemId
            """)
    Optional<BranchMenuItem> findByBranchIdAndFoodItemId(
            @Param("branchId") Long branchId,
            @Param("foodItemId") Long foodItemId
    );

    boolean existsByBranchBranchIdAndFoodItemId(Long branchId, Long foodItemId);
}
