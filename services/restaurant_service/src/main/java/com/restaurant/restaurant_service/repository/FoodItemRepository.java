package com.restaurant.restaurant_service.repository;

import com.restaurant.restaurant_service.entity.FoodItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface FoodItemRepository extends JpaRepository<FoodItem, Long> {

    @Query(
            value = """
                    SELECT f
                    FROM FoodItem f
                    JOIN FETCH f.category
                    """,
            countQuery = """
                    SELECT COUNT(f)
                    FROM FoodItem f
                    """
    )
    Page<FoodItem> findAllWithCategory(Pageable pageable);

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
