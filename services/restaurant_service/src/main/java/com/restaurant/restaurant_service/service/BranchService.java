package com.restaurant.restaurant_service.service;

import com.restaurant.restaurant_service.dto.BranchRequest;
import com.restaurant.restaurant_service.dto.BranchResponse;
import com.restaurant.restaurant_service.entity.Branch;
import com.restaurant.restaurant_service.entity.Branch.OccupancyLevel;
import com.restaurant.restaurant_service.exception.ConflictException;
import com.restaurant.restaurant_service.exception.ResourceNotFoundException;
import com.restaurant.restaurant_service.repository.BranchRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Transactional(readOnly = true)
public class BranchService {

    private static final Sort BRANCH_ORDER = Sort.by("branchId");

    private final BranchRepository branchRepository;

    public BranchService(BranchRepository branchRepository) {
        this.branchRepository = branchRepository;
    }

    public Page<BranchResponse> findBranches(String city, Boolean active, Pageable pageable) {
        boolean hasCity = StringUtils.hasText(city);
        Pageable sortedPageable = withDefaultSort(pageable, BRANCH_ORDER);
        Page<Branch> branches;

        if (hasCity && active != null) {
            branches = branchRepository.findByCityIgnoreCaseAndActive(city.trim(), active, sortedPageable);
        } else if (hasCity) {
            branches = branchRepository.findByCityIgnoreCase(city.trim(), sortedPageable);
        } else if (active != null) {
            branches = branchRepository.findByActive(active, sortedPageable);
        } else {
            branches = branchRepository.findAll(sortedPageable);
        }

        return branches.map(BranchResponse::from);
    }

    private Pageable withDefaultSort(Pageable pageable, Sort defaultSort) {
        if (pageable.getSort().isSorted()) {
            return pageable;
        }
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), defaultSort);
    }

    public BranchResponse findById(Long branchId) {
        return BranchResponse.from(getBranch(branchId));
    }

    public Branch getBranch(Long branchId) {
        return branchRepository.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Branch " + branchId + " was not found"));
    }

    @Transactional
    public BranchResponse create(BranchRequest request) {
        String code = request.code().trim();
        if (branchRepository.existsByCodeIgnoreCase(code)) {
            throw new ConflictException("Branch code " + code + " is already used");
        }

        Branch branch = new Branch();
        apply(branch, request, true);
        return BranchResponse.from(branchRepository.save(branch));
    }

    @Transactional
    public BranchResponse update(Long branchId, BranchRequest request) {
        Branch branch = getBranch(branchId);
        String code = request.code().trim();
        if (branchRepository.existsByCodeIgnoreCaseAndBranchIdNot(code, branchId)) {
            throw new ConflictException("Branch code " + code + " is already used");
        }

        apply(branch, request, false);
        return BranchResponse.from(branch);
    }

    private void apply(Branch branch, BranchRequest request, boolean creating) {
        branch.setBranchName(request.branchName().trim());
        branch.setCode(request.code().trim());
        branch.setCity(request.city().trim());
        branch.setAddress(request.address().trim());
        branch.setLatitude(request.latitude());
        branch.setLongitude(request.longitude());
        branch.setOpenTime(request.openTime());
        branch.setCloseTime(request.closeTime());
        branch.setActive(request.active() != null ? request.active() : creating || branch.isActive());
        branch.setDeliveryEnabled(request.deliveryEnabled() != null ? request.deliveryEnabled() : creating || branch.isDeliveryEnabled());
        branch.setDineInEnabled(request.dineInEnabled() != null ? request.dineInEnabled() : creating || branch.isDineInEnabled());
        branch.setOccupancyLevel(request.occupancyLevel() != null
                ? request.occupancyLevel()
                : creating ? OccupancyLevel.LOW : branch.getOccupancyLevel());
        branch.setMaxDeliveryRadiusKm(request.maxDeliveryRadiusKm() != null
                ? request.maxDeliveryRadiusKm()
                : creating ? 10.0 : branch.getMaxDeliveryRadiusKm());
    }
}
