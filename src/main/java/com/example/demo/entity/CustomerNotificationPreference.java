package com.example.demo.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "customer_notification_preferences")
public class CustomerNotificationPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long preferenceId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profile_id", nullable = false, unique = true)
    private CustomerProfile customerProfile;

    @Column(nullable = false)
    private boolean bookingUpdates = true;

    @Column(nullable = false)
    private boolean quotationUpdates = true;

    @Column(nullable = false)
    private boolean promotionalUpdates = false;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getPreferenceId() {
        return preferenceId;
    }

    public void setPreferenceId(Long preferenceId) {
        this.preferenceId = preferenceId;
    }

    public CustomerProfile getCustomerProfile() {
        return customerProfile;
    }

    public void setCustomerProfile(CustomerProfile customerProfile) {
        this.customerProfile = customerProfile;
    }

    public boolean isBookingUpdates() {
        return bookingUpdates;
    }

    public void setBookingUpdates(boolean bookingUpdates) {
        this.bookingUpdates = bookingUpdates;
    }

    public boolean isQuotationUpdates() {
        return quotationUpdates;
    }

    public void setQuotationUpdates(boolean quotationUpdates) {
        this.quotationUpdates = quotationUpdates;
    }

    public boolean isPromotionalUpdates() {
        return promotionalUpdates;
    }

    public void setPromotionalUpdates(boolean promotionalUpdates) {
        this.promotionalUpdates = promotionalUpdates;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}