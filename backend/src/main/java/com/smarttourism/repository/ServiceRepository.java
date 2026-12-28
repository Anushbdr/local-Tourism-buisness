package com.smarttourism.repository;

import com.smarttourism.entity.ServiceItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ServiceRepository extends JpaRepository<ServiceItem, Long> {
    List<ServiceItem> findByBusinessIdOrderByPriceAsc(Long businessId);
    List<ServiceItem> findByBusinessIdAndAvailableTrueOrderByPriceAsc(Long businessId);
    long countByBusinessOwnerId(Long ownerId);
}
