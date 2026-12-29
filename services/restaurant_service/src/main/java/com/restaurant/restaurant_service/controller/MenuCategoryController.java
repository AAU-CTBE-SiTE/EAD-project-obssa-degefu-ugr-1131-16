package com.restaurant.restaurant_service.controller;

import com.restaurant.restaurant_service.dto.MenuCategoryResponse;
import com.restaurant.restaurant_service.service.MenuCategoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
public class MenuCategoryController {

    private final MenuCategoryService menuCategoryService;

    public MenuCategoryController(MenuCategoryService menuCategoryService) {
        this.menuCategoryService = menuCategoryService;
    }

    @GetMapping
    public List<MenuCategoryResponse> listCategories() {
        return menuCategoryService.findAll();
    }

    @GetMapping("/{categoryId}")
    public MenuCategoryResponse getCategory(@PathVariable Long categoryId) {
        return menuCategoryService.findById(categoryId);
    }
}
