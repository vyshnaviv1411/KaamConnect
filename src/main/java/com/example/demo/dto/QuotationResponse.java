package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.demo.entity.QuotationStatus;

public class QuotationResponse {

    private Long quotationId;
    private Long inspectionId;
    private Long bookingId;

    private Integer revisionNumber;

    private BigDecimal labourCharges;
    private BigDecimal materialCharges;
    private BigDecimal additionalCharges;
    private BigDecimal totalAmount;

    private String currencyCode;
    private String workDescription;
    private String termsAndConditions;

    private QuotationStatus quotationStatus;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public QuotationResponse(
            Long quotationId,
            Long inspectionId,
            Long bookingId,
            Integer revisionNumber,
            BigDecimal labourCharges,
            BigDecimal materialCharges,
            BigDecimal additionalCharges,
            BigDecimal totalAmount,
            String currencyCode,
            String workDescription,
            String termsAndConditions,
            QuotationStatus quotationStatus,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {

        this.quotationId = quotationId;
        this.inspectionId = inspectionId;
        this.bookingId = bookingId;
        this.revisionNumber = revisionNumber;
        this.labourCharges = labourCharges;
        this.materialCharges = materialCharges;
        this.additionalCharges = additionalCharges;
        this.totalAmount = totalAmount;
        this.currencyCode = currencyCode;
        this.workDescription = workDescription;
        this.termsAndConditions = termsAndConditions;
        this.quotationStatus = quotationStatus;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getQuotationId() {
        return quotationId;
    }

    public Long getInspectionId() {
        return inspectionId;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public Integer getRevisionNumber() {
        return revisionNumber;
    }

    public BigDecimal getLabourCharges() {
        return labourCharges;
    }

    public BigDecimal getMaterialCharges() {
        return materialCharges;
    }

    public BigDecimal getAdditionalCharges() {
        return additionalCharges;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public String getWorkDescription() {
        return workDescription;
    }

    public String getTermsAndConditions() {
        return termsAndConditions;
    }

    public QuotationStatus getQuotationStatus() {
        return quotationStatus;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}