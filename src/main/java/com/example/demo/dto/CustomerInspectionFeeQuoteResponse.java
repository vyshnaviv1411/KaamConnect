
package com.example.demo.dto;

import java.math.BigDecimal;

public class CustomerInspectionFeeQuoteResponse {

    private Long workerProfileId;
    private Long specialisationId;
    private String specialisationName;
    private Long categoryId;
    private String categoryName;

    private BigDecimal roundTripDistanceKm;
    private BigDecimal baseInspectionFee;
    private BigDecimal travelChargePerKm;
    private BigDecimal travelCharge;
    private BigDecimal rawInspectionFee;
    private BigDecimal minimumInspectionFee;
    private BigDecimal maximumInspectionFee;
    private BigDecimal finalInspectionFee;

    private String currencyCode;

    public CustomerInspectionFeeQuoteResponse(
            Long workerProfileId,
            Long specialisationId,
            String specialisationName,
            Long categoryId,
            String categoryName,
            InspectionFeeCalculationResponse fee) {

        this.workerProfileId = workerProfileId;
        this.specialisationId = specialisationId;
        this.specialisationName = specialisationName;
        this.categoryId = categoryId;
        this.categoryName = categoryName;

        this.roundTripDistanceKm = fee.getRoundTripDistanceKm();
        this.baseInspectionFee = fee.getBaseInspectionFee();
        this.travelChargePerKm = fee.getTravelChargePerKm();
        this.travelCharge = fee.getTravelCharge();
        this.rawInspectionFee = fee.getRawInspectionFee();
        this.minimumInspectionFee = fee.getMinimumInspectionFee();
        this.maximumInspectionFee = fee.getMaximumInspectionFee();
        this.finalInspectionFee = fee.getFinalInspectionFee();
        this.currencyCode = fee.getCurrencyCode();
    }

    public Long getWorkerProfileId() {
        return workerProfileId;
    }

    public Long getSpecialisationId() {
        return specialisationId;
    }

    public String getSpecialisationName() {
        return specialisationName;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public BigDecimal getRoundTripDistanceKm() {
        return roundTripDistanceKm;
    }

    public BigDecimal getBaseInspectionFee() {
        return baseInspectionFee;
    }

    public BigDecimal getTravelChargePerKm() {
        return travelChargePerKm;
    }

    public BigDecimal getTravelCharge() {
        return travelCharge;
    }

    public BigDecimal getRawInspectionFee() {
        return rawInspectionFee;
    }

    public BigDecimal getMinimumInspectionFee() {
        return minimumInspectionFee;
    }

    public BigDecimal getMaximumInspectionFee() {
        return maximumInspectionFee;
    }

    public BigDecimal getFinalInspectionFee() {
        return finalInspectionFee;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }
}
