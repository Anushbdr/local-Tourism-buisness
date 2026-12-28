package com.smarttourism.controller;

import com.smarttourism.dto.BusinessDtos.ServiceRequest;
import com.smarttourism.dto.BusinessDtos.ServiceResponse;
import com.smarttourism.security.CustomUserDetails;
import com.smarttourism.security.SecurityUtils;
import com.smarttourism.service.ServiceItemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/services")
public class ServiceController {

    private final ServiceItemService serviceItemService;

    public ServiceController(ServiceItemService serviceItemService) {
        this.serviceItemService = serviceItemService;
    }

    @GetMapping("/business/{businessId}")
    public ResponseEntity<List<ServiceResponse>> getByBusiness(@PathVariable Long businessId) {
        CustomUserDetails user = SecurityUtils.getCurrentUserOrNull();
        Long userId = user == null ? null : user.getId();
        return ResponseEntity.ok(serviceItemService.getByBusinessPublic(businessId, userId, SecurityUtils.isAdmin()));
    }

    @PostMapping("/business/{businessId}")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'ADMIN')")
    public ResponseEntity<ServiceResponse> create(
            @PathVariable Long businessId,
            @Valid @RequestBody ServiceRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(serviceItemService.create(
                businessId, SecurityUtils.requireCurrentUserId(), SecurityUtils.isAdmin(), request
        ));
    }

    @PutMapping("/{serviceId}")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'ADMIN')")
    public ResponseEntity<ServiceResponse> update(
            @PathVariable Long serviceId,
            @Valid @RequestBody ServiceRequest request
    ) {
        return ResponseEntity.ok(serviceItemService.update(
                serviceId, SecurityUtils.requireCurrentUserId(), SecurityUtils.isAdmin(), request
        ));
    }

    @DeleteMapping("/{serviceId}")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long serviceId) {
        serviceItemService.delete(serviceId, SecurityUtils.requireCurrentUserId(), SecurityUtils.isAdmin());
        return ResponseEntity.noContent().build();
    }
}
