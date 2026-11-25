package com.example.demo.dto;

import java.math.BigDecimal;

import com.example.demo.entity.OfflinePaymentMethod;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public class OfflinePaymentConfirmationRequest {

    @NotNull(message = "Payment method is required")
    private OfflinePaymentMethod paymentMethod;

    @NotNull(message = "Payment amount is required")
    @DecimalMin(
        value = "0.01",
        message = "Payment amount must be greater than zero"
    )
    private BigDecimal amount;

    public OfflinePaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(OfflinePaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
