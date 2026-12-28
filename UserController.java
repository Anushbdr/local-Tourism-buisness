package com.smarttourism.controller;

import com.smarttourism.dto.ActivityDtos.TouristStatsResponse;
import com.smarttourism.dto.AuthDtos.*;
import com.smarttourism.security.SecurityUtils;
import com.smarttourism.service.AdminService;
import com.smarttourism.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final AdminService adminService;

    public UserController(UserService userService, AdminService adminService) {
        this.userService = userService;
        this.adminService = adminService;
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getProfile() {
        return ResponseEntity.ok(userService.getById(SecurityUtils.requireCurrentUserId()));
    }

    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(userService.updateProfile(SecurityUtils.requireCurrentUserId(), request));
    }

    @PutMapping("/me/password")
    public ResponseEntity<MessageResponse> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(SecurityUtils.requireCurrentUserId(), request);
        return ResponseEntity.ok(new MessageResponse("Password updated successfully."));
    }

    @GetMapping("/me/stats")
    public ResponseEntity<TouristStatsResponse> getTouristStats() {
        return ResponseEntity.ok(adminService.getTouristStats(SecurityUtils.requireCurrentUserId()));
    }
}
