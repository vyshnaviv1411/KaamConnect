
package com.example.demo.controller;

import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.example.demo.dto.AdminSkillDocumentResponse;
import com.example.demo.dto.AdminSkillVerificationHistoryResponse;
import com.example.demo.dto.AdminSkillVerificationRequest;
import com.example.demo.entity.WorkerDocumentType;
import com.example.demo.service.AdminSkillVerificationService;
import com.example.demo.service.WorkerDocumentService;

@RestController
@RequestMapping("/api/admin/worker-verification/skills")
public class AdminSkillVerificationController {

    private final AdminSkillVerificationService verificationService;
    private final WorkerDocumentService documentService;

    public AdminSkillVerificationController(
            AdminSkillVerificationService verificationService,
            WorkerDocumentService documentService) {

        this.verificationService = verificationService;
        this.documentService = documentService;
    }

    // --------------------------------------------------
    // 1. GET PENDING SKILL CERTIFICATES
    // --------------------------------------------------

    @GetMapping("/pending")
    public ResponseEntity<List<AdminSkillDocumentResponse>>
    getPendingSkillDocuments() {

        return ResponseEntity.ok(
                verificationService.getPendingSkillDocuments()
        );
    }

    // --------------------------------------------------
    // 2. PREVIEW SKILL CERTIFICATE
    // --------------------------------------------------

    @GetMapping("/documents/{documentId}/preview")
    public ResponseEntity<Resource> previewDocument(
            @PathVariable Long documentId) {

        String contentType =
                documentService.getDocumentContentTypeForAdmin(
                        documentId,
                        WorkerDocumentType.SKILL_CERTIFICATE
                );

        Resource resource =
                documentService.getDocumentForAdmin(
                        documentId,
                        WorkerDocumentType.SKILL_CERTIFICATE
                );

        MediaType mediaType;

        try {
            mediaType = MediaType.parseMediaType(contentType);
        } catch (Exception ex) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .header(
                        HttpHeaders.CACHE_CONTROL,
                        "no-store, no-cache, must-revalidate"
                )
                .header("X-Content-Type-Options", "nosniff")
                .body(resource);
    }

    // --------------------------------------------------
    // 3. DOWNLOAD SKILL CERTIFICATE
    // --------------------------------------------------

    @GetMapping("/documents/{documentId}/download")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable Long documentId) {

        String contentType =
                documentService.getDocumentContentTypeForAdmin(
                        documentId,
                        WorkerDocumentType.SKILL_CERTIFICATE
                );

        Resource resource =
                documentService.getDocumentForAdmin(
                        documentId,
                        WorkerDocumentType.SKILL_CERTIFICATE
                );

        MediaType mediaType;

        try {
            mediaType = MediaType.parseMediaType(contentType);
        } catch (Exception ex) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment")
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .header("X-Content-Type-Options", "nosniff")
                .body(resource);
    }

    // --------------------------------------------------
    // 4. APPROVE SKILL CERTIFICATE
    // --------------------------------------------------

    @PostMapping("/documents/{documentId}/approve")
    public ResponseEntity<AdminSkillVerificationHistoryResponse>
    approveSkillDocument(
            @PathVariable Long documentId,
            Authentication authentication,
            @Valid @RequestBody AdminSkillVerificationRequest request) {

        return ResponseEntity.ok(
                verificationService.approveSkillDocument(
                        documentId,
                        authentication.getName(),
                        request
                )
        );
    }

    // --------------------------------------------------
    // 5. REJECT SKILL CERTIFICATE
    // --------------------------------------------------

    @PostMapping("/documents/{documentId}/reject")
    public ResponseEntity<AdminSkillVerificationHistoryResponse>
    rejectSkillDocument(
            @PathVariable Long documentId,
            Authentication authentication,
            @Valid @RequestBody AdminSkillVerificationRequest request) {

        return ResponseEntity.ok(
                verificationService.rejectSkillDocument(
                        documentId,
                        authentication.getName(),
                        request
                )
        );
    }

    // --------------------------------------------------
    // 6. GET WORKER SKILL VERIFICATION HISTORY
    // --------------------------------------------------

    @GetMapping("/workers/{workerId}/history")
    public ResponseEntity<List<AdminSkillVerificationHistoryResponse>>
    getVerificationHistory(@PathVariable Long workerId) {

        return ResponseEntity.ok(
                verificationService.getVerificationHistory(workerId)
        );
    }

    // --------------------------------------------------
    // 7. REQUEST SKILL REVERIFICATION
    // --------------------------------------------------

    @PostMapping("/workers/{workerId}/request-reverification")
    public ResponseEntity<AdminSkillVerificationHistoryResponse>
    requestReverification(
            @PathVariable Long workerId,
            Authentication authentication,
            @Valid @RequestBody AdminSkillVerificationRequest request) {

        return ResponseEntity.ok(
                verificationService.requestReverification(
                        workerId,
                        authentication.getName(),
                        request
                )
        );
    }
}
