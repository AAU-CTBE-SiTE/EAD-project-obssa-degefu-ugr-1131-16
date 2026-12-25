package com.restaurant.restaurant_service.repository;

import com.restaurant.restaurant_service.entity.FoodItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FoodItemRepository extends JpaRepository<FoodItem, Long> {
}
