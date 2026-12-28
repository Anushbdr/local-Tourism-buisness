package com.smarttourism.controller;

import com.smarttourism.dto.AuthDtos.MessageResponse;
import com.smarttourism.dto.BusinessDtos.BusinessSummaryResponse;
import com.smarttourism.security.SecurityUtils;
import com.smarttourism.service.FavoriteService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
@PreAuthorize("hasRole('TOURIST')")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @GetMapping
    public ResponseEntity<List<BusinessSummaryResponse>> list() {
        return ResponseEntity.ok(favoriteService.getMyFavorites(SecurityUtils.requireCurrentUserId()));
    }

    @PostMapping("/{businessId}")
    public ResponseEntity<MessageResponse> add(@PathVariable Long businessId) {
        favoriteService.addFavorite(SecurityUtils.requireCurrentUserId(), businessId);
        return ResponseEntity.ok(new MessageResponse("Added to favorites."));
    }

    @DeleteMapping("/{businessId}")
    public ResponseEntity<MessageResponse> remove(@PathVariable Long businessId) {
        favoriteService.removeFavorite(SecurityUtils.requireCurrentUserId(), businessId);
        return ResponseEntity.ok(new MessageResponse("Removed from favorites."));
    }
}
