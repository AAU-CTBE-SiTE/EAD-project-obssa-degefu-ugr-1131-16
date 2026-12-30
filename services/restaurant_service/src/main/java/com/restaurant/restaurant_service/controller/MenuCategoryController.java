package com.restaurant.restaurant_service.controller;

import com.restaurant.restaurant_service.dto.MenuCategoryRequest;
import com.restaurant.restaurant_service.dto.MenuCategoryResponse;
import com.restaurant.restaurant_service.service.MenuCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
@Tag(name = "Categories", description = "Menu categories used to group dishes")
public class MenuCategoryController {

    private final MenuCategoryService menuCategoryService;

    public MenuCategoryController(MenuCategoryService menuCategoryService) {
        this.menuCategoryService = menuCategoryService;
    }

    @GetMapping
    @Operation(summary = "List menu categories")
    public List<MenuCategoryResponse> listCategories() {
        return menuCategoryService.findAll();
    }

    @GetMapping("/{categoryId}")
    @Operation(summary = "Get one menu category")
    public MenuCategoryResponse getCategory(@PathVariable Long categoryId) {
        return menuCategoryService.findById(categoryId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Create a menu category")
    public MenuCategoryResponse createCategory(@Valid @RequestBody MenuCategoryRequest request) {
        return menuCategoryService.create(request);
    }

    @PutMapping("/{categoryId}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Update a menu category")
    public MenuCategoryResponse updateCategory(
            @PathVariable Long categoryId,
            @Valid @RequestBody MenuCategoryRequest request
    ) {
        return menuCategoryService.update(categoryId, request);
    }
}
