package com.smarttourism.dto;

import com.smarttourism.enums.ApprovalStatus;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class BusinessDtos {
    private BusinessDtos() {}

    public record CategoryRequest(
            @NotBlank(message = "Category name is required")
            @Size(max = 100)
            String name,

            @Size(max = 300)
            String description,

            @Size(max = 50)
            String iconName
    ) {}

    public record CategoryResponse(
            Long id,
            String name,
            String slug,
            String description,
            String iconName,
            long businessCount
    ) {}

    public record BusinessRequest(
            @NotBlank(message = "Business name is required")
            @Size(min = 2, max = 160)
            String name,

            @NotNull(message = "Category is required")
            Long categoryId,

            @NotNull(message = "Destination is required")
            Long destinationId,

            @NotBlank(message = "Description is required")
            @Size(min = 20, max = 4000, message = "Description must be at least 20 characters")
            String description,

            @NotBlank(message = "Address is required")
            @Size(max = 300)
            String address,

            @NotBlank(message = "Contact number is required")
            @Pattern(regexp = "^[0-9+\\-\\s]{7,20}$", message = "Enter a valid contact number")
            String contactNumber,

            @NotBlank(message = "Business email is required")
            @Email(message = "Enter a valid business email")
            @Size(max = 150)
            String email,

            @NotNull(message = "Base price is required")
            @DecimalMin(value = "0.00", message = "Price cannot be negative")
            BigDecimal basePrice,

            @NotBlank(message = "Price unit is required")
            @Size(max = 40)
            String priceUnit,

            @Size(max = 255)
            String website
    ) {}

    public record BusinessImageResponse(
            Long id,
            String imageUrl,
            String altText,
            boolean primaryImage,
            int sortOrder
    ) {}

    public record ServiceRequest(
            @NotBlank(message = "Service name is required")
            @Size(max = 150)
            String name,

            @Size(max = 600)
            String description,

            @NotNull(message = "Price is required")
            @DecimalMin(value = "0.00", message = "Price cannot be negative")
            BigDecimal price,

            @NotBlank(message = "Price unit is required")
            @Size(max = 40)
            String priceUnit,

            @Size(max = 80)
            String duration,

            @Min(value = 1, message = "Capacity must be at least 1")
            @Max(value = 500)
            int maxCapacity,

            boolean available
    ) {}

    public record ServiceResponse(
            Long id,
            Long businessId,
            String businessName,
            String name,
            String description,
            BigDecimal price,
            String priceUnit,
            String duration,
            int maxCapacity,
            boolean available
    ) {}

    public record BusinessSummaryResponse(
            Long id,
            String name,
            Long ownerId,
            String ownerName,
            Long categoryId,
            String categoryName,
            Long destinationId,
            String destinationName,
            String district,
            String state,
            BigDecimal basePrice,
            String priceUnit,
            String primaryImageUrl,
            ApprovalStatus approvalStatus,
            String rejectionReason,
            BigDecimal averageRating,
            int reviewCount,
            boolean featured,
            LocalDateTime createdAt
    ) {}

    public record BusinessDetailResponse(
            Long id,
            String name,
            Long ownerId,
            String ownerName,
            Long categoryId,
            String categoryName,
            Long destinationId,
            String destinationName,
            String district,
            String state,
            String description,
            String address,
            String contactNumber,
            String email,
            BigDecimal basePrice,
            String priceUnit,
            String website,
            ApprovalStatus approvalStatus,
            String rejectionReason,
            BigDecimal averageRating,
            int reviewCount,
            boolean featured,
            List<BusinessImageResponse> images,
            List<ServiceResponse> services,
            boolean favorited,
            LocalDateTime createdAt
    ) {}

    public record ApprovalDecisionRequest(
            @NotNull(message = "Approval status is required")
            ApprovalStatus status,
            @Size(max = 500)
            String rejectionReason,
            Boolean featured
    ) {}

    public record PagedResponse<T>(
            List<T> content,
            int page,
            int size,
            long totalElements,
            int totalPages,
            boolean first,
            boolean last
    ) {}
}
