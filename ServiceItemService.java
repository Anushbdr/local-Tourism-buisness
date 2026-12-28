package com.smarttourism.service;

import com.smarttourism.dto.BusinessDtos.ServiceRequest;
import com.smarttourism.dto.BusinessDtos.ServiceResponse;
import com.smarttourism.entity.Business;
import com.smarttourism.entity.ServiceItem;
import com.smarttourism.enums.ApprovalStatus;
import com.smarttourism.exception.ResourceNotFoundException;
import com.smarttourism.repository.ServiceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ServiceItemService {

    private final ServiceRepository serviceRepository;
    private final BusinessService businessService;

    public ServiceItemService(ServiceRepository serviceRepository, BusinessService businessService) {
        this.serviceRepository = serviceRepository;
        this.businessService = businessService;
    }

    @Transactional(readOnly = true)
    public List<ServiceResponse> getByBusinessPublic(Long businessId, Long currentUserId, boolean isAdmin) {
        Business business = businessService.getEntityById(businessId);
        boolean isOwner = currentUserId != null && business.getOwner().getId().equals(currentUserId);
        if (business.getApprovalStatus() != ApprovalStatus.APPROVED && !isOwner && !isAdmin) {
            throw new ResourceNotFoundException("Business not found.");
        }
        List<ServiceItem> items = (isOwner || isAdmin)
                ? serviceRepository.findByBusinessIdOrderByPriceAsc(businessId)
                : serviceRepository.findByBusinessIdAndAvailableTrueOrderByPriceAsc(businessId);
        return items.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ServiceItem getEntityById(Long id) {
        return serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found."));
    }

    @Transactional
    public ServiceResponse create(Long businessId, Long actorId, boolean isAdmin, ServiceRequest request) {
        Business business = businessService.getEntityById(businessId);
        businessService.verifyOwnership(business, actorId, isAdmin);

        ServiceItem item = new ServiceItem();
        item.setBusiness(business);
        applyRequest(item, request);
        return toResponse(serviceRepository.save(item));
    }

    @Transactional
    public ServiceResponse update(Long serviceId, Long actorId, boolean isAdmin, ServiceRequest request) {
        ServiceItem item = getEntityById(serviceId);
        businessService.verifyOwnership(item.getBusiness(), actorId, isAdmin);
        applyRequest(item, request);
        return toResponse(serviceRepository.save(item));
    }

    @Transactional
    public void delete(Long serviceId, Long actorId, boolean isAdmin) {
        ServiceItem item = getEntityById(serviceId);
        businessService.verifyOwnership(item.getBusiness(), actorId, isAdmin);
        serviceRepository.delete(item);
    }

    private void applyRequest(ServiceItem s, ServiceRequest req) {
        s.setName(req.name().trim());
        s.setDescription(req.description() == null ? null : req.description().trim());
        s.setPrice(req.price());
        s.setPriceUnit(req.priceUnit().trim());
        s.setDuration(req.duration() == null ? null : req.duration().trim());
        s.setMaxCapacity(req.maxCapacity());
        s.setAvailable(req.available());
    }

    private ServiceResponse toResponse(ServiceItem s) {
        return new ServiceResponse(
                s.getId(), s.getBusiness().getId(), s.getBusiness().getName(),
                s.getName(), s.getDescription(), s.getPrice(),
                s.getPriceUnit(), s.getDuration(), s.getMaxCapacity(), s.isAvailable()
        );
    }
}
