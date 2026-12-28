package com.smarttourism.service;

import com.smarttourism.dto.ActivityDtos.ReviewRequest;
import com.smarttourism.dto.ActivityDtos.ReviewResponse;
import com.smarttourism.entity.Booking;
import com.smarttourism.entity.Business;
import com.smarttourism.entity.Review;
import com.smarttourism.enums.BookingStatus;
import com.smarttourism.enums.NotificationType;
import com.smarttourism.exception.BadRequestException;
import com.smarttourism.exception.ConflictException;
import com.smarttourism.exception.ForbiddenException;
import com.smarttourism.exception.ResourceNotFoundException;
import com.smarttourism.repository.BusinessRepository;
import com.smarttourism.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookingService bookingService;
    private final BusinessRepository businessRepository;
    private final NotificationService notificationService;

    public ReviewService(
            ReviewRepository reviewRepository,
            BookingService bookingService,
            BusinessRepository businessRepository,
            NotificationService notificationService
    ) {
        this.reviewRepository = reviewRepository;
        this.bookingService = bookingService;
        this.businessRepository = businessRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public ReviewResponse submit(Long touristId, ReviewRequest request) {
        Booking booking = bookingService.getEntityById(request.bookingId());
        if (!booking.getTourist().getId().equals(touristId)) {
            throw new ForbiddenException("You can only review your own completed bookings.");
        }
        if (booking.getStatus() != BookingStatus.COMPLETED) {
            throw new BadRequestException("Only completed bookings are eligible for reviews.");
        }
        if (reviewRepository.existsByBookingId(booking.getId())) {
            throw new ConflictException("You have already submitted a review for this booking.");
        }

        Review review = new Review();
        review.setBooking(booking);
        review.setTourist(booking.getTourist());
        review.setBusiness(booking.getBusiness());
        review.setRating(request.rating());
        review.setTitle(request.title() == null || request.title().isBlank() ? null : request.title().trim());
        review.setComment(request.comment().trim());
        review.setApproved(true);

        Review saved = reviewRepository.save(review);
        recalculateBusinessRating(booking.getBusiness().getId());

        notificationService.notifyUser(
                booking.getBusiness().getOwner(),
                "New " + saved.getRating() + "-Star Review",
                booking.getTourist().getFullName() + " reviewed " + booking.getBusiness().getName() + ".",
                NotificationType.REVIEW,
                "/business-detail.html?id=" + booking.getBusiness().getId()
        );
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getForBusiness(Long businessId) {
        return reviewRepository.findByBusinessIdAndApprovedTrueOrderByCreatedAtDesc(businessId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getMyReviews(Long touristId) {
        return reviewRepository.findByTouristIdOrderByCreatedAtDesc(touristId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getAllForAdmin() {
        return reviewRepository.findAllByOrderByCreatedAtDesc()
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public ReviewResponse moderate(Long reviewId, boolean approved) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found."));
        review.setApproved(approved);
        Review saved = reviewRepository.save(review);
        recalculateBusinessRating(saved.getBusiness().getId());
        return toResponse(saved);
    }

    @Transactional
    public void delete(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found."));
        Long businessId = review.getBusiness().getId();
        reviewRepository.delete(review);
        recalculateBusinessRating(businessId);
    }

    @Transactional
    public void recalculateBusinessRating(Long businessId) {
        Business business = businessRepository.findById(businessId).orElse(null);
        if (business == null) return;
        Double avg = reviewRepository.findAverageRatingByBusinessId(businessId);
        long count = reviewRepository.countByBusinessIdAndApprovedTrue(businessId);
        business.setAverageRating(avg == null ? BigDecimal.ZERO : BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP));
        business.setReviewCount((int) count);
        businessRepository.save(business);
    }

    private ReviewResponse toResponse(Review r) {
        return new ReviewResponse(
                r.getId(), r.getBooking().getId(),
                r.getTourist().getId(), r.getTourist().getFullName(),
                r.getBusiness().getId(), r.getBusiness().getName(),
                r.getRating(), r.getTitle(), r.getComment(),
                r.isApproved(), r.getCreatedAt()
        );
    }
}
