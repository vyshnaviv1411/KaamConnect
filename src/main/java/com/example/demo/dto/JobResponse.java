
package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.demo.entity.JobStatus;
import com.example.demo.entity.OfflinePaymentMethod;

public class JobResponse {

    private Long jobId;
    private Long quotationId;
    private Long inspectionId;
    private Long bookingId;
    private String bookedServiceName;

    private Integer revisionNumber;

    private BigDecimal totalAmount;
    private BigDecimal inspectionFee;
    private BigDecimal totalPayableAmount;

    private String currencyCode;
    private String workDescription;

    private JobStatus jobStatus;

    private LocalDateTime startedAt;
    private LocalDateTime completionSubmittedAt;
    private LocalDateTime completedAt;

    private Boolean customerWorkAccepted;
    private String customerWorkIssue;
    private LocalDateTime customerWorkAcceptedAt;
    private LocalDateTime customerWorkIssueReportedAt;

    private OfflinePaymentMethod paymentMethod;
    private BigDecimal confirmedPaymentAmount;

    private Boolean customerPaymentConfirmed;
    private LocalDateTime customerPaymentConfirmedAt;

    private Boolean workerPaymentConfirmed;
    private LocalDateTime workerPaymentConfirmedAt;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public JobResponse(
            Long jobId,
            Long quotationId,
            Long inspectionId,
            Long bookingId,
            Integer revisionNumber,
            BigDecimal totalAmount,
            BigDecimal inspectionFee,
            BigDecimal totalPayableAmount,
            String currencyCode,
            String workDescription,
            JobStatus jobStatus,
            LocalDateTime startedAt,
            LocalDateTime completionSubmittedAt,
            LocalDateTime completedAt,
            Boolean customerWorkAccepted,
            String customerWorkIssue,
            LocalDateTime customerWorkAcceptedAt,
            LocalDateTime customerWorkIssueReportedAt,
            OfflinePaymentMethod paymentMethod,
            BigDecimal confirmedPaymentAmount,
            Boolean customerPaymentConfirmed,
            LocalDateTime customerPaymentConfirmedAt,
            Boolean workerPaymentConfirmed,
            LocalDateTime workerPaymentConfirmedAt,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {

        this.jobId = jobId;
        this.quotationId = quotationId;
        this.inspectionId = inspectionId;
        this.bookingId = bookingId;

        this.revisionNumber = revisionNumber;

        this.totalAmount = totalAmount;
        this.inspectionFee = inspectionFee;
        this.totalPayableAmount = totalPayableAmount;

        this.currencyCode = currencyCode;
        this.workDescription = workDescription;

        this.jobStatus = jobStatus;

        this.startedAt = startedAt;
        this.completionSubmittedAt = completionSubmittedAt;
        this.completedAt = completedAt;

        this.customerWorkAccepted = customerWorkAccepted;
        this.customerWorkIssue = customerWorkIssue;
        this.customerWorkAcceptedAt = customerWorkAcceptedAt;
        this.customerWorkIssueReportedAt = customerWorkIssueReportedAt;

        this.paymentMethod = paymentMethod;
        this.confirmedPaymentAmount = confirmedPaymentAmount;

        this.customerPaymentConfirmed = customerPaymentConfirmed;
        this.customerPaymentConfirmedAt = customerPaymentConfirmedAt;

        this.workerPaymentConfirmed = workerPaymentConfirmed;
        this.workerPaymentConfirmedAt = workerPaymentConfirmedAt;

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

    public String getBookedServiceName() {
        return bookedServiceName;
    }

    public void setBookedServiceName(String bookedServiceName) {
        this.bookedServiceName = bookedServiceName;
    }

    public Integer getRevisionNumber() {
        return revisionNumber;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public BigDecimal getInspectionFee() {
        return inspectionFee;
    }

    public BigDecimal getTotalPayableAmount() {
        return totalPayableAmount;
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

    public Boolean getCustomerWorkAccepted() {
        return customerWorkAccepted;
    }

    public String getCustomerWorkIssue() {
        return customerWorkIssue;
    }

    public LocalDateTime getCustomerWorkAcceptedAt() {
        return customerWorkAcceptedAt;
    }

    public LocalDateTime getCustomerWorkIssueReportedAt() {
        return customerWorkIssueReportedAt;
    }

    public OfflinePaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public BigDecimal getConfirmedPaymentAmount() {
        return confirmedPaymentAmount;
    }

    public Boolean getCustomerPaymentConfirmed() {
        return customerPaymentConfirmed;
    }

    public LocalDateTime getCustomerPaymentConfirmedAt() {
        return customerPaymentConfirmedAt;
    }

    public Boolean getWorkerPaymentConfirmed() {
        return workerPaymentConfirmed;
    }

    public LocalDateTime getWorkerPaymentConfirmedAt() {
        return workerPaymentConfirmedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
