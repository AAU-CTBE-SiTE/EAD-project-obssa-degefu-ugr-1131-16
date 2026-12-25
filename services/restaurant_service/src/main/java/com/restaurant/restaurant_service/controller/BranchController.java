package com.restaurant.restaurant_service.controller;

import com.restaurant.restaurant_service.dto.BranchMenuItemResponse;
import com.restaurant.restaurant_service.dto.BranchResponse;
import com.restaurant.restaurant_service.service.BranchService;
import com.restaurant.restaurant_service.service.MenuService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/branches")
public class BranchController {

    private final BranchService branchService;
    private final MenuService menuService;

    public BranchController(BranchService branchService, MenuService menuService) {
        this.branchService = branchService;
        this.menuService = menuService;
    }

    @GetMapping
    public List<BranchResponse> listBranches(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Boolean active
    ) {
        return branchService.findBranches(city, active);
    }

    @GetMapping("/{branchId}")
    public BranchResponse getBranch(@PathVariable Long branchId) {
        return branchService.findById(branchId);
    }

    @GetMapping("/{branchId}/menu")
    public List<BranchMenuItemResponse> getBranchMenu(@PathVariable Long branchId) {
        return menuService.findMenuByBranchId(branchId);
    }
}
