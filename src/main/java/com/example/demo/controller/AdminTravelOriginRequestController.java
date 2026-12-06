package com.example.demo.controller;

import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.AdminTravelOriginDecisionRequest;
import com.example.demo.dto.TravelOriginChangeResponse;
import com.example.demo.entity.WorkerDocumentType;
import com.example.demo.entity.WorkerTravelOriginRequestStatus;
import com.example.demo.service.WorkerDocumentService;
import com.example.demo.service.WorkerTravelOriginChangeService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/travel-origin-requests")
public class AdminTravelOriginRequestController {

    private final WorkerTravelOriginChangeService changeService;
    private final WorkerDocumentService documentService;

    public AdminTravelOriginRequestController(
            WorkerTravelOriginChangeService changeService,
            WorkerDocumentService documentService) {
        this.changeService = changeService;
        this.documentService = documentService;
    }

    @GetMapping
    public List<TravelOriginChangeResponse> getRequests(
            @RequestParam(required = false)
            WorkerTravelOriginRequestStatus status) {
        return changeService.getAdminRequests(status);
    }

    @GetMapping("/documents/{documentId}/preview")
    public ResponseEntity<Resource> previewAddressProof(
            @PathVariable Long documentId) {
        String contentType = documentService
                .getDocumentContentTypeForAdmin(
                        documentId, WorkerDocumentType.ADDRESS_PROOF);
        Resource resource = documentService.getDocumentForAdmin(
                documentId, WorkerDocumentType.ADDRESS_PROOF);
        MediaType mediaType;
        try {
            mediaType = MediaType.parseMediaType(contentType);
        } catch (IllegalArgumentException exception) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .header("X-Content-Type-Options", "nosniff")
                .body(resource);
    }

    @PatchMapping("/{requestId}/approve")
    public TravelOriginChangeResponse approve(
            @PathVariable Long requestId,
            Authentication authentication) {
        return changeService.approve(requestId, authentication.getName());
    }

    @PatchMapping("/{requestId}/reject")
    public TravelOriginChangeResponse reject(
            @PathVariable Long requestId,
            Authentication authentication,
            @Valid @RequestBody AdminTravelOriginDecisionRequest request) {
        return changeService.reject(
                requestId, authentication.getName(), request.getReason());
    }
}
