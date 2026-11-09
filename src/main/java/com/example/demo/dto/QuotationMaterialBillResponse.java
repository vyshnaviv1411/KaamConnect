package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class QuotationMaterialBillResponse {

    private Long billId;
    private String description;
    private BigDecimal amount;
    private String originalFileName;
    private String contentType;
    private LocalDateTime uploadedAt;

    public QuotationMaterialBillResponse(
            Long billId,
            String description,
            BigDecimal amount,
            String originalFileName,
            String contentType,
            LocalDateTime uploadedAt) {

        this.billId = billId;
        this.description = description;
        this.amount = amount;
        this.originalFileName = originalFileName;
        this.contentType = contentType;
        this.uploadedAt = uploadedAt;
    }

    public Long getBillId() {
        return billId;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public String getContentType() {
        return contentType;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }
}