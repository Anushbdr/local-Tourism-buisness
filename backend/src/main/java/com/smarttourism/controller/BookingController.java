package com.smarttourism.controller;

import com.smarttourism.dto.ActivityDtos.BookingRequest;
import com.smarttourism.dto.ActivityDtos.BookingResponse;
import com.smarttourism.dto.ActivityDtos.BookingStatusRequest;
import com.smarttourism.security.SecurityUtils;
import com.smarttourism.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    @PreAuthorize("hasRole('TOURIST')")
    public ResponseEntity<BookingResponse> create(@Valid @RequestBody BookingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bookingService.create(SecurityUtils.requireCurrentUserId(), request));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('TOURIST')")
    public ResponseEntity<List<BookingResponse>> myBookings() {
        return ResponseEntity.ok(bookingService.getMyBookings(SecurityUtils.requireCurrentUserId()));
    }

    @GetMapping("/owner")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'ADMIN')")
    public ResponseEntity<List<BookingResponse>> ownerBookings() {
        return ResponseEntity.ok(bookingService.getOwnerBookings(SecurityUtils.requireCurrentUserId()));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasRole('TOURIST')")
    public ResponseEntity<BookingResponse> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.cancelByTourist(id, SecurityUtils.requireCurrentUserId()));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'ADMIN')")
    public ResponseEntity<BookingResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody BookingStatusRequest request
    ) {
        return ResponseEntity.ok(bookingService.updateStatusByOwner(
                id, SecurityUtils.requireCurrentUserId(), SecurityUtils.isAdmin(), request
        ));
    }
}
