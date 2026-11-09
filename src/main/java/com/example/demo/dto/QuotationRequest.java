package com.example.demo.dto;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class QuotationRequest {

    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 10, fraction = 2)
    private BigDecimal labourCharges;

    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 10, fraction = 2)
    private BigDecimal materialCharges;

    // Retained for compatibility with the previous API.
    // If chargeItems are supplied, their sum becomes authoritative.
    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 10, fraction = 2)
    private BigDecimal additionalCharges = BigDecimal.ZERO;

    @NotBlank
    @Size(max = 3000)
    private String workDescription;

    @Size(max = 2000)
    private String termsAndConditions;

    @Valid
    private List<QuotationChargeItemRequest> chargeItems;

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

    public List<QuotationChargeItemRequest> getChargeItems() {
        return chargeItems;
    }

    public void setChargeItems(List<QuotationChargeItemRequest> chargeItems) {
        this.chargeItems = chargeItems;
    }
}