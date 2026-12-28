package com.smarttourism.service;

import com.smarttourism.dto.BusinessDtos.*;
import com.smarttourism.entity.*;
import com.smarttourism.enums.ApprovalStatus;
import com.smarttourism.enums.NotificationType;
import com.smarttourism.enums.Role;
import com.smarttourism.exception.BadRequestException;
import com.smarttourism.exception.ForbiddenException;
import com.smarttourism.exception.ResourceNotFoundException;
import com.smarttourism.repository.BusinessImageRepository;
import com.smarttourism.repository.BusinessRepository;
import com.smarttourism.repository.FavoriteRepository;
import com.smarttourism.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@Service
public class BusinessService {

    private final BusinessRepository businessRepository;
    private final BusinessImageRepository imageRepository;
    private final BusinessCategoryService categoryService;
    private final DestinationService destinationService;
    private final UserService userService;
    private final UserRepository userRepository;
    private final FavoriteRepository favoriteRepository;
    private final FileStorageService fileStorageService;
    private final NotificationService notificationService;

    public BusinessService(
            BusinessRepository businessRepository,
            BusinessImageRepository imageRepository,
            BusinessCategoryService categoryService,
            DestinationService destinationService,
            UserService userService,
            UserRepository userRepository,
            FavoriteRepository favoriteRepository,
            FileStorageService fileStorageService,
            NotificationService notificationService
    ) {
        this.businessRepository = businessRepository;
        this.imageRepository = imageRepository;
        this.categoryService = categoryService;
        this.destinationService = destinationService;
        this.userService = userService;
        this.userRepository = userRepository;
        this.favoriteRepository = favoriteRepository;
        this.fileStorageService = fileStorageService;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public PagedResponse<BusinessSummaryResponse> searchPublic(
            String q,
            Long destinationId,
            Long categoryId,
            String district,
            String state,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String sortBy,
            int page,
            int size
    ) {
        Sort sort = switch (sortBy == null ? "rating" : sortBy.toLowerCase()) {
            case "price_asc", "lowest_price" -> Sort.by(Sort.Order.asc("basePrice"), Sort.Order.desc("averageRating"));
            case "newest" -> Sort.by(Sort.Order.desc("createdAt"));
            default -> Sort.by(Sort.Order.desc("averageRating"), Sort.Order.desc("reviewCount"), Sort.Order.desc("featured"), Sort.Order.asc("id"));
        };
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 48);
        Pageable pageable = PageRequest.of(safePage, safeSize, sort);

        Page<Business> result = businessRepository.searchPublic(
                ApprovalStatus.APPROVED,
                clean(q),
                destinationId,
                categoryId,
                clean(district),
                clean(state),
                minPrice,
                maxPrice,
                pageable
        );

        return new PagedResponse<>(
                result.getContent().stream().map(this::toSummary).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isFirst(),
                result.isLast()
        );
    }

    @Transactional(readOnly = true)
    public BusinessDetailResponse getDetail(Long id, Long currentUserId, boolean isAdmin) {
        Business business = getEntityById(id);
        boolean isOwner = currentUserId != null && business.getOwner().getId().equals(currentUserId);
        if (business.getApprovalStatus() != ApprovalStatus.APPROVED && !isOwner && !isAdmin) {
            throw new ResourceNotFoundException("Business not found or pending approval.");
        }
        boolean favorited = currentUserId != null && favoriteRepository.existsByTouristIdAndBusinessId(currentUserId, id);
        return toDetail(business, favorited);
    }

    @Transactional(readOnly = true)
    public List<BusinessSummaryResponse> getOwnerBusinesses(Long ownerId) {
        return businessRepository.findByOwnerIdOrderByCreatedAtDesc(ownerId)
                .stream().map(this::toSummary).toList();
    }

    @Transactional(readOnly = true)
    public List<BusinessSummaryResponse> getAllForAdmin(ApprovalStatus status) {
        List<Business> list = (status == null)
                ? businessRepository.findAllByOrderByCreatedAtDesc()
                : businessRepository.findByApprovalStatusOrderByCreatedAtDesc(status);
        return list.stream().map(this::toSummary).toList();
    }

