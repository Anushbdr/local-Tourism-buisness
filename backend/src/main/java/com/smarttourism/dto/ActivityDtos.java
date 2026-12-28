package com.smarttourism.dto;

import com.smarttourism.enums.BookingStatus;
import com.smarttourism.enums.NotificationType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class ActivityDtos {
    private ActivityDtos() {}

    public record BookingRequest(
            @NotNull(message = "Business is required")
            Long businessId,

            @NotNull(message = "Service is required")
            Long serviceId,

            @NotNull(message = "Preferred date is required")
            @FutureOrPresent(message = "Booking date cannot be in the past")
            LocalDate bookingDate,

            @Min(value = 1, message = "At least 1 guest is required")
            @Max(value = 100, message = "Maximum 100 guests per request")
            int guests,

            @Size(max = 600)
            String specialRequests
    ) {}

    public record BookingStatusRequest(
            @NotNull(message = "Booking status is required")
            BookingStatus status,

            @Size(max = 500)
            String ownerNote
    ) {}

    public record BookingResponse(
            Long id,
            String bookingReference,
            Long touristId,
            String touristName,
            String touristEmail,
            Long businessId,
            String businessName,
            String destinationName,
            Long serviceId,
            String serviceName,
            String priceUnit,
            LocalDate bookingDate,
            int guests,
            BigDecimal unitPrice,
            BigDecimal totalAmount,
            String specialRequests,
            BookingStatus status,
            String ownerNote,
            boolean reviewed,
            LocalDateTime createdAt
    ) {}

    public record ReviewRequest(
            @NotNull(message = "Booking ID is required")
            Long bookingId,

            @Min(value = 1, message = "Rating must be between 1 and 5")
            @Max(value = 5, message = "Rating must be between 1 and 5")
            int rating,

            @Size(max = 150)
            String title,

            @NotBlank(message = "Review comment is required")
            @Size(min = 10, max = 2000, message = "Review comment must be at least 10 characters")
            String comment
    ) {}

    public record ReviewResponse(
            Long id,
            Long bookingId,
            Long touristId,
            String touristName,
            Long businessId,
            String businessName,
            int rating,
            String title,
            String comment,
            boolean approved,
            LocalDateTime createdAt
    ) {}

    public record ReviewModerationRequest(boolean approved) {}

    public record NotificationResponse(
            Long id,
            String title,
            String message,
            NotificationType type,
            boolean read,
            String linkUrl,
            LocalDateTime createdAt
    ) {}

    public record OwnerStatsResponse(
            long totalBusinesses,
            long approvedBusinesses,
            long pendingBusinesses,
            long totalServices,
            long totalBookings,
            long pendingBookings,
            long confirmedBookings,
            long completedBookings,
            BigDecimal confirmedRevenue
    ) {}

    public record AdminStatsResponse(
            long totalUsers,
            long totalTourists,
            long totalBusinessOwners,
            long totalDestinations,
            long totalBusinesses,
            long pendingBusinesses,
            long approvedBusinesses,
            long totalBookings,
            long pendingBookings,
            long confirmedBookings,
            long completedBookings,
            long totalReviews,
            long hiddenReviews,
            BigDecimal confirmedBookingValue
    ) {}

    public record TouristStatsResponse(
            long totalBookings,
            long upcomingBookings,
            long completedBookings,
            long favoritesCount,
            long unreadNotifications
    ) {}

    public record UserStatusRequest(boolean active) {}
}
