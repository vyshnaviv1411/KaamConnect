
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

import com.example.demo.dto.AdminIdentityDocumentResponse;
import com.example.demo.dto.AdminIdentityVerificationHistoryResponse;
import com.example.demo.dto.AdminIdentityVerificationRequest;
import com.example.demo.entity.WorkerDocumentType;
import com.example.demo.service.AdminIdentityVerificationService;
import com.example.demo.service.WorkerDocumentService;

@RestController
@RequestMapping("/api/admin/worker-verification/identity")
public class AdminIdentityVerificationController {

    private final AdminIdentityVerificationService verificationService;
    private final WorkerDocumentService documentService;

    public AdminIdentityVerificationController(
            AdminIdentityVerificationService verificationService,
            WorkerDocumentService documentService) {

        this.verificationService = verificationService;
        this.documentService = documentService;
    }

    // --------------------------------------------------
    // 1. GET PENDING IDENTITY DOCUMENTS
    // --------------------------------------------------

    @GetMapping("/pending")
    public ResponseEntity<List<AdminIdentityDocumentResponse>>
    getPendingDocuments() {

        return ResponseEntity.ok(
                verificationService.getPendingIdentityDocuments()
        );
    }

    // --------------------------------------------------
    // 2. PREVIEW IDENTITY DOCUMENT
    // --------------------------------------------------

    @GetMapping("/documents/{documentId}/preview")
    public ResponseEntity<Resource> previewDocument(
            @PathVariable Long documentId) {

        String contentType =
                documentService.getDocumentContentTypeForAdmin(
                        documentId,
                        WorkerDocumentType.AADHAAR
                );

        Resource resource =
                documentService.getDocumentForAdmin(
                        documentId,
                        WorkerDocumentType.AADHAAR
                );

        MediaType mediaType;

        try {
            mediaType = MediaType.parseMediaType(contentType);
        } catch (Exception ex) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "inline"
                )
                .header(
                        HttpHeaders.CACHE_CONTROL,
                        "no-store, no-cache, must-revalidate"
                )
                .header("X-Content-Type-Options", "nosniff")
                .body(resource);
    }

    // --------------------------------------------------
    // 3. DOWNLOAD IDENTITY DOCUMENT
    // --------------------------------------------------

    @GetMapping("/documents/{documentId}/download")
    public ResponseEntity<Resource> downloadDocument(
            @PathVariable Long documentId) {

        String contentType =
                documentService.getDocumentContentTypeForAdmin(
                        documentId,
                        WorkerDocumentType.AADHAAR
                );

        Resource resource =
                documentService.getDocumentForAdmin(
                        documentId,
                        WorkerDocumentType.AADHAAR
                );

        MediaType mediaType;

        try {
            mediaType = MediaType.parseMediaType(contentType);
        } catch (Exception ex) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment"
                )
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .header("X-Content-Type-Options", "nosniff")
                .body(resource);
    }

    // --------------------------------------------------
    // 4. APPROVE IDENTITY DOCUMENT
    // --------------------------------------------------

    @PostMapping("/documents/{documentId}/approve")
    public ResponseEntity<AdminIdentityVerificationHistoryResponse>
    approveIdentityDocument(
            @PathVariable Long documentId,
            Authentication authentication,
            @Valid @RequestBody AdminIdentityVerificationRequest request) {

        return ResponseEntity.ok(
                verificationService.approveIdentityDocument(
                        documentId,
                        authentication.getName(),
                        request
                )
        );
    }

    // --------------------------------------------------
    // 5. REJECT IDENTITY DOCUMENT
    // --------------------------------------------------

    @PostMapping("/documents/{documentId}/reject")
    public ResponseEntity<AdminIdentityVerificationHistoryResponse>
    rejectIdentityDocument(
            @PathVariable Long documentId,
            Authentication authentication,
            @Valid @RequestBody AdminIdentityVerificationRequest request) {

        return ResponseEntity.ok(
                verificationService.rejectIdentityDocument(
                        documentId,
                        authentication.getName(),
                        request
                )
        );
    }

    // --------------------------------------------------
    // 6. GET WORKER VERIFICATION HISTORY
    // --------------------------------------------------

    @GetMapping("/workers/{workerId}/history")
    public ResponseEntity<List<AdminIdentityVerificationHistoryResponse>>
    getVerificationHistory(@PathVariable Long workerId) {

        return ResponseEntity.ok(
                verificationService.getVerificationHistory(workerId)
        );
    }

    // --------------------------------------------------
    // 7. REQUEST IDENTITY REVERIFICATION
    // --------------------------------------------------

    @PostMapping("/workers/{workerId}/request-reverification")
    public ResponseEntity<AdminIdentityVerificationHistoryResponse>
    requestReverification(
            @PathVariable Long workerId,
            Authentication authentication,
            @Valid @RequestBody AdminIdentityVerificationRequest request) {

        return ResponseEntity.ok(
                verificationService.requestReverification(
                        workerId,
                        authentication.getName(),
                        request
                )
        );
    }
}
