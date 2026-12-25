package com.restaurant.restaurant_service.repository;

import com.restaurant.restaurant_service.entity.MenuCategory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MenuCategoryRepository extends JpaRepository<MenuCategory, Long> {
}
