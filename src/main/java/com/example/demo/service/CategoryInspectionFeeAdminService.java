
package com.example.demo.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.CategoryInspectionFeeConfigurationRequest;
import com.example.demo.dto.CategoryInspectionFeeConfigurationResponse;
import com.example.demo.entity.CategoryInspectionFeeConfiguration;
import com.example.demo.entity.ServiceCategory;
import com.example.demo.repository.CategoryInspectionFeeConfigurationRepository;

import jakarta.persistence.EntityManager;

@Service
@Transactional
public class CategoryInspectionFeeAdminService {

    private final CategoryInspectionFeeConfigurationRepository
            configurationRepository;

    private final EntityManager entityManager;

    public CategoryInspectionFeeAdminService(
            CategoryInspectionFeeConfigurationRepository configurationRepository,
            EntityManager entityManager) {

        this.configurationRepository = configurationRepository;
        this.entityManager = entityManager;
    }

    // CREATE CATEGORY INSPECTION FEE CONFIGURATION
    public CategoryInspectionFeeConfigurationResponse create(
            Long categoryId,
            CategoryInspectionFeeConfigurationRequest request) {

        validateRequest(request);

        ServiceCategory category = getActiveCategory(categoryId);

        if (configurationRepository
                .existsByCategory_CategoryId(categoryId)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Inspection fee configuration already exists for this category"
            );
        }

        CategoryInspectionFeeConfiguration configuration =
                new CategoryInspectionFeeConfiguration();

        configuration.setCategory(category);

        applyRequest(configuration, request);

        CategoryInspectionFeeConfiguration saved =
                configurationRepository.save(configuration);

        return toResponse(saved);
    }

    // GET CONFIGURATION BY CATEGORY ID
    @Transactional(readOnly = true)
    public CategoryInspectionFeeConfigurationResponse getByCategoryId(
            Long categoryId) {

        CategoryInspectionFeeConfiguration configuration =
                configurationRepository
                        .findByCategory_CategoryId(categoryId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Category inspection fee configuration not found"
                        ));

        return toResponse(configuration);
    }

    // GET ALL CATEGORY CONFIGURATIONS
    @Transactional(readOnly = true)
    public List<CategoryInspectionFeeConfigurationResponse> getAll() {

        return configurationRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // UPDATE CATEGORY INSPECTION FEE CONFIGURATION
    public CategoryInspectionFeeConfigurationResponse update(
            Long categoryId,
            CategoryInspectionFeeConfigurationRequest request) {

        validateRequest(request);

        getActiveCategory(categoryId);

        CategoryInspectionFeeConfiguration configuration =
                configurationRepository
                        .findByCategory_CategoryId(categoryId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Category inspection fee configuration not found"
                        ));

        applyRequest(configuration, request);

        CategoryInspectionFeeConfiguration updated =
                configurationRepository.save(configuration);

        return toResponse(updated);
    }

    // ACTIVATE OR DEACTIVATE CATEGORY PRICING
    public CategoryInspectionFeeConfigurationResponse updateStatus(
            Long categoryId,
            Boolean active) {

        if (active == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Active status is required"
            );
        }

        if (Boolean.TRUE.equals(active)) {
            getActiveCategory(categoryId);
        }

        CategoryInspectionFeeConfiguration configuration =
                configurationRepository
                        .findByCategory_CategoryId(categoryId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Category inspection fee configuration not found"
                        ));

        configuration.setActive(active);

        CategoryInspectionFeeConfiguration updated =
                configurationRepository.save(configuration);

        return toResponse(updated);
    }

    // FIND AND VALIDATE SERVICE CATEGORY
    private ServiceCategory getActiveCategory(Long categoryId) {

        if (categoryId == null || categoryId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Valid category ID is required"
            );
        }

        ServiceCategory category =
                entityManager.find(ServiceCategory.class, categoryId);

        if (category == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Service category not found"
            );
        }

        if (!Boolean.TRUE.equals(category.getActive())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot configure pricing for an inactive service category"
            );
        }

        return category;
    }

    // VALIDATE PRICING VALUES
    private void validateRequest(
            CategoryInspectionFeeConfigurationRequest request) {

        if (request == null
                || request.getBaseInspectionFee() == null
                || request.getTravelChargePerKm() == null
                || request.getMinimumInspectionFee() == null
                || request.getMaximumInspectionFee() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "All inspection fee values are required"
            );
        }

        BigDecimal base = request.getBaseInspectionFee();
        BigDecimal rate = request.getTravelChargePerKm();
        BigDecimal minimum = request.getMinimumInspectionFee();
        BigDecimal maximum = request.getMaximumInspectionFee();

        if (base.compareTo(BigDecimal.ZERO) < 0
                || rate.compareTo(BigDecimal.ZERO) < 0
                || minimum.compareTo(BigDecimal.ZERO) < 0
                || maximum.compareTo(minimum) < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Fee values must be non-negative and maximum fee must be greater than or equal to minimum fee"
            );
        }

        if (base.scale() > 2 || rate.scale() > 2
                || minimum.scale() > 2 || maximum.scale() > 2
                || base.precision() > 10 || rate.precision() > 10
                || minimum.precision() > 10 || maximum.precision() > 10) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Fee values must fit database precision of 10 digits and 2 decimal places"
            );
        }
    }

    // APPLY REQUEST VALUES TO ENTITY
    private void applyRequest(
            CategoryInspectionFeeConfiguration configuration,
            CategoryInspectionFeeConfigurationRequest request) {

        configuration.setBaseInspectionFee(
                request.getBaseInspectionFee()
        );

        configuration.setTravelChargePerKm(
                request.getTravelChargePerKm()
        );

        configuration.setMinimumInspectionFee(
                request.getMinimumInspectionFee()
        );

        configuration.setMaximumInspectionFee(
                request.getMaximumInspectionFee()
        );

        if (request.getActive() != null) {
            configuration.setActive(request.getActive());
        }
    }

    // CONVERT ENTITY TO RESPONSE DTO
    private CategoryInspectionFeeConfigurationResponse toResponse(
            CategoryInspectionFeeConfiguration configuration) {

        CategoryInspectionFeeConfigurationResponse response =
                new CategoryInspectionFeeConfigurationResponse();

        response.setCategoryConfigurationId(
                configuration.getCategoryConfigurationId()
        );

        response.setCategoryId(
                configuration.getCategory().getCategoryId()
        );

        response.setCategoryName(
                configuration.getCategory().getCategoryName()
        );

        response.setBaseInspectionFee(
                configuration.getBaseInspectionFee()
        );

        response.setTravelChargePerKm(
                configuration.getTravelChargePerKm()
        );

        response.setMinimumInspectionFee(
                configuration.getMinimumInspectionFee()
        );

        response.setMaximumInspectionFee(
                configuration.getMaximumInspectionFee()
        );

        response.setActive(configuration.getActive());

        response.setCreatedAt(configuration.getCreatedAt());

        response.setUpdatedAt(configuration.getUpdatedAt());

        return response;
    }
}
