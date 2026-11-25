package com.example.demo.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.*;

@Entity
@Table(
    name = "jobs",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_job_quotation",
            columnNames = "quotation_id"
        )
    },
    indexes = {
        @Index(name = "idx_job_status", columnList = "job_status")
    }
)
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long jobId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "quotation_id",
        nullable = false,
        unique = true
    )
    private Quotation quotation;

    @Enumerated(EnumType.STRING)
    @Column(name = "job_status", nullable = false, length = 30)
    private JobStatus jobStatus = JobStatus.NOT_STARTED;

    private LocalDateTime startedAt;

    private LocalDateTime completionSubmittedAt;

    private LocalDateTime completedAt;

    // Customer work decision
    @Column(nullable = false)
    private Boolean customerWorkAccepted = false;

    @Column(length = 500)
    private String customerWorkIssue;

    private LocalDateTime customerWorkAcceptedAt;

    private LocalDateTime customerWorkIssueReportedAt;

    // Shared payment details
    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private OfflinePaymentMethod paymentMethod;

    @Column(precision = 12, scale = 2)
    private BigDecimal confirmedPaymentAmount;

    // Customer payment confirmation
    @Column(nullable = false)
    private Boolean customerPaymentConfirmed = false;

    private LocalDateTime customerPaymentConfirmedAt;

    // Worker payment confirmation
    @Column(nullable = false)
    private Boolean workerPaymentConfirmed = false;

    private LocalDateTime workerPaymentConfirmedAt;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public Long getJobId() {
        return jobId;
    }

    public Quotation getQuotation() {
        return quotation;
    }

    public void setQuotation(Quotation quotation) {
        this.quotation = quotation;
    }

    public JobStatus getJobStatus() {
        return jobStatus;
    }

    public void setJobStatus(JobStatus jobStatus) {
        this.jobStatus = jobStatus;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getCompletionSubmittedAt() {
        return completionSubmittedAt;
    }

    public void setCompletionSubmittedAt(LocalDateTime completionSubmittedAt) {
        this.completionSubmittedAt = completionSubmittedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public Boolean getCustomerWorkAccepted() {
        return customerWorkAccepted;
    }

    public void setCustomerWorkAccepted(Boolean customerWorkAccepted) {
        this.customerWorkAccepted = customerWorkAccepted;
    }

    public String getCustomerWorkIssue() {
        return customerWorkIssue;
    }

    public void setCustomerWorkIssue(String customerWorkIssue) {
        this.customerWorkIssue = customerWorkIssue;
    }

    public LocalDateTime getCustomerWorkAcceptedAt() {
        return customerWorkAcceptedAt;
    }

    public void setCustomerWorkAcceptedAt(LocalDateTime customerWorkAcceptedAt) {
        this.customerWorkAcceptedAt = customerWorkAcceptedAt;
    }

    public LocalDateTime getCustomerWorkIssueReportedAt() {
        return customerWorkIssueReportedAt;
    }

    public void setCustomerWorkIssueReportedAt(LocalDateTime customerWorkIssueReportedAt) {
        this.customerWorkIssueReportedAt = customerWorkIssueReportedAt;
    }

    public OfflinePaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(OfflinePaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public BigDecimal getConfirmedPaymentAmount() {
        return confirmedPaymentAmount;
    }

    public void setConfirmedPaymentAmount(BigDecimal confirmedPaymentAmount) {
        this.confirmedPaymentAmount = confirmedPaymentAmount;
    }

    public Boolean getCustomerPaymentConfirmed() {
        return customerPaymentConfirmed;
    }

    public void setCustomerPaymentConfirmed(Boolean customerPaymentConfirmed) {
        this.customerPaymentConfirmed = customerPaymentConfirmed;
    }

    public LocalDateTime getCustomerPaymentConfirmedAt() {
        return customerPaymentConfirmedAt;
    }

    public void setCustomerPaymentConfirmedAt(LocalDateTime customerPaymentConfirmedAt) {
        this.customerPaymentConfirmedAt = customerPaymentConfirmedAt;
    }

    public Boolean getWorkerPaymentConfirmed() {
        return workerPaymentConfirmed;
    }

    public void setWorkerPaymentConfirmed(Boolean workerPaymentConfirmed) {
        this.workerPaymentConfirmed = workerPaymentConfirmed;
    }

    public LocalDateTime getWorkerPaymentConfirmedAt() {
        return workerPaymentConfirmedAt;
    }

    public void setWorkerPaymentConfirmedAt(LocalDateTime workerPaymentConfirmedAt) {
        this.workerPaymentConfirmedAt = workerPaymentConfirmedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}