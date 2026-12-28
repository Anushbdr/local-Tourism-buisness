package com.smarttourism.service;

import com.smarttourism.dto.ActivityDtos.AdminStatsResponse;
import com.smarttourism.dto.ActivityDtos.OwnerStatsResponse;
import com.smarttourism.dto.ActivityDtos.TouristStatsResponse;
import com.smarttourism.enums.ApprovalStatus;
import com.smarttourism.enums.BookingStatus;
import com.smarttourism.enums.Role;
import com.smarttourism.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final DestinationRepository destinationRepository;
    private final BusinessRepository businessRepository;
    private final ServiceRepository serviceRepository;
    private final BookingRepository bookingRepository;
    private final ReviewRepository reviewRepository;
    private final FavoriteRepository favoriteRepository;
    private final NotificationRepository notificationRepository;

    public AdminService(
            UserRepository userRepository,
            DestinationRepository destinationRepository,
            BusinessRepository businessRepository,
            ServiceRepository serviceRepository,
            BookingRepository bookingRepository,
            ReviewRepository reviewRepository,
            FavoriteRepository favoriteRepository,
            NotificationRepository notificationRepository
    ) {
        this.userRepository = userRepository;
        this.destinationRepository = destinationRepository;
        this.businessRepository = businessRepository;
        this.serviceRepository = serviceRepository;
        this.bookingRepository = bookingRepository;
        this.reviewRepository = reviewRepository;
        this.favoriteRepository = favoriteRepository;
        this.notificationRepository = notificationRepository;
    }

    @Transactional(readOnly = true)
    public AdminStatsResponse getAdminStats() {
        BigDecimal totalValue = bookingRepository.sumTotalConfirmedRevenue();
        return new AdminStatsResponse(
                userRepository.count(),
                userRepository.countByRole(Role.TOURIST),
                userRepository.countByRole(Role.BUSINESS_OWNER),
                destinationRepository.count(),
                businessRepository.count(),
                businessRepository.countByApprovalStatus(ApprovalStatus.PENDING),
                businessRepository.countByApprovalStatus(ApprovalStatus.APPROVED),
                bookingRepository.count(),
                bookingRepository.countByStatus(BookingStatus.PENDING),
                bookingRepository.countByStatus(BookingStatus.CONFIRMED),
                bookingRepository.countByStatus(BookingStatus.COMPLETED),
                reviewRepository.count(),
                reviewRepository.countByApprovedFalse(),
                totalValue == null ? BigDecimal.ZERO : totalValue
        );
    }

    @Transactional(readOnly = true)
    public OwnerStatsResponse getOwnerStats(Long ownerId) {
        var businesses = businessRepository.findByOwnerIdOrderByCreatedAtDesc(ownerId);
        long approved = businesses.stream().filter(b -> b.getApprovalStatus() == ApprovalStatus.APPROVED).count();
        long pending = businesses.stream().filter(b -> b.getApprovalStatus() == ApprovalStatus.PENDING).count();
        BigDecimal revenue = bookingRepository.sumConfirmedRevenueByOwner(ownerId);
        return new OwnerStatsResponse(
                businesses.size(),
                approved,
                pending,
                serviceRepository.countByBusinessOwnerId(ownerId),
                bookingRepository.countByBusinessOwnerId(ownerId),
                bookingRepository.countByBusinessOwnerIdAndStatus(ownerId, BookingStatus.PENDING),
                bookingRepository.countByBusinessOwnerIdAndStatus(ownerId, BookingStatus.CONFIRMED),
                bookingRepository.countByBusinessOwnerIdAndStatus(ownerId, BookingStatus.COMPLETED),
                revenue == null ? BigDecimal.ZERO : revenue
        );
    }

    @Transactional(readOnly = true)
    public TouristStatsResponse getTouristStats(Long touristId) {
        long upcoming = bookingRepository.countByTouristIdAndStatus(touristId, BookingStatus.PENDING)
                + bookingRepository.countByTouristIdAndStatus(touristId, BookingStatus.CONFIRMED);
        return new TouristStatsResponse(
                bookingRepository.countByTouristId(touristId),
                upcoming,
                bookingRepository.countByTouristIdAndStatus(touristId, BookingStatus.COMPLETED),
                favoriteRepository.countByTouristId(touristId),
                notificationRepository.countByUserIdAndReadFalse(touristId)
        );
    }
}
