package com.example.demo.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class QuotationRequest {

    @NotNull(message = "Labour charges are required")
    @DecimalMin(value = "0.00", message = "Labour charges cannot be negative")
    @Digits(integer = 10, fraction = 2,
            message = "Labour charges must have at most 2 decimal places")
    private BigDecimal labourCharges;

    @NotNull(message = "Material charges are required")
    @DecimalMin(value = "0.00", message = "Material charges cannot be negative")
    @Digits(integer = 10, fraction = 2,
            message = "Material charges must have at most 2 decimal places")
    private BigDecimal materialCharges;

    @NotNull(message = "Additional charges are required")
    @DecimalMin(value = "0.00", message = "Additional charges cannot be negative")
    @Digits(integer = 10, fraction = 2,
            message = "Additional charges must have at most 2 decimal places")
    private BigDecimal additionalCharges;

    @NotBlank(message = "Work description is required")
    @Size(max = 3000, message = "Work description cannot exceed 3000 characters")
    private String workDescription;

    @Size(max = 2000, message = "Terms cannot exceed 2000 characters")
    private String termsAndConditions;

    public BigDecimal getLabourCharges() {
        return labourCharges;
    }

    public void setLabourCharges(BigDecimal labourCharges) {
        this.labourCharges = labourCharges;
    }

    public BigDecimal getMaterialCharges() {
        return materialCharges;
    }

    public void setMaterialCharges(BigDecimal materialCharges) {
        this.materialCharges = materialCharges;
    }

    public BigDecimal getAdditionalCharges() {
        return additionalCharges;
    }

    public void setAdditionalCharges(BigDecimal additionalCharges) {
        this.additionalCharges = additionalCharges;
    }

    public String getWorkDescription() {
        return workDescription;
    }

    public void setWorkDescription(String workDescription) {
        this.workDescription = workDescription;
    }

    public String getTermsAndConditions() {
        return termsAndConditions;
    }

    public void setTermsAndConditions(String termsAndConditions) {
        this.termsAndConditions = termsAndConditions;
    }
}