package com.restaurant.restaurant_service.repository;

import com.restaurant.restaurant_service.entity.FoodItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FoodItemRepository extends JpaRepository<FoodItem, Long> {

    @Query("""
            SELECT f
            FROM FoodItem f
            JOIN FETCH f.category
            ORDER BY f.id
            """)
    List<FoodItem> findAllWithCategory();

    @Query("""
            SELECT f
            FROM FoodItem f
            JOIN FETCH f.category
            WHERE f.id = :foodItemId
            """)
    Optional<FoodItem> findByIdWithCategory(@Param("foodItemId") Long foodItemId);

    boolean existsBySkuIgnoreCase(String sku);

    boolean existsBySkuIgnoreCaseAndIdNot(String sku, Long id);
}