    @Transactional
    public BusinessDetailResponse create(Long ownerId, BusinessRequest request) {
        User owner = userService.getEntityById(ownerId);
        if (owner.getRole() != Role.BUSINESS_OWNER && owner.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Only Business Owners can register businesses.");
        }
        BusinessCategory category = categoryService.getEntityById(request.categoryId());
        Destination destination = destinationService.getEntityById(request.destinationId());

        Business business = new Business();
        business.setOwner(owner);
        applyRequest(business, request, category, destination);
        business.setApprovalStatus(ApprovalStatus.PENDING);

        Business saved = businessRepository.save(business);

        // Notify admins of new pending business registration
        userRepository.findByRoleOrderByCreatedAtDesc(Role.ADMIN).forEach(admin ->
                notificationService.notifyUser(
                        admin,
                        "New Business Pending Approval",
                        saved.getName() + " (" + destination.getName() + ") was registered by " + owner.getFullName() + ".",
                        NotificationType.APPROVAL,
                        "/admin-dashboard.html"
                )
        );

        return toDetail(saved, false);
    }

    @Transactional
    public BusinessDetailResponse update(Long businessId, Long actorId, boolean isAdmin, BusinessRequest request) {
        Business business = getEntityById(businessId);
        verifyOwnership(business, actorId, isAdmin);

        BusinessCategory category = categoryService.getEntityById(request.categoryId());
        Destination destination = destinationService.getEntityById(request.destinationId());
        applyRequest(business, request, category, destination);

        // If a previously rejected business is edited by owner, resubmit for review
        if (!isAdmin && business.getApprovalStatus() == ApprovalStatus.REJECTED) {
            business.setApprovalStatus(ApprovalStatus.PENDING);
            business.setRejectionReason(null);
        }

        return toDetail(businessRepository.save(business), false);
    }

