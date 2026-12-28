package com.smarttourism.repository;

import com.smarttourism.entity.Destination;
import com.smarttourism.enums.DestinationCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface DestinationRepository extends JpaRepository<Destination, Long> {
    boolean existsByNameIgnoreCaseAndStateIgnoreCase(String name, String state);
    List<Destination> findByFeaturedTrueOrderByNameAsc();
    List<Destination> findAllByOrderByNameAsc();

    @Query("""
            SELECT d FROM Destination d
            WHERE (:q IS NULL OR LOWER(d.name) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(d.district) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(d.state) LIKE LOWER(CONCAT('%', :q, '%')))
              AND (:category IS NULL OR d.category = :category)
              AND (:district IS NULL OR LOWER(d.district) = LOWER(:district))
              AND (:state IS NULL OR LOWER(d.state) = LOWER(:state))
            ORDER BY d.featured DESC, d.name ASC
            """)
    List<Destination> search(
            @Param("q") String query,
            @Param("category") DestinationCategory category,
            @Param("district") String district,
            @Param("state") String state
    );

    @Query("SELECT DISTINCT d.district FROM Destination d WHERE LOWER(d.state) = LOWER(:state) ORDER BY d.district ASC")
    List<String> findDistrictsByState(@Param("state") String state);

    @Query("SELECT DISTINCT d.state FROM Destination d ORDER BY d.state ASC")
    List<String> findAllStates();
}
