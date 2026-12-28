package com.smarttourism.repository;

import com.smarttourism.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    boolean existsByBookingId(Long bookingId);
    List<Review> findByBusinessIdAndApprovedTrueOrderByCreatedAtDesc(Long businessId);
    List<Review> findByTouristIdOrderByCreatedAtDesc(Long touristId);
    List<Review> findAllByOrderByCreatedAtDesc();
    long countByBusinessIdAndApprovedTrue(Long businessId);
    long countByApprovedFalse();

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.business.id = :businessId AND r.approved = true")
    Double findAverageRatingByBusinessId(@Param("businessId") Long businessId);

    @Query("SELECT r.booking.id FROM Review r WHERE r.tourist.id = :touristId")
    List<Long> findReviewedBookingIdsByTourist(@Param("touristId") Long touristId);
}
