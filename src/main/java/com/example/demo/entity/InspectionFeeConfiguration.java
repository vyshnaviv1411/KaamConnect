
package com.example.demo.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(
    name = "inspection_fee_configurations",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_inspection_fee_config_key",
            columnNames = "configuration_key"
        )
    }
)
public class InspectionFeeConfiguration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long configurationId;

    @Column(
        name = "configuration_key",
        nullable = false,
        length = 30
    )
    private String configurationKey = "DEFAULT";

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal baseInspectionFee;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal travelChargePerKm;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal minimumInspectionFee;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal maximumInspectionFee;

    @Column(nullable = false, length = 3)
    private String currencyCode = "INR";

    @Column(nullable = false)
    private Boolean active = true;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public InspectionFeeConfiguration() {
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

    public Long getConfigurationId() {
        return configurationId;
    }

    public void setConfigurationId(Long configurationId) {
        this.configurationId = configurationId;
    }

    public String getConfigurationKey() {
        return configurationKey;
    }

    public void setConfigurationKey(String configurationKey) {
        this.configurationKey = configurationKey;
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

    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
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
