package com.smarttourism.repository;

import com.smarttourism.entity.BusinessImage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BusinessImageRepository extends JpaRepository<BusinessImage, Long> {
    List<BusinessImage> findByBusinessIdOrderByPrimaryImageDescSortOrderAscIdAsc(Long businessId);
    long countByBusinessId(Long businessId);
}
