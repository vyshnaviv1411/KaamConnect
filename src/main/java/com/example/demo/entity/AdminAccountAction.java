
package com.example.demo.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "admin_account_actions")
public class AdminAccountAction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long actionId;

    // Exactly one of customer or worker must be populated.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private User customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "worker_id")
    private User worker;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "admin_id", nullable = false)
    private User admin;

    @Column(nullable = false, length = 30)
    private String previousStatus;

    @Column(nullable = false, length = 30)
    private String newStatus;

    @Column(nullable = false, length = 500)
    private String reason;

    @Column(nullable = false, updatable = false)
    private LocalDateTime actionAt;

    @PrePersist
    protected void onCreate() {
        validateAction();
        if (actionAt == null) {
            actionAt = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        validateAction();
    }

    private void validateAction() {

        boolean hasCustomer = customer != null;
        boolean hasWorker = worker != null;

        if (hasCustomer == hasWorker) {
            throw new IllegalStateException(
                    "An account action must reference exactly one customer or worker."
            );
        }

        if (admin == null || admin.getRole() != Role.ADMIN) {
            throw new IllegalStateException(
                    "A valid administrator must be associated with the action."
            );
        }

        if (hasCustomer && customer.getRole() != Role.CUSTOMER) {
            throw new IllegalStateException(
                    "The customer reference must belong to a CUSTOMER account."
            );
        }

        if (hasWorker && worker.getRole() != Role.WORKER) {
            throw new IllegalStateException(
                    "The worker reference must belong to a WORKER account."
            );
        }

        if (previousStatus == null || previousStatus.isBlank()
                || newStatus == null || newStatus.isBlank()) {
            throw new IllegalStateException(
                    "Previous and new account statuses are required."
            );
        }

        if (reason == null || reason.trim().length() < 5
                || reason.trim().length() > 500) {
            throw new IllegalStateException(
                    "The audit reason must contain between 5 and 500 characters."
            );
        }

        reason = reason.trim();
    }

    public Long getActionId() {
        return actionId;
    }

    public User getCustomer() {
        return customer;
    }

    public void setCustomer(User customer) {
        this.customer = customer;
    }

    public User getWorker() {
        return worker;
    }

    public void setWorker(User worker) {
        this.worker = worker;
    }

    public User getAdmin() {
        return admin;
    }

    public void setAdmin(User admin) {
        this.admin = admin;
    }

    public String getPreviousStatus() {
        return previousStatus;
    }

    public void setPreviousStatus(String previousStatus) {
        this.previousStatus = previousStatus;
    }

    public String getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(String newStatus) {
        this.newStatus = newStatus;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getActionAt() {
        return actionAt;
    }
}
