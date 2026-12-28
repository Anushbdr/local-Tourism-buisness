package com.smarttourism.service;

import com.smarttourism.dto.BusinessDtos.CategoryRequest;
import com.smarttourism.dto.BusinessDtos.CategoryResponse;
import com.smarttourism.entity.BusinessCategory;
import com.smarttourism.enums.ApprovalStatus;
import com.smarttourism.exception.ConflictException;
import com.smarttourism.exception.ResourceNotFoundException;
import com.smarttourism.repository.BusinessCategoryRepository;
import com.smarttourism.repository.BusinessRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class BusinessCategoryService {

    private final BusinessCategoryRepository categoryRepository;
    private final BusinessRepository businessRepository;

    public BusinessCategoryService(
            BusinessCategoryRepository categoryRepository,
            BusinessRepository businessRepository
    ) {
        this.categoryRepository = categoryRepository;
        this.businessRepository = businessRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAll() {
        return categoryRepository.findAllByOrderByNameAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public BusinessCategory getEntityById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Business category not found."));
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        String name = request.name().trim();
        String slug = toSlug(name);
        if (categoryRepository.existsByNameIgnoreCase(name) || categoryRepository.existsBySlug(slug)) {
            throw new ConflictException("Business category '" + name + "' already exists.");
        }
        BusinessCategory category = new BusinessCategory();
        category.setName(name);
        category.setSlug(slug);
        category.setDescription(request.description() == null ? null : request.description().trim());
        category.setIconName(request.iconName() == null || request.iconName().isBlank() ? "compass" : request.iconName().trim());
        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        BusinessCategory category = getEntityById(id);
        String name = request.name().trim();
        String slug = toSlug(name);
        if (!category.getName().equalsIgnoreCase(name) && categoryRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Another category with that name already exists.");
        }
        category.setName(name);
        category.setSlug(slug);
        category.setDescription(request.description() == null ? null : request.description().trim());
        if (request.iconName() != null && !request.iconName().isBlank()) {
            category.setIconName(request.iconName().trim());
        }
        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public void delete(Long id) {
        BusinessCategory category = getEntityById(id);
        categoryRepository.delete(category);
    }

    private CategoryResponse toResponse(BusinessCategory c) {
        long count = businessRepository.countByCategoryIdAndApprovalStatus(c.getId(), ApprovalStatus.APPROVED);
        return new CategoryResponse(c.getId(), c.getName(), c.getSlug(), c.getDescription(), c.getIconName(), count);
    }

    private String toSlug(String name) {
        return name.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }
}
