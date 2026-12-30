package com.restaurant.restaurant_service.controller;

import com.restaurant.restaurant_service.dto.BranchMenuItemRequest;
import com.restaurant.restaurant_service.dto.BranchMenuItemResponse;
import com.restaurant.restaurant_service.dto.BranchMenuItemUpdateRequest;
import com.restaurant.restaurant_service.dto.BranchRequest;
import com.restaurant.restaurant_service.dto.BranchResponse;
import com.restaurant.restaurant_service.service.BranchService;
import com.restaurant.restaurant_service.service.MenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/branches")
@Tag(name = "Branches", description = "Branch list, details, menus, and staff updates")
public class BranchController {

    private final BranchService branchService;
    private final MenuService menuService;

    public BranchController(BranchService branchService, MenuService menuService) {
        this.branchService = branchService;
        this.menuService = menuService;
    }

    @GetMapping
    @Operation(summary = "List branches with optional city and active filters")
    public Page<BranchResponse> listBranches(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Boolean active,
            @PageableDefault(size = 10) Pageable pageable
    ) {
        return branchService.findBranches(city, active, pageable);
    }

    @GetMapping("/{branchId}")
    @Operation(summary = "Get one branch")
    public BranchResponse getBranch(@PathVariable Long branchId) {
        return branchService.findById(branchId);
    }

    @GetMapping("/{branchId}/menu")
    @Operation(summary = "Get the menu for one branch")
    public List<BranchMenuItemResponse> getBranchMenu(@PathVariable Long branchId) {
        return menuService.findMenuByBranchId(branchId);
    }

    @PostMapping("/{branchId}/menu")
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Add a dish to a branch menu")
    public BranchMenuItemResponse addBranchMenuItem(
            @PathVariable Long branchId,
            @Valid @RequestBody BranchMenuItemRequest request
    ) {
        return menuService.addItem(branchId, request);
    }

    @PutMapping("/{branchId}/menu/{foodItemId}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Update a branch dish price or availability")
    public BranchMenuItemResponse updateBranchMenuItem(
            @PathVariable Long branchId,
            @PathVariable Long foodItemId,
            @Valid @RequestBody BranchMenuItemUpdateRequest request
    ) {
        return menuService.updateItem(branchId, foodItemId, request);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Create a branch")
    public BranchResponse createBranch(@Valid @RequestBody BranchRequest request) {
        return branchService.create(request);
    }

    @PutMapping("/{branchId}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Update branch hours, occupancy, and delivery settings")
    public BranchResponse updateBranch(@PathVariable Long branchId, @Valid @RequestBody BranchRequest request) {
        return branchService.update(branchId, request);
    }
}
