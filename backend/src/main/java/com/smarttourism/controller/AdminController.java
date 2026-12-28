package com.smarttourism.controller;

import com.smarttourism.dto.ActivityDtos.*;
import com.smarttourism.dto.AuthDtos.UserResponse;
import com.smarttourism.dto.BusinessDtos.*;
import com.smarttourism.enums.ApprovalStatus;
import com.smarttourism.security.SecurityUtils;
import com.smarttourism.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final UserService userService;
    private final BusinessService businessService;
    private final BusinessCategoryService categoryService;
    private final BookingService bookingService;
    private final ReviewService reviewService;

    public AdminController(
            AdminService adminService,
            UserService userService,
            BusinessService businessService,
            BusinessCategoryService categoryService,
            BookingService bookingService,
            ReviewService reviewService
    ) {
        this.adminService = adminService;
        this.userService = userService;
        this.businessService = businessService;
        this.categoryService = categoryService;
        this.bookingService = bookingService;
        this.reviewService = reviewService;
    }

    @GetMapping("/stats")
    public ResponseEntity<AdminStatsResponse> stats() {
        return ResponseEntity.ok(adminService.getAdminStats());
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> users() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PatchMapping("/users/{id}/status")
    public ResponseEntity<UserResponse> updateUserStatus(
            @PathVariable Long id,
            @RequestBody UserStatusRequest request
    ) {
        return ResponseEntity.ok(userService.setUserActiveStatus(
                id, SecurityUtils.requireCurrentUserId(), request.active()
        ));
    }

    @GetMapping("/businesses")
    public ResponseEntity<List<BusinessSummaryResponse>> businesses(
            @RequestParam(required = false) ApprovalStatus status
    ) {
        return ResponseEntity.ok(businessService.getAllForAdmin(status));
    }

    @PatchMapping("/businesses/{id}/approval")
    public ResponseEntity<BusinessSummaryResponse> approveOrReject(
            @PathVariable Long id,
            @Valid @RequestBody ApprovalDecisionRequest request
    ) {
        return ResponseEntity.ok(businessService.decideApproval(id, request));
    }

    @GetMapping("/categories")
    public ResponseEntity<List<CategoryResponse>> categories() {
        return ResponseEntity.ok(categoryService.getAll());
    }

    @PostMapping("/categories")
    public ResponseEntity<CategoryResponse> createCategory(@Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.create(request));
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request
    ) {
        return ResponseEntity.ok(categoryService.update(id, request));
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        categoryService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/bookings")
    public ResponseEntity<List<BookingResponse>> bookings() {
        return ResponseEntity.ok(bookingService.getAllBookings());
    }

    @GetMapping("/reviews")
    public ResponseEntity<List<ReviewResponse>> reviews() {
        return ResponseEntity.ok(reviewService.getAllForAdmin());
    }

    @PatchMapping("/reviews/{id}/moderation")
    public ResponseEntity<ReviewResponse> moderateReview(
            @PathVariable Long id,
            @RequestBody ReviewModerationRequest request
    ) {
        return ResponseEntity.ok(reviewService.moderate(id, request.approved()));
    }

    @DeleteMapping("/reviews/{id}")
    public ResponseEntity<Void> deleteReview(@PathVariable Long id) {
        reviewService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
