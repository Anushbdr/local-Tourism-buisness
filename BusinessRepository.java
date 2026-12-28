package com.smarttourism.repository;

import com.smarttourism.entity.Business;
import com.smarttourism.enums.ApprovalStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface BusinessRepository extends JpaRepository<Business, Long> {

    List<Business> findByOwnerIdOrderByCreatedAtDesc(Long ownerId);

    List<Business> findByApprovalStatusOrderByCreatedAtDesc(ApprovalStatus status);

    List<Business> findAllByOrderByCreatedAtDesc();

    List<Business> findTop6ByApprovalStatusAndFeaturedTrueOrderByAverageRatingDesc(ApprovalStatus status);

    List<Business> findByDestinationIdAndApprovalStatusOrderByAverageRatingDesc(Long destinationId, ApprovalStatus status);

    long countByApprovalStatus(ApprovalStatus status);

    long countByOwnerId(Long ownerId);

    long countByDestinationIdAndApprovalStatus(Long destinationId, ApprovalStatus status);

    long countByCategoryIdAndApprovalStatus(Long categoryId, ApprovalStatus status);

    @Query("""
            SELECT b FROM Business b
            JOIN b.destination d
            JOIN b.category c
            WHERE b.approvalStatus = :status
              AND (:q IS NULL OR LOWER(b.name) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(d.name) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(d.district) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(c.name) LIKE LOWER(CONCAT('%', :q, '%')))
              AND (:destinationId IS NULL OR d.id = :destinationId)
              AND (:categoryId IS NULL OR c.id = :categoryId)
              AND (:district IS NULL OR LOWER(d.district) = LOWER(:district))
              AND (:state IS NULL OR LOWER(d.state) = LOWER(:state))
              AND (:minPrice IS NULL OR b.basePrice >= :minPrice)
              AND (:maxPrice IS NULL OR b.basePrice <= :maxPrice)
            """)
    Page<Business> searchPublic(
            @Param("status") ApprovalStatus status,
            @Param("q") String query,
            @Param("destinationId") Long destinationId,
            @Param("categoryId") Long categoryId,
            @Param("district") String district,
            @Param("state") String state,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            Pageable pageable
    );
}
