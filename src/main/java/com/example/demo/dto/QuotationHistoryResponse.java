package com.example.demo.dto;

import java.util.List;

public class QuotationHistoryResponse {

    private Long inspectionId;
    private List<QuotationResponse> quotations;

    public QuotationHistoryResponse(
            Long inspectionId,
            List<QuotationResponse> quotations) {
        this.inspectionId = inspectionId;
        this.quotations = quotations;
    }

    public Long getInspectionId() {
        return inspectionId;
    }

    public List<QuotationResponse> getQuotations() {
        return quotations;
    }
}