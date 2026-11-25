
package com.example.demo.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.*;

@Entity
@Table(
    name = "inspection_fee_payments",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_inspection_fee_payment_booking",
            columnNames = "booking_id"
        )
    }
)
public class InspectionFeePayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long paymentId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private Booking booking;

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", length = 30)
    private OfflinePaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 30)
    private InspectionFeePaymentStatus paymentStatus =
            InspectionFeePaymentStatus.PENDING;

    @Column(name = "customer_confirmed", nullable = false)
    private Boolean customerConfirmed = false;

    @Column(name = "customer_confirmed_at")
    private LocalDateTime customerConfirmedAt;

    @Column(name = "worker_confirmed", nullable = false)
    private Boolean workerConfirmed = false;

    @Column(name = "worker_confirmed_at")
    private LocalDateTime workerConfirmedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public Long getPaymentId() {
        return paymentId;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public OfflinePaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(OfflinePaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public InspectionFeePaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(InspectionFeePaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public Boolean getCustomerConfirmed() {
        return customerConfirmed;
    }

    public void setCustomerConfirmed(Boolean customerConfirmed) {
        this.customerConfirmed = customerConfirmed;
    }

    public LocalDateTime getCustomerConfirmedAt() {
        return customerConfirmedAt;
    }

    public void setCustomerConfirmedAt(LocalDateTime customerConfirmedAt) {
        this.customerConfirmedAt = customerConfirmedAt;
    }

    public Boolean getWorkerConfirmed() {
        return workerConfirmed;
    }

    public void setWorkerConfirmed(Boolean workerConfirmed) {
        this.workerConfirmed = workerConfirmed;
    }

    public LocalDateTime getWorkerConfirmedAt() {
        return workerConfirmedAt;
    }

    public void setWorkerConfirmedAt(LocalDateTime workerConfirmedAt) {
        this.workerConfirmedAt = workerConfirmedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
