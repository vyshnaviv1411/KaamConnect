
package com.example.demo.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

public class CategoryInspectionFeeConfigurationRequest {

    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 8, fraction = 2)
    private BigDecimal baseInspectionFee;

    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 8, fraction = 2)
    private BigDecimal travelChargePerKm;

    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 8, fraction = 2)
    private BigDecimal minimumInspectionFee;

    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 8, fraction = 2)
    private BigDecimal maximumInspectionFee;
    private Boolean active;
    public BigDecimal getBaseInspectionFee() {
        return baseInspectionFee;
    }

    public void setBaseInspectionFee(BigDecimal baseInspectionFee) {
        this.baseInspectionFee = baseInspectionFee;
    }

    public BigDecimal getTravelChargePerKm() {
        return travelChargePerKm;
    }

    public void setTravelChargePerKm(BigDecimal travelChargePerKm) {
        this.travelChargePerKm = travelChargePerKm;
    }

    public BigDecimal getMinimumInspectionFee() {
        return minimumInspectionFee;
    }

    public void setMinimumInspectionFee(BigDecimal minimumInspectionFee) {
        this.minimumInspectionFee = minimumInspectionFee;
    }

    public BigDecimal getMaximumInspectionFee() {
        return maximumInspectionFee;
    }

    public void setMaximumInspectionFee(BigDecimal maximumInspectionFee) {
        this.maximumInspectionFee = maximumInspectionFee;
    }
    
    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
