package com.example.demo.dto;

import jakarta.validation.constraints.Size;

public class QuotationDecisionRequest {

    @Size(max = 1000)
    private String reason;

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}