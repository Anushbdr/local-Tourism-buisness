package com.smarttourism.controller;

import com.smarttourism.dto.DestinationDtos.DestinationRequest;
import com.smarttourism.dto.DestinationDtos.DestinationResponse;
import com.smarttourism.enums.DestinationCategory;
import com.smarttourism.service.DestinationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/destinations")
public class DestinationController {

    private final DestinationService destinationService;

    public DestinationController(DestinationService destinationService) {
        this.destinationService = destinationService;
    }

    @GetMapping
    public ResponseEntity<List<DestinationResponse>> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) DestinationCategory category,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String state
    ) {
        return ResponseEntity.ok(destinationService.search(q, category, district, state));
    }

    @GetMapping("/featured")
    public ResponseEntity<List<DestinationResponse>> featured() {
        return ResponseEntity.ok(destinationService.getFeatured());
    }

    @GetMapping("/districts")
    public ResponseEntity<List<String>> districts(@RequestParam(defaultValue = "Karnataka") String state) {
        return ResponseEntity.ok(destinationService.getDistricts(state));
    }

    @GetMapping("/states")
    public ResponseEntity<List<String>> states() {
        return ResponseEntity.ok(destinationService.getStates());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DestinationResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(destinationService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DestinationResponse> create(@Valid @RequestBody DestinationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(destinationService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DestinationResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody DestinationRequest request
    ) {
        return ResponseEntity.ok(destinationService.update(id, request));
    }

    @PostMapping("/{id}/image")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DestinationResponse> uploadImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file
    ) {
        return ResponseEntity.ok(destinationService.uploadImage(id, file));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        destinationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
