
package com.example.demo.service;

import java.util.List;

import com.example.demo.dto.AdminSkillDocumentResponse;
import com.example.demo.dto.AdminSkillVerificationHistoryResponse;
import com.example.demo.dto.AdminSkillVerificationRequest;

public interface AdminSkillVerificationService {

    List<AdminSkillDocumentResponse> getPendingSkillDocuments();

    AdminSkillVerificationHistoryResponse approveSkillDocument(
            Long documentId,
            String adminEmail,
            AdminSkillVerificationRequest request);

    AdminSkillVerificationHistoryResponse rejectSkillDocument(
            Long documentId,
            String adminEmail,
            AdminSkillVerificationRequest request);

    List<AdminSkillVerificationHistoryResponse> getVerificationHistory(
            Long workerId);

    AdminSkillVerificationHistoryResponse requestReverification(
            Long workerId,
            String adminEmail,
            AdminSkillVerificationRequest request);
}
