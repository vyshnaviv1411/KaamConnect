package com.example.demo.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.*;

@Entity
@Table(
    name = "quotations",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_quotation_inspection_revision",
            columnNames = {"inspection_id", "revision_number"}
        )
    },
    indexes = {
        @Index(name = "idx_quotation_status", columnList = "quotation_status"),
        @Index(name = "idx_quotation_revision", columnList = "inspection_id, revision_number")
    }
)
public class Quotation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long quotationId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inspection_id", nullable = false)
    private Inspection inspection;

    @Column(name = "revision_number", nullable = false)
    private Integer revisionNumber;

    @Column(name = "labour_charges", nullable = false, precision = 12, scale = 2)
    private BigDecimal labourCharges;

    @Column(name = "material_charges", nullable = false, precision = 12, scale = 2)
    private BigDecimal materialCharges;

    @Column(name = "additional_charges", nullable = false, precision = 12, scale = 2)
    private BigDecimal additionalCharges;

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "currency_code", nullable = false, length = 3)
    private String currencyCode = "INR";

    @Column(name = "work_description", nullable = false, length = 3000)
    private String workDescription;

    @Column(name = "terms_and_conditions", length = 2000)
    private String termsAndConditions;

    @Enumerated(EnumType.STRING)
    @Column(name = "quotation_status", nullable = false, length = 30)
    private QuotationStatus quotationStatus = QuotationStatus.DRAFT;

    // Submission and customer decision tracking

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "customer_decision_at")
    private LocalDateTime customerDecisionAt;

    @Column(name = "customer_decision_user_id")
    private Long customerDecisionUserId;

    @Column(name = "customer_decision_note", length = 1000)
    private String customerDecisionNote;

    // Revision request tracking

    @Column(name = "revision_requested_at")
    private LocalDateTime revisionRequestedAt;

    @Column(name = "revision_request_reason", length = 1000)
    private String revisionRequestReason;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public Quotation() {
    }

    public Long getQuotationId() {
        return quotationId;
    }

    public Inspection getInspection() {
        return inspection;
    }

    public void setInspection(Inspection inspection) {
        this.inspection = inspection;
    }

    public Integer getRevisionNumber() {
        return revisionNumber;
    }

    public void setRevisionNumber(Integer revisionNumber) {
        this.revisionNumber = revisionNumber;
    }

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

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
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

    public QuotationStatus getQuotationStatus() {
        return quotationStatus;
    }

    public void setQuotationStatus(QuotationStatus quotationStatus) {
        this.quotationStatus = quotationStatus;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public LocalDateTime getCustomerDecisionAt() {
        return customerDecisionAt;
    }

    public void setCustomerDecisionAt(LocalDateTime customerDecisionAt) {
        this.customerDecisionAt = customerDecisionAt;
    }

    public Long getCustomerDecisionUserId() {
        return customerDecisionUserId;
    }

    public void setCustomerDecisionUserId(Long customerDecisionUserId) {
        this.customerDecisionUserId = customerDecisionUserId;
    }

    public String getCustomerDecisionNote() {
        return customerDecisionNote;
    }

    public void setCustomerDecisionNote(String customerDecisionNote) {
        this.customerDecisionNote = customerDecisionNote;
    }

    public LocalDateTime getRevisionRequestedAt() {
        return revisionRequestedAt;
    }

    public void setRevisionRequestedAt(LocalDateTime revisionRequestedAt) {
        this.revisionRequestedAt = revisionRequestedAt;
    }

    public String getRevisionRequestReason() {
        return revisionRequestReason;
    }

    public void setRevisionRequestReason(String revisionRequestReason) {
        this.revisionRequestReason = revisionRequestReason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}