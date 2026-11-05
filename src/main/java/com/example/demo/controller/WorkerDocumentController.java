package com.example.demo.controller;

import java.util.List;
import java.util.Map;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.dto.WorkerDocumentResponse;
import com.example.demo.entity.WorkerDocumentType;
import com.example.demo.service.UserService;
import com.example.demo.service.WorkerDocumentService;

@RestController
@RequestMapping("/api/worker/documents")
public class WorkerDocumentController {

    private final WorkerDocumentService documentService;
    private final UserService userService;

    public WorkerDocumentController(
            WorkerDocumentService documentService,
            UserService userService) {

        this.documentService = documentService;
        this.userService = userService;
    }

    private Long getLoggedInUserId(Authentication authentication) {

        return userService.getUserByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found"))
                .getUserId();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<WorkerDocumentResponse> uploadDocument(
            Authentication authentication,
            @RequestParam("documentType") WorkerDocumentType documentType,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "description", required = false)
            String description) {

        Long userId = getLoggedInUserId(authentication);

        return ResponseEntity.ok(
                documentService.uploadDocument(
                        userId,
                        documentType,
                        file,
                        description
                )
        );
    }

    @GetMapping
    public ResponseEntity<List<WorkerDocumentResponse>> getMyDocuments(
            Authentication authentication) {

        Long userId = getLoggedInUserId(authentication);

        return ResponseEntity.ok(
                documentService.getMyDocuments(userId)
        );
    }

    @GetMapping("/{documentId}/download")
    public ResponseEntity<Resource> downloadMyDocument(
            Authentication authentication,
            @PathVariable Long documentId) {

        Long userId = getLoggedInUserId(authentication);

        Resource resource =
                documentService.getMyDocument(userId, documentId);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment"
                )
                .body(resource);
    }

    @DeleteMapping("/{documentId}")
    public ResponseEntity<?> deleteMyDocument(
            Authentication authentication,
            @PathVariable Long documentId) {

        Long userId = getLoggedInUserId(authentication);

        documentService.deleteMyDocument(userId, documentId);

        return ResponseEntity.ok(
                Map.of("message", "Document deleted successfully")
        );
    }
}