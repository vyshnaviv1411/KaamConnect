package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.demo.entity.JobStatus;

public class JobResponse {

    private Long jobId;
    private Long quotationId;
    private Long inspectionId;
    private Long bookingId;

    private Integer revisionNumber;

    private BigDecimal totalAmount;
    private String currencyCode;

    private String workDescription;

    private JobStatus jobStatus;

    private LocalDateTime startedAt;
    private LocalDateTime completionSubmittedAt;
    private LocalDateTime completedAt;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public JobResponse(
            Long jobId,
            Long quotationId,
            Long inspectionId,
            Long bookingId,
            Integer revisionNumber,
            BigDecimal totalAmount,
            String currencyCode,
            String workDescription,
            JobStatus jobStatus,
            LocalDateTime startedAt,
            LocalDateTime completionSubmittedAt,
            LocalDateTime completedAt,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {

        this.jobId = jobId;
        this.quotationId = quotationId;
        this.inspectionId = inspectionId;
        this.bookingId = bookingId;
        this.revisionNumber = revisionNumber;
        this.totalAmount = totalAmount;
        this.currencyCode = currencyCode;
        this.workDescription = workDescription;
        this.jobStatus = jobStatus;
        this.startedAt = startedAt;
        this.completionSubmittedAt = completionSubmittedAt;
        this.completedAt = completedAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getJobId() {
        return jobId;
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

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public String getWorkDescription() {
        return workDescription;
    }

    public JobStatus getJobStatus() {
        return jobStatus;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public LocalDateTime getCompletionSubmittedAt() {
        return completionSubmittedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}