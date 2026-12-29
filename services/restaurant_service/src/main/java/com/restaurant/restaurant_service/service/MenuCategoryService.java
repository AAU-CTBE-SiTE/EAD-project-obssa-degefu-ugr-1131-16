package com.restaurant.restaurant_service.service;

import com.restaurant.restaurant_service.dto.MenuCategoryRequest;
import com.restaurant.restaurant_service.dto.MenuCategoryResponse;
import com.restaurant.restaurant_service.entity.MenuCategory;
import com.restaurant.restaurant_service.exception.ConflictException;
import com.restaurant.restaurant_service.exception.ResourceNotFoundException;
import com.restaurant.restaurant_service.repository.MenuCategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class MenuCategoryService {

    private final MenuCategoryRepository menuCategoryRepository;

    public MenuCategoryService(MenuCategoryRepository menuCategoryRepository) {
        this.menuCategoryRepository = menuCategoryRepository;
    }

    public List<MenuCategoryResponse> findAll() {
        return menuCategoryRepository.findAllByOrderByDisplayOrderAsc().stream()
                .map(MenuCategoryResponse::from)
                .toList();
    }

    public MenuCategoryResponse findById(Long categoryId) {
        return MenuCategoryResponse.from(getCategory(categoryId));
    }

    public MenuCategory getCategory(Long categoryId) {
        return menuCategoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu category " + categoryId + " was not found"));
    }

    @Transactional
    public MenuCategoryResponse create(MenuCategoryRequest request) {
        String name = request.name().trim();
        if (menuCategoryRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Menu category " + name + " already exists");
        }

        MenuCategory category = new MenuCategory();
        category.setName(name);
        category.setDisplayOrder(request.displayOrder());
        return MenuCategoryResponse.from(menuCategoryRepository.save(category));
    }

    @Transactional
    public MenuCategoryResponse update(Long categoryId, MenuCategoryRequest request) {
        MenuCategory category = getCategory(categoryId);
        String name = request.name().trim();
        if (menuCategoryRepository.existsByNameIgnoreCaseAndIdNot(name, categoryId)) {
            throw new ConflictException("Menu category " + name + " already exists");
        }

        category.setName(name);
        category.setDisplayOrder(request.displayOrder());
        return MenuCategoryResponse.from(category);
    }
}
