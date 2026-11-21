
package com.example.demo.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.InspectionFeeCalculationResponse;
import com.example.demo.entity.CategoryInspectionFeeConfiguration;
import com.example.demo.entity.InspectionFeeConfiguration;
import com.example.demo.entity.ServiceCategory;
import com.example.demo.repository.CategoryInspectionFeeConfigurationRepository;
import com.example.demo.repository.InspectionFeeConfigurationRepository;

import jakarta.persistence.EntityManager;

@Service
public class InspectionFeeCalculationService {

    private static final String DEFAULT_CONFIGURATION = "DEFAULT";

    private final InspectionFeeConfigurationRepository defaultRepository;
    private final CategoryInspectionFeeConfigurationRepository categoryRepository;
    private final EntityManager entityManager;

    public InspectionFeeCalculationService(
            InspectionFeeConfigurationRepository defaultRepository,
            CategoryInspectionFeeConfigurationRepository categoryRepository,
            EntityManager entityManager) {

        this.defaultRepository = defaultRepository;
        this.categoryRepository = categoryRepository;
        this.entityManager = entityManager;
    }

    // DEFAULT INSPECTION FEE BREAKDOWN
    @Transactional(readOnly = true)
    public InspectionFeeCalculationResponse calculateInspectionFeeBreakdown(
            BigDecimal roundTripDistanceKm) {

        InspectionFeeConfiguration config = getDefaultConfiguration();

        return calculate(
                roundTripDistanceKm,
                config.getBaseInspectionFee(),
                config.getTravelChargePerKm(),
                config.getMinimumInspectionFee(),
                config.getMaximumInspectionFee(),
                config.getCurrencyCode()
        );
    }

    // CATEGORY-SPECIFIC INSPECTION FEE BREAKDOWN
    @Transactional(readOnly = true)
    public InspectionFeeCalculationResponse calculateInspectionFeeBreakdown(
            BigDecimal roundTripDistanceKm,
            Long categoryId) {

        if (categoryId == null || categoryId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Valid service category ID is required"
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
                    "Cannot calculate inspection fee for an inactive category"
            );
        }

        CategoryInspectionFeeConfiguration categoryConfig =
                categoryRepository
                        .findByCategory_CategoryId(categoryId)
                        .orElse(null);

        // Use category-specific pricing when active
        if (categoryConfig != null
                && Boolean.TRUE.equals(categoryConfig.getActive())) {

            InspectionFeeConfiguration defaultConfig =
                    getDefaultConfiguration();

            return calculate(
                    roundTripDistanceKm,
                    categoryConfig.getBaseInspectionFee(),
                    categoryConfig.getTravelChargePerKm(),
                    categoryConfig.getMinimumInspectionFee(),
                    categoryConfig.getMaximumInspectionFee(),
                    defaultConfig.getCurrencyCode()
            );
        }

        // Otherwise, use default pricing
        InspectionFeeConfiguration defaultConfig =
                getDefaultConfiguration();

        return calculate(
                roundTripDistanceKm,
                defaultConfig.getBaseInspectionFee(),
                defaultConfig.getTravelChargePerKm(),
                defaultConfig.getMinimumInspectionFee(),
                defaultConfig.getMaximumInspectionFee(),
                defaultConfig.getCurrencyCode()
        );
    }

    // DEFAULT FEE ONLY
    public BigDecimal calculateInspectionFee(
            BigDecimal roundTripDistanceKm) {

        return calculateInspectionFeeBreakdown(roundTripDistanceKm)
                .getFinalInspectionFee();
    }

    // CATEGORY-AWARE FEE ONLY
    public BigDecimal calculateInspectionFee(
            BigDecimal roundTripDistanceKm,
            Long categoryId) {

        return calculateInspectionFeeBreakdown(
                roundTripDistanceKm,
                categoryId
        ).getFinalInspectionFee();
    }

    // GET DEFAULT CONFIGURATION
    private InspectionFeeConfiguration getDefaultConfiguration() {

        InspectionFeeConfiguration config =
                defaultRepository
                        .findByConfigurationKey(DEFAULT_CONFIGURATION)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.SERVICE_UNAVAILABLE,
                                "Default inspection fee configuration not found"
                        ));

        if (!Boolean.TRUE.equals(config.getActive())) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Default inspection fee configuration is inactive"
            );
        }

        return config;
    }

    // COMMON FEE CALCULATION
    private InspectionFeeCalculationResponse calculate(
            BigDecimal distance,
            BigDecimal baseFee,
            BigDecimal travelRate,
            BigDecimal minimumFee,
            BigDecimal maximumFee,
            String currencyCode) {

        // Validate distance
        if (distance == null
                || distance.compareTo(BigDecimal.ZERO) < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Valid non-negative round-trip distance is required"
            );
        }

        // Validate pricing configuration
        if (baseFee == null
                || travelRate == null
                || minimumFee == null
                || maximumFee == null
                || baseFee.compareTo(BigDecimal.ZERO) < 0
                || travelRate.compareTo(BigDecimal.ZERO) < 0
                || minimumFee.compareTo(BigDecimal.ZERO) < 0
                || maximumFee.compareTo(minimumFee) < 0
                || currencyCode == null
                || currencyCode.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Invalid inspection fee configuration"
            );
        }

        // Round distance to 3 decimal places
        BigDecimal roundedDistance =
                distance.setScale(3, RoundingMode.HALF_UP);

        // Calculate travel charge
        BigDecimal travelCharge = roundedDistance
                .multiply(travelRate)
                .setScale(2, RoundingMode.HALF_UP);

        // Calculate raw inspection fee
        BigDecimal rawFee = baseFee
                .add(travelCharge)
                .setScale(2, RoundingMode.HALF_UP);

        // Enforce minimum and maximum fee
        BigDecimal finalFee = rawFee
                .max(minimumFee)
                .min(maximumFee)
                .setScale(0, RoundingMode.HALF_UP);
        
        // Return complete fee breakdown
        return new InspectionFeeCalculationResponse(
                roundedDistance,
                baseFee,
                travelRate,
                travelCharge,
                rawFee,
                minimumFee,
                maximumFee,
                finalFee,
                currencyCode
        );
    }
}
