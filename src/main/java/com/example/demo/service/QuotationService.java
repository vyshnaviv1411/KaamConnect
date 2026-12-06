package com.example.demo.service;

import java.util.List;

import com.example.demo.dto.QuotationRequest;
import com.example.demo.dto.QuotationResponse;

public interface QuotationService {

    QuotationResponse createDraftQuotation(
            Long userId, Long inspectionId, QuotationRequest request);

    QuotationResponse getWorkerQuotation(
            Long userId, Long quotationId);

    List<QuotationResponse> getWorkerQuotations(Long userId);

    QuotationResponse updateDraftQuotation(
            Long userId, Long quotationId, QuotationRequest request);

    QuotationResponse submitQuotation(
            Long userId, Long quotationId);

    QuotationResponse getCustomerQuotation(
            Long userId, Long quotationId);

    List<QuotationResponse> getCustomerQuotationHistory(
            Long userId, Long inspectionId);

    QuotationResponse approveQuotation(
            Long userId, Long quotationId);

    QuotationResponse rejectQuotation(
            Long userId, Long quotationId, String reason);

    QuotationResponse requestQuotationRevision(
            Long userId, Long quotationId, String reason);

    QuotationResponse createNextRevision(
            Long userId, Long quotationId, QuotationRequest request);
    
    List<QuotationResponse> getCustomerQuotations(Long userId);
}