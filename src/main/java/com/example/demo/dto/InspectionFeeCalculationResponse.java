
package com.example.demo.dto;

import java.math.BigDecimal;

public class InspectionFeeCalculationResponse {

    private BigDecimal roundTripDistanceKm;
    private BigDecimal baseInspectionFee;
    private BigDecimal travelChargePerKm;
    private BigDecimal travelCharge;
    private BigDecimal rawInspectionFee;
    private BigDecimal minimumInspectionFee;
    private BigDecimal maximumInspectionFee;
    private BigDecimal finalInspectionFee;
    private String currencyCode;

    public InspectionFeeCalculationResponse(
            BigDecimal roundTripDistanceKm,
            BigDecimal baseInspectionFee,
            BigDecimal travelChargePerKm,
            BigDecimal travelCharge,
            BigDecimal rawInspectionFee,
            BigDecimal minimumInspectionFee,
            BigDecimal maximumInspectionFee,
            BigDecimal finalInspectionFee,
            String currencyCode) {

        this.roundTripDistanceKm = roundTripDistanceKm;
        this.baseInspectionFee = baseInspectionFee;
        this.travelChargePerKm = travelChargePerKm;
        this.travelCharge = travelCharge;
        this.rawInspectionFee = rawInspectionFee;
        this.minimumInspectionFee = minimumInspectionFee;
        this.maximumInspectionFee = maximumInspectionFee;
        this.finalInspectionFee = finalInspectionFee;
        this.currencyCode = currencyCode;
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
