package com.example.demo.service;

import com.example.demo.dto.QuotationRequest;
import com.example.demo.dto.QuotationResponse;

public interface QuotationService {

    QuotationResponse createDraftQuotation(
            Long userId,
            Long inspectionId,
            QuotationRequest request
    );

    QuotationResponse getWorkerQuotation(
            Long userId,
            Long quotationId
    );
}