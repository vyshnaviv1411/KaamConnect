
package com.example.demo.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(
    name = "category_inspection_fee_configurations",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_category_inspection_fee",
            columnNames = "category_id"
        )
    }
)
public class CategoryInspectionFeeConfiguration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long categoryConfigurationId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "category_id",
        nullable = false,
        unique = true
    )
    private ServiceCategory category;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal baseInspectionFee;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal travelChargePerKm;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal minimumInspectionFee;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal maximumInspectionFee;

    @Column(nullable = false)
    private Boolean active = true;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public CategoryInspectionFeeConfiguration() {
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getCategoryConfigurationId() {
        return categoryConfigurationId;
    }

    public void setCategoryConfigurationId(Long categoryConfigurationId) {
        this.categoryConfigurationId = categoryConfigurationId;
    }

    public ServiceCategory getCategory() {
        return category;
    }

    public void setCategory(ServiceCategory category) {
        this.category = category;
    }

    public BigDecimal getBaseInspectionFee() {
        return baseInspectionFee;
    }

    public void setBaseInspectionFee(BigDecimal baseInspectionFee) {
        this.baseInspectionFee = baseInspectionFee;
    }

    public BigDecimal getTravelChargePerKm() {
        return travelChargePerKm;
    }

    public void setTravelChargePerKm(BigDecimal travelChargePerKm) {
        this.travelChargePerKm = travelChargePerKm;
    }

    public BigDecimal getMinimumInspectionFee() {
        return minimumInspectionFee;
    }

    public void setMinimumInspectionFee(BigDecimal minimumInspectionFee) {
        this.minimumInspectionFee = minimumInspectionFee;
    }

    public BigDecimal getMaximumInspectionFee() {
        return maximumInspectionFee;
    }

    public void setMaximumInspectionFee(BigDecimal maximumInspectionFee) {
        this.maximumInspectionFee = maximumInspectionFee;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
