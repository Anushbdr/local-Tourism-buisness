package com.smarttourism.service;

import com.smarttourism.dto.BusinessDtos.BusinessSummaryResponse;
import com.smarttourism.entity.Business;
import com.smarttourism.entity.Favorite;
import com.smarttourism.entity.User;
import com.smarttourism.enums.ApprovalStatus;
import com.smarttourism.exception.BadRequestException;
import com.smarttourism.repository.FavoriteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final BusinessService businessService;
    private final UserService userService;

    public FavoriteService(
            FavoriteRepository favoriteRepository,
            BusinessService businessService,
            UserService userService
    ) {
        this.favoriteRepository = favoriteRepository;
        this.businessService = businessService;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public List<BusinessSummaryResponse> getMyFavorites(Long touristId) {
        return favoriteRepository.findByTouristIdOrderByCreatedAtDesc(touristId).stream()
                .map(fav -> businessService.toSummary(fav.getBusiness()))
                .toList();
    }

    @Transactional
    public void addFavorite(Long touristId, Long businessId) {
        if (favoriteRepository.existsByTouristIdAndBusinessId(touristId, businessId)) {
            return;
        }
        User tourist = userService.getEntityById(touristId);
        Business business = businessService.getEntityById(businessId);
        if (business.getApprovalStatus() != ApprovalStatus.APPROVED) {
            throw new BadRequestException("Only approved businesses can be added to favorites.");
        }
        Favorite favorite = new Favorite();
        favorite.setTourist(tourist);
        favorite.setBusiness(business);
        favoriteRepository.save(favorite);
    }

    @Transactional
    public void removeFavorite(Long touristId, Long businessId) {
        favoriteRepository.findByTouristIdAndBusinessId(touristId, businessId)
                .ifPresent(favoriteRepository::delete);
    }
}