    private void deleteAfterCommit(String url) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                fileStorageService.deleteImageIfLocal(url);
            }
        });
    }

    @Transactional
    public void delete(Long businessId, Long actorId, boolean isAdmin) {
        Business business = getEntityById(businessId);
        verifyOwnership(business, actorId, isAdmin);
        for (BusinessImage img : business.getImages()) {
            deleteAfterCommit(img.getImageUrl());
        }
        businessRepository.delete(business);
    }

    @Transactional
    public BusinessImageResponse uploadImage(Long businessId, Long actorId, boolean isAdmin, MultipartFile file, String altText, boolean primary) {
        Business business = getEntityById(businessId);
        verifyOwnership(business, actorId, isAdmin);

        String url = fileStorageService.storeImage(file, "businesses");
        long existingCount = imageRepository.countByBusinessId(businessId);
        boolean setPrimary = primary || existingCount == 0;

        if (setPrimary) {
            business.getImages().forEach(img -> img.setPrimaryImage(false));
        }

        BusinessImage image = new BusinessImage();
        image.setBusiness(business);
        image.setImageUrl(url);
        image.setAltText(altText == null || altText.isBlank() ? business.getName() : altText.trim());
        image.setPrimaryImage(setPrimary);
        image.setSortOrder((int) existingCount);

        BusinessImage saved = imageRepository.save(image);
        return new BusinessImageResponse(saved.getId(), saved.getImageUrl(), saved.getAltText(), saved.isPrimaryImage(), saved.getSortOrder());
    }

    @Transactional
    public void deleteImage(Long businessId, Long imageId, Long actorId, boolean isAdmin) {
        Business business = getEntityById(businessId);
        verifyOwnership(business, actorId, isAdmin);
        BusinessImage image = imageRepository.findById(imageId)
                .orElseThrow(() -> new ResourceNotFoundException("Image not found."));
        if (!image.getBusiness().getId().equals(businessId)) {
            throw new BadRequestException("Image does not belong to this business.");
        }
        deleteAfterCommit(image.getImageUrl());
        imageRepository.delete(image);
    }

    @Transactional
    public BusinessSummaryResponse decideApproval(Long businessId, ApprovalDecisionRequest decision) {
        Business business = getEntityById(businessId);
        if (decision.status() == ApprovalStatus.REJECTED &&
                (decision.rejectionReason() == null || decision.rejectionReason().isBlank())) {
            throw new BadRequestException("Please provide a reason when rejecting a business.");
        }
        business.setApprovalStatus(decision.status());
        business.setRejectionReason(decision.status() == ApprovalStatus.REJECTED ? decision.rejectionReason().trim() : null);
        if (decision.featured() != null) {
            business.setFeatured(decision.featured());
        }
        Business saved = businessRepository.save(business);

        String message = switch (decision.status()) {
            case APPROVED -> "Congratulations! '" + saved.getName() + "' is now live in public search results.";
            case REJECTED -> "'" + saved.getName() + "' was rejected. Reason: " + saved.getRejectionReason();
            case PENDING -> "'" + saved.getName() + "' was moved back to pending review.";
        };
        notificationService.notifyUser(
                saved.getOwner(),
                "Business Status: " + decision.status().name(),
                message,
                NotificationType.APPROVAL,
                "/owner-dashboard.html"
        );
        return toSummary(saved);
    }

    @Transactional(readOnly = true)
    public Business getEntityById(Long id) {
        return businessRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found."));
    }

    public void verifyOwnership(Business business, Long actorId, boolean isAdmin) {
        if (!isAdmin && !business.getOwner().getId().equals(actorId)) {
            throw new ForbiddenException("You do not have permission to manage another owner's business.");
        }
    }

    private void applyRequest(Business b, BusinessRequest req, BusinessCategory cat, Destination dest) {
        b.setName(req.name().trim());
        b.setCategory(cat);
        b.setDestination(dest);
        b.setDescription(req.description().trim());
        b.setAddress(req.address().trim());
        b.setContactNumber(req.contactNumber().trim());
        b.setEmail(req.email().trim().toLowerCase());
        b.setBasePrice(req.basePrice());
        b.setPriceUnit(req.priceUnit().trim());
        b.setWebsite(clean(req.website()));
    }

    public BusinessSummaryResponse toSummary(Business b) {
        String primaryImg = b.getImages().stream()
                .filter(BusinessImage::isPrimaryImage)
                .map(BusinessImage::getImageUrl)
                .findFirst()
                .orElseGet(() -> b.getImages().isEmpty() ? b.getDestination().getImageUrl() : b.getImages().get(0).getImageUrl());

        return new BusinessSummaryResponse(
                b.getId(), b.getName(),
                b.getOwner().getId(), b.getOwner().getFullName(),
                b.getCategory().getId(), b.getCategory().getName(),
                b.getDestination().getId(), b.getDestination().getName(),
                b.getDestination().getDistrict(), b.getDestination().getState(),
                b.getBasePrice(), b.getPriceUnit(),
                primaryImg, b.getApprovalStatus(), b.getRejectionReason(),
                b.getAverageRating(), b.getReviewCount(), b.isFeatured(), b.getCreatedAt()
        );
    }

    private BusinessDetailResponse toDetail(Business b, boolean favorited) {
        List<BusinessImageResponse> images = b.getImages().stream()
                .map(i -> new BusinessImageResponse(i.getId(), i.getImageUrl(), i.getAltText(), i.isPrimaryImage(), i.getSortOrder()))
                .toList();
        List<ServiceResponse> services = b.getServices().stream()
                .map(s -> new ServiceResponse(
                        s.getId(), b.getId(), b.getName(),
                        s.getName(), s.getDescription(), s.getPrice(),
                        s.getPriceUnit(), s.getDuration(), s.getMaxCapacity(), s.isAvailable()
                )).toList();

        return new BusinessDetailResponse(
                b.getId(), b.getName(),
                b.getOwner().getId(), b.getOwner().getFullName(),
                b.getCategory().getId(), b.getCategory().getName(),
                b.getDestination().getId(), b.getDestination().getName(),
                b.getDestination().getDistrict(), b.getDestination().getState(),
                b.getDescription(), b.getAddress(), b.getContactNumber(), b.getEmail(),
                b.getBasePrice(), b.getPriceUnit(), b.getWebsite(),
                b.getApprovalStatus(), b.getRejectionReason(),
                b.getAverageRating(), b.getReviewCount(), b.isFeatured(),
                images, services, favorited, b.getCreatedAt()
        );
    }

    private String clean(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}

