package com.smarttourism.repository;

import com.smarttourism.entity.Booking;
import com.smarttourism.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByTouristIdOrderByCreatedAtDesc(Long touristId);
    List<Booking> findByBusinessOwnerIdOrderByCreatedAtDesc(Long ownerId);
    List<Booking> findByBusinessIdOrderByCreatedAtDesc(Long businessId);
    List<Booking> findAllByOrderByCreatedAtDesc();

    long countByTouristId(Long touristId);
    long countByTouristIdAndStatus(Long touristId, BookingStatus status);
    long countByBusinessOwnerId(Long ownerId);
    long countByBusinessOwnerIdAndStatus(Long ownerId, BookingStatus status);
    long countByStatus(BookingStatus status);

    @Query("""
            SELECT COALESCE(SUM(b.totalAmount), 0)
            FROM Booking b
            WHERE b.business.owner.id = :ownerId
              AND b.status IN ('CONFIRMED', 'COMPLETED')
            """)
    BigDecimal sumConfirmedRevenueByOwner(@Param("ownerId") Long ownerId);

    @Query("""
            SELECT COALESCE(SUM(b.totalAmount), 0)
            FROM Booking b
            WHERE b.status IN ('CONFIRMED', 'COMPLETED')
            """)
    BigDecimal sumTotalConfirmedRevenue();
}
