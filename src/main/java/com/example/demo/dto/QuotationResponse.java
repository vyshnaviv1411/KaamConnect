package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.example.demo.entity.QuotationStatus;

public class QuotationResponse {

    private Long quotationId;
    private Long inspectionId;
    private Long bookingId;
    private String bookedServiceName;

    private Integer revisionNumber;

    private BigDecimal labourCharges;
    private BigDecimal materialCharges;
    private BigDecimal additionalCharges;
    private BigDecimal totalAmount;

    private String currencyCode;
    private String workDescription;
    private String termsAndConditions;

    private QuotationStatus quotationStatus;

    private LocalDateTime submittedAt;
    private LocalDateTime customerDecisionAt;
    private Long customerDecisionUserId;
    private String customerDecisionNote;

    private LocalDateTime revisionRequestedAt;
    private String revisionRequestReason;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private List<QuotationChargeItemResponse> chargeItems;
    private List<QuotationMaterialBillResponse> materialBills;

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

    public String getBookedServiceName() {
        return bookedServiceName;
    }

    public void setBookedServiceName(String bookedServiceName) {
        this.bookedServiceName = bookedServiceName;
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

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public Long getCustomerDecisionUserId() {
        return customerDecisionUserId;
    }

    public LocalDateTime getCustomerDecisionAt() {
        return customerDecisionAt;
    }

    public String getCustomerDecisionNote() {
        return customerDecisionNote;
    }

    public LocalDateTime getRevisionRequestedAt() {
        return revisionRequestedAt;
    }

    public String getRevisionRequestReason() {
        return revisionRequestReason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public List<QuotationChargeItemResponse> getChargeItems() {
        return chargeItems;
    }

    public List<QuotationMaterialBillResponse> getMaterialBills() {
        return materialBills;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public void setCustomerDecisionAt(LocalDateTime customerDecisionAt) {
        this.customerDecisionAt = customerDecisionAt;
    }

    public void setCustomerDecisionUserId(Long customerDecisionUserId) {
        this.customerDecisionUserId = customerDecisionUserId;
    }

    public void setCustomerDecisionNote(String customerDecisionNote) {
        this.customerDecisionNote = customerDecisionNote;
    }

    public void setRevisionRequestedAt(LocalDateTime revisionRequestedAt) {
        this.revisionRequestedAt = revisionRequestedAt;
    }

    public void setRevisionRequestReason(String revisionRequestReason) {
        this.revisionRequestReason = revisionRequestReason;
    }

    public void setChargeItems(List<QuotationChargeItemResponse> chargeItems) {
        this.chargeItems = chargeItems;
    }

    public void setMaterialBills(List<QuotationMaterialBillResponse> materialBills) {
        this.materialBills = materialBills;
    }
}