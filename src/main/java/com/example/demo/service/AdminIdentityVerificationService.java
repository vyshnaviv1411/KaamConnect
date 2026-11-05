package com.example.demo.service;

import java.util.List;

import com.example.demo.dto.AdminIdentityDocumentResponse;
import com.example.demo.dto.AdminIdentityVerificationHistoryResponse;
import com.example.demo.dto.AdminIdentityVerificationRequest;

public interface AdminIdentityVerificationService {

    List<AdminIdentityDocumentResponse> getPendingIdentityDocuments();

    AdminIdentityVerificationHistoryResponse approveIdentityDocument(
            Long documentId,
            String adminEmail,
            AdminIdentityVerificationRequest request
    );

    AdminIdentityVerificationHistoryResponse rejectIdentityDocument(
            Long documentId,
            String adminEmail,
            AdminIdentityVerificationRequest request
    );

    List<AdminIdentityVerificationHistoryResponse> getVerificationHistory(
            Long workerId
    );
    AdminIdentityVerificationHistoryResponse requestReverification(
            Long workerId,
            String adminEmail,
            AdminIdentityVerificationRequest request); 
    
}