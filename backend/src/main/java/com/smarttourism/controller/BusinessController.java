package com.smarttourism.controller;

import com.smarttourism.dto.ActivityDtos.OwnerStatsResponse;
import com.smarttourism.dto.BusinessDtos.*;
import com.smarttourism.security.CustomUserDetails;
import com.smarttourism.security.SecurityUtils;
import com.smarttourism.service.AdminService;
import com.smarttourism.service.BusinessCategoryService;
import com.smarttourism.service.BusinessService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/businesses")
public class BusinessController {

    private final BusinessService businessService;
    private final BusinessCategoryService categoryService;
    private final AdminService adminService;

    public BusinessController(
            BusinessService businessService,
            BusinessCategoryService categoryService,
            AdminService adminService
    ) {
        this.businessService = businessService;
        this.categoryService = categoryService;
        this.adminService = adminService;
    }

    @GetMapping("/categories")
    public ResponseEntity<List<CategoryResponse>> categories() {
        return ResponseEntity.ok(categoryService.getAll());
    }

    @GetMapping
    public ResponseEntity<PagedResponse<BusinessSummaryResponse>> searchPublic(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long destinationId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "rating") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size
    ) {
        return ResponseEntity.ok(businessService.searchPublic(
                q, destinationId, categoryId, district, state, minPrice, maxPrice, sort, page, size
        ));
    }

    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'ADMIN')")
    public ResponseEntity<List<BusinessSummaryResponse>> myBusinesses() {
        return ResponseEntity.ok(businessService.getOwnerBusinesses(SecurityUtils.requireCurrentUserId()));
    }

    @GetMapping("/owner/stats")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'ADMIN')")
    public ResponseEntity<OwnerStatsResponse> ownerStats() {
        return ResponseEntity.ok(adminService.getOwnerStats(SecurityUtils.requireCurrentUserId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BusinessDetailResponse> getById(@PathVariable Long id) {
        CustomUserDetails user = SecurityUtils.getCurrentUserOrNull();
        Long userId = user == null ? null : user.getId();
        boolean isAdmin = SecurityUtils.isAdmin();
        return ResponseEntity.ok(businessService.getDetail(id, userId, isAdmin));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'ADMIN')")
    public ResponseEntity<BusinessDetailResponse> create(@Valid @RequestBody BusinessRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(businessService.create(SecurityUtils.requireCurrentUserId(), request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'ADMIN')")
    public ResponseEntity<BusinessDetailResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody BusinessRequest request
    ) {
        return ResponseEntity.ok(businessService.update(
                id, SecurityUtils.requireCurrentUserId(), SecurityUtils.isAdmin(), request
        ));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        businessService.delete(id, SecurityUtils.requireCurrentUserId(), SecurityUtils.isAdmin());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/images")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'ADMIN')")
    public ResponseEntity<BusinessImageResponse> uploadImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String altText,
            @RequestParam(defaultValue = "false") boolean primary
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(businessService.uploadImage(
                id, SecurityUtils.requireCurrentUserId(), SecurityUtils.isAdmin(), file, altText, primary
        ));
    }

    @DeleteMapping("/{id}/images/{imageId}")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'ADMIN')")
    public ResponseEntity<Void> deleteImage(@PathVariable Long id, @PathVariable Long imageId) {
        businessService.deleteImage(id, imageId, SecurityUtils.requireCurrentUserId(), SecurityUtils.isAdmin());
        return ResponseEntity.noContent().build();
    }
}
