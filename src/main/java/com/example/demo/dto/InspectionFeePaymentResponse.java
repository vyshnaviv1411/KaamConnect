
package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.demo.entity.InspectionFeePaymentStatus;
import com.example.demo.entity.OfflinePaymentMethod;

public class InspectionFeePaymentResponse {

    private Long paymentId;
    private Long bookingId;
    private BigDecimal amount;
    private String currencyCode;
    private OfflinePaymentMethod paymentMethod;
    private InspectionFeePaymentStatus paymentStatus;
    private Boolean customerConfirmed;
    private Boolean workerConfirmed;
    private LocalDateTime customerConfirmedAt;
    private LocalDateTime workerConfirmedAt;

    public InspectionFeePaymentResponse(
            Long paymentId,
            Long bookingId,
            BigDecimal amount,
            String currencyCode,
            OfflinePaymentMethod paymentMethod,
            InspectionFeePaymentStatus paymentStatus,
            Boolean customerConfirmed,
            Boolean workerConfirmed,
            LocalDateTime customerConfirmedAt,
            LocalDateTime workerConfirmedAt) {

        this.paymentId = paymentId;
        this.bookingId = bookingId;
        this.amount = amount;
        this.currencyCode = currencyCode;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.customerConfirmed = customerConfirmed;
        this.workerConfirmed = workerConfirmed;
        this.customerConfirmedAt = customerConfirmedAt;
        this.workerConfirmedAt = workerConfirmedAt;
    }

    public Long getPaymentId() { return paymentId; }
    public Long getBookingId() { return bookingId; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrencyCode() { return currencyCode; }
    public OfflinePaymentMethod getPaymentMethod() { return paymentMethod; }
    public InspectionFeePaymentStatus getPaymentStatus() { return paymentStatus; }
    public Boolean getCustomerConfirmed() { return customerConfirmed; }
    public Boolean getWorkerConfirmed() { return workerConfirmed; }
    public LocalDateTime getCustomerConfirmedAt() { return customerConfirmedAt; }
    public LocalDateTime getWorkerConfirmedAt() { return workerConfirmedAt; }
}
