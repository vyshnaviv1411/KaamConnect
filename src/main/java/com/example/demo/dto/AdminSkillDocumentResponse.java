
package com.example.demo.dto;

import java.time.LocalDateTime;

import com.example.demo.entity.SkillVerificationStatus;

public class AdminSkillDocumentResponse {

    private Long documentId;
    private Long workerId;
    private String workerName;
    private String workerEmail;
    private String originalFileName;
    private String contentType;
    private Long fileSize;
    private String description;
    private LocalDateTime uploadedAt;
    private SkillVerificationStatus verificationStatus;

    public AdminSkillDocumentResponse(
            Long documentId,
            Long workerId,
            String workerName,
            String workerEmail,
            String originalFileName,
            String contentType,
            Long fileSize,
            String description,
            LocalDateTime uploadedAt,
            SkillVerificationStatus verificationStatus) {

        this.documentId = documentId;
        this.workerId = workerId;
        this.workerName = workerName;
        this.workerEmail = workerEmail;
        this.originalFileName = originalFileName;
        this.contentType = contentType;
        this.fileSize = fileSize;
        this.description = description;
        this.uploadedAt = uploadedAt;
        this.verificationStatus = verificationStatus;
    }

    public Long getDocumentId() {
        return documentId;
    }

    public Long getWorkerId() {
        return workerId;
    }

    public String getWorkerName() {
        return workerName;
    }

    public String getWorkerEmail() {
        return workerEmail;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public String getContentType() {
        return contentType;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public SkillVerificationStatus getVerificationStatus() {
        return verificationStatus;
    }
}
