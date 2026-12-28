package com.smarttourism.service;

import com.smarttourism.dto.DestinationDtos.DestinationRequest;
import com.smarttourism.dto.DestinationDtos.DestinationResponse;
import com.smarttourism.entity.Destination;
import com.smarttourism.enums.ApprovalStatus;
import com.smarttourism.enums.DestinationCategory;
import com.smarttourism.exception.ConflictException;
import com.smarttourism.exception.ResourceNotFoundException;
import com.smarttourism.repository.BusinessRepository;
import com.smarttourism.repository.DestinationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class DestinationService {

    private final DestinationRepository destinationRepository;
    private final BusinessRepository businessRepository;
    private final FileStorageService fileStorageService;

    public DestinationService(
            DestinationRepository destinationRepository,
            BusinessRepository businessRepository,
            FileStorageService fileStorageService
    ) {
        this.destinationRepository = destinationRepository;
        this.businessRepository = businessRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional(readOnly = true)
    public List<DestinationResponse> search(String q, DestinationCategory category, String district, String state) {
        return destinationRepository.search(clean(q), category, clean(district), clean(state))
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<DestinationResponse> getFeatured() {
        return destinationRepository.findByFeaturedTrueOrderByNameAsc()
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<String> getDistricts(String state) {
        String targetState = (state == null || state.isBlank()) ? "Karnataka" : state.trim();
        return destinationRepository.findDistrictsByState(targetState);
    }

    @Transactional(readOnly = true)
    public List<String> getStates() {
        return destinationRepository.findAllStates();
    }

    @Transactional(readOnly = true)
    public Destination getEntityById(Long id) {
        return destinationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Destination not found."));
    }

    @Transactional(readOnly = true)
    public DestinationResponse getById(Long id) {
        return toResponse(getEntityById(id));
    }

    @Transactional
    public DestinationResponse create(DestinationRequest request) {
        String state = (request.state() == null || request.state().isBlank()) ? "Karnataka" : request.state().trim();
        if (destinationRepository.existsByNameIgnoreCaseAndStateIgnoreCase(request.name().trim(), state)) {
            throw new ConflictException("Destination '" + request.name().trim() + "' already exists in " + state + ".");
        }
        Destination destination = new Destination();
        applyRequest(destination, request, state);
        return toResponse(destinationRepository.save(destination));
    }

    @Transactional
    public DestinationResponse update(Long id, DestinationRequest request) {
        Destination destination = getEntityById(id);
        String state = (request.state() == null || request.state().isBlank()) ? "Karnataka" : request.state().trim();
        boolean nameChanged = !destination.getName().equalsIgnoreCase(request.name().trim())
                || !destination.getState().equalsIgnoreCase(state);
        if (nameChanged && destinationRepository.existsByNameIgnoreCaseAndStateIgnoreCase(request.name().trim(), state)) {
            throw new ConflictException("Another destination with that name already exists in " + state + ".");
        }
        applyRequest(destination, request, state);
        return toResponse(destinationRepository.save(destination));
    }

    @Transactional
    public DestinationResponse uploadImage(Long id, MultipartFile file) {
        Destination destination = getEntityById(id);
        String oldUrl = destination.getImageUrl();
        String newUrl = fileStorageService.storeImage(file, "destinations");
        destination.setImageUrl(newUrl);
        Destination saved = destinationRepository.save(destination);
        fileStorageService.deleteImageIfLocal(oldUrl);
        return toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        Destination destination = getEntityById(id);
        fileStorageService.deleteImageIfLocal(destination.getImageUrl());
        destinationRepository.delete(destination);
    }

    private void applyRequest(Destination d, DestinationRequest req, String state) {
        d.setName(req.name().trim());
        d.setDistrict(req.district().trim());
        d.setState(state);
        d.setCountry((req.country() == null || req.country().isBlank()) ? "India" : req.country().trim());
        d.setCategory(req.category());
        d.setDescription(req.description().trim());
        d.setLocation(req.location().trim());
        d.setBestTimeToVisit(clean(req.bestTimeToVisit()));
        d.setAttractions(clean(req.attractions()));
        if (req.imageUrl() != null && !req.imageUrl().isBlank()) {
            d.setImageUrl(req.imageUrl().trim());
        }
        d.setFeatured(req.featured());
    }

    private DestinationResponse toResponse(Destination d) {
        long count = businessRepository.countByDestinationIdAndApprovalStatus(d.getId(), ApprovalStatus.APPROVED);
        return new DestinationResponse(
                d.getId(), d.getName(), d.getDistrict(), d.getState(), d.getCountry(),
                d.getCategory(), d.getDescription(), d.getLocation(),
                d.getBestTimeToVisit(), d.getAttractions(), d.getImageUrl(),
                d.isFeatured(), count, d.getCreatedAt()
        );
    }

    private String clean(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
