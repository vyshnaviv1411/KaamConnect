package com.example.demo.dto;

import java.math.BigDecimal;

public class QuotationChargeItemResponse {

    private Long chargeItemId;
    private String description;
    private BigDecimal amount;

    public QuotationChargeItemResponse(
            Long chargeItemId,
            String description,
            BigDecimal amount) {

        this.chargeItemId = chargeItemId;
        this.description = description;
        this.amount = amount;
    }

    public Long getChargeItemId() {
        return chargeItemId;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}