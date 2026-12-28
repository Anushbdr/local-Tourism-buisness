package com.smarttourism.controller;

import com.smarttourism.dto.ActivityDtos.ReviewRequest;
import com.smarttourism.dto.ActivityDtos.ReviewResponse;
import com.smarttourism.security.SecurityUtils;
import com.smarttourism.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/business/{businessId}")
    public ResponseEntity<List<ReviewResponse>> byBusiness(@PathVariable Long businessId) {
        return ResponseEntity.ok(reviewService.getForBusiness(businessId));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('TOURIST')")
    public ResponseEntity<List<ReviewResponse>> myReviews() {
        return ResponseEntity.ok(reviewService.getMyReviews(SecurityUtils.requireCurrentUserId()));
    }

    @PostMapping
    @PreAuthorize("hasRole('TOURIST')")
    public ResponseEntity<ReviewResponse> submit(@Valid @RequestBody ReviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.submit(SecurityUtils.requireCurrentUserId(), request));
    }
}
