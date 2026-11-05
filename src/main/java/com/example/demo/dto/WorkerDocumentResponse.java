package com.example.demo.dto;

import java.time.LocalDateTime;

import java.util.Optional;

import com.example.demo.entity.WorkerDocument;
import com.example.demo.entity.WorkerDocumentType;

import com.example.demo.entity.WorkerDocumentType;

public class WorkerDocumentResponse {

    private Long documentId;
    private WorkerDocumentType documentType;
    private String originalFileName;
    private String contentType;
    private Long fileSize;
    private String description;
    private LocalDateTime uploadedAt;

    public WorkerDocumentResponse(
            Long documentId,
            WorkerDocumentType documentType,
            String originalFileName,
            String contentType,
            Long fileSize,
            String description,
            LocalDateTime uploadedAt) {

        this.documentId = documentId;
        this.documentType = documentType;
        this.originalFileName = originalFileName;
        this.contentType = contentType;
        this.fileSize = fileSize;
        this.description = description;
        this.uploadedAt = uploadedAt;
    }

    public Long getDocumentId() { return documentId; }
    public WorkerDocumentType getDocumentType() { return documentType; }
    public String getOriginalFileName() { return originalFileName; }
    public String getContentType() { return contentType; }
    public Long getFileSize() { return fileSize; }
    public String getDescription() { return description; }
    public LocalDateTime getUploadedAt() { return uploadedAt; }

}