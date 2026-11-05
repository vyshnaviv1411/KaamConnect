
package com.example.demo.serviceimpl;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.ServiceCategoryRequest;
import com.example.demo.dto.ServiceCategoryResponse;
import com.example.demo.dto.ServiceSpecialisationRequest;
import com.example.demo.dto.ServiceSpecialisationResponse;

import com.example.demo.entity.ServiceCategory;
import com.example.demo.entity.ServiceSpecialisation;

import com.example.demo.repository.ServiceCategoryRepository;
import com.example.demo.repository.ServiceSpecialisationRepository;

import com.example.demo.service.ServiceCategoryAdminService;

@Service
@Transactional
public class ServiceCategoryAdminServiceImpl
        implements ServiceCategoryAdminService {

    private final ServiceCategoryRepository categoryRepository;
    private final ServiceSpecialisationRepository specialisationRepository;

    public ServiceCategoryAdminServiceImpl(
            ServiceCategoryRepository categoryRepository,
            ServiceSpecialisationRepository specialisationRepository) {

        this.categoryRepository = categoryRepository;
        this.specialisationRepository = specialisationRepository;
    }

    // ==================================================
    // CATEGORY MANAGEMENT
    // ==================================================

    @Override
    public ServiceCategoryResponse createCategory(
            ServiceCategoryRequest request) {

        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Category details are required"
            );
        }

        String name = normalize(request.getCategoryName());

        if (categoryRepository.existsByCategoryNameIgnoreCase(name)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A category with this name already exists"
            );
        }

        ServiceCategory category = new ServiceCategory();

        category.setCategoryName(name);
        category.setDescription(
                normalizeDescription(request.getDescription())
        );
        category.setActive(true);

        return convertCategoryToResponse(saveCategory(category));
    }

    @Override
    public ServiceCategoryResponse updateCategory(
            Long categoryId,
            ServiceCategoryRequest request) {

        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Category details are required"
            );
        }

        ServiceCategory category = getCategoryEntity(categoryId);
        String name = normalize(request.getCategoryName());

        categoryRepository.findByCategoryNameIgnoreCase(name)
                .ifPresent(existing -> {
                    if (!existing.getCategoryId().equals(categoryId)) {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "Another category already uses this name"
                        );
                    }
                });

        category.setCategoryName(name);
        category.setDescription(
                normalizeDescription(request.getDescription())
        );

        return convertCategoryToResponse(saveCategory(category));
    }

    @Override
    @Transactional(readOnly = true)
    public ServiceCategoryResponse getCategory(Long categoryId) {

        return convertCategoryToResponse(
                getCategoryEntity(categoryId)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceCategoryResponse> getAllCategories() {

        return categoryRepository.findAllByOrderByCategoryNameAsc()
                .stream()
                .map(this::convertCategoryToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceCategoryResponse> getActiveCategories() {

        return categoryRepository.findByActiveTrueOrderByCategoryNameAsc()
                .stream()
                .map(this::convertCategoryToResponse)
                .toList();
    }

    @Override
    public ServiceCategoryResponse changeCategoryStatus(
            Long categoryId,
            boolean active) {

        ServiceCategory category = getCategoryEntity(categoryId);

        category.setActive(active);

        if (!active) {

            // Deactivating a category also deactivates all its
            // specialisations so they cannot remain selectable.
            List<ServiceSpecialisation> specialisations =
                    specialisationRepository.findByCategory_CategoryId(
                            categoryId
                    );

            for (ServiceSpecialisation specialisation : specialisations) {
                specialisation.setActive(false);
            }

            specialisationRepository.saveAll(specialisations);
        }

        return convertCategoryToResponse(
                categoryRepository.save(category)
        );
    }

    // ==================================================
    // SPECIALISATION MANAGEMENT
    // ==================================================

    @Override
    public ServiceSpecialisationResponse createSpecialisation(
            ServiceSpecialisationRequest request) {

        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Specialisation details are required"
            );
        }

        ServiceCategory category =
                getActiveCategoryEntity(request.getCategoryId());

        String name = normalize(request.getSpecialisationName());

        if (specialisationRepository
                .existsByCategory_CategoryIdAndSpecialisationNameIgnoreCase(
                        category.getCategoryId(),
                        name
                )) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This specialisation already exists in the selected category"
            );
        }

        ServiceSpecialisation specialisation =
                new ServiceSpecialisation();

        specialisation.setCategory(category);
        specialisation.setSpecialisationName(name);
        specialisation.setDescription(
                normalizeDescription(request.getDescription())
        );
        specialisation.setActive(true);

        return convertSpecialisationToResponse(
                saveSpecialisation(specialisation)
        );
    }

    @Override
    public ServiceSpecialisationResponse updateSpecialisation(
            Long specialisationId,
            ServiceSpecialisationRequest request) {

        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Specialisation details are required"
            );
        }

        ServiceSpecialisation specialisation =
                getSpecialisationEntity(specialisationId);

        ServiceCategory category =
                getActiveCategoryEntity(request.getCategoryId());

        String name = normalize(request.getSpecialisationName());

        specialisationRepository
                .findByCategory_CategoryIdAndSpecialisationNameIgnoreCase(
                        category.getCategoryId(),
                        name
                )
                .ifPresent(existing -> {
                    if (!existing.getSpecialisationId()
                            .equals(specialisationId)) {

                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "This specialisation already exists in the selected category"
                        );
                    }
                });

        specialisation.setCategory(category);
        specialisation.setSpecialisationName(name);
        specialisation.setDescription(
                normalizeDescription(request.getDescription())
        );

        return convertSpecialisationToResponse(
                saveSpecialisation(specialisation)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceSpecialisationResponse> getSpecialisationsByCategory(
            Long categoryId) {

        getCategoryEntity(categoryId);

        return specialisationRepository
                .findByCategory_CategoryIdOrderBySpecialisationNameAsc(
                        categoryId
                )
                .stream()
                .map(this::convertSpecialisationToResponse)
                .toList();
    }

    @Override
    public ServiceSpecialisationResponse changeSpecialisationStatus(
            Long specialisationId,
            boolean active) {

        ServiceSpecialisation specialisation =
                getSpecialisationEntity(specialisationId);

        if (active && !Boolean.TRUE.equals(
                specialisation.getCategory().getActive())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot activate a specialisation under an inactive category"
            );
        }

        specialisation.setActive(active);

        return convertSpecialisationToResponse(
                saveSpecialisation(specialisation)
        );
    }

    // ==================================================
    // REPOSITORY SAVE HELPERS
    // ==================================================

    private ServiceCategory saveCategory(ServiceCategory category) {

        try {
            return categoryRepository.save(category);
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A category with this name already exists"
            );
        }
    }

    private ServiceSpecialisation saveSpecialisation(
            ServiceSpecialisation specialisation) {

        try {
            return specialisationRepository.save(specialisation);
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This specialisation already exists in the selected category"
            );
        }
    }

    // ==================================================
    // HELPER METHODS
    // ==================================================

    private ServiceCategory getCategoryEntity(Long categoryId) {

        if (categoryId == null || categoryId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid category ID"
            );
        }

        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Service category not found"
                ));
    }

    private ServiceCategory getActiveCategoryEntity(Long categoryId) {

        ServiceCategory category = getCategoryEntity(categoryId);

        if (!Boolean.TRUE.equals(category.getActive())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Selected category is inactive"
            );
        }

        return category;
    }

    private ServiceSpecialisation getSpecialisationEntity(
            Long specialisationId) {

        if (specialisationId == null || specialisationId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid specialisation ID"
            );
        }

        return specialisationRepository.findById(specialisationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Service specialisation not found"
                ));
    }

    private String normalize(String value) {

        if (value == null || value.trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Required text cannot be empty"
            );
        }

        String normalized = value.trim().replaceAll("\\s+", " ");

        if (normalized.length() > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Name cannot exceed 100 characters"
            );
        }

        return normalized;
    }

    private String normalizeDescription(String description) {

        if (description == null || description.isBlank()) {
            return null;
        }

        String normalized = description.trim();

        if (normalized.length() > 500) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Description cannot exceed 500 characters"
            );
        }

        return normalized;
    }

    // ==================================================
    // DTO CONVERSION
    // ==================================================

    private ServiceCategoryResponse convertCategoryToResponse(
            ServiceCategory category) {

        ServiceCategoryResponse response =
                new ServiceCategoryResponse();

        response.setCategoryId(category.getCategoryId());
        response.setCategoryName(category.getCategoryName());
        response.setDescription(category.getDescription());
        response.setActive(category.getActive());
        response.setCreatedAt(category.getCreatedAt());
        response.setUpdatedAt(category.getUpdatedAt());

        return response;
    }

    private ServiceSpecialisationResponse convertSpecialisationToResponse(
            ServiceSpecialisation specialisation) {

        ServiceSpecialisationResponse response =
                new ServiceSpecialisationResponse();

        response.setSpecialisationId(
                specialisation.getSpecialisationId()
        );

        response.setCategoryId(
                specialisation.getCategory().getCategoryId()
        );

        response.setCategoryName(
                specialisation.getCategory().getCategoryName()
        );

        response.setSpecialisationName(
                specialisation.getSpecialisationName()
        );

        response.setDescription(specialisation.getDescription());
        response.setActive(specialisation.getActive());
        response.setCreatedAt(specialisation.getCreatedAt());
        response.setUpdatedAt(specialisation.getUpdatedAt());

        return response;
    }
}
