package com.smarttourism.repository;

import com.smarttourism.entity.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    List<Favorite> findByTouristIdOrderByCreatedAtDesc(Long touristId);
    Optional<Favorite> findByTouristIdAndBusinessId(Long touristId, Long businessId);
    boolean existsByTouristIdAndBusinessId(Long touristId, Long businessId);
    long countByTouristId(Long touristId);
}
