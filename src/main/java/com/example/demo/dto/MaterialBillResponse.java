package com.example.demo.dto;

import java.time.LocalDateTime;

public class MaterialBillResponse {

    private Long materialBillId;
    private Long jobId;
    private String originalFileName;
    private String contentType;
    private Long fileSize;
    private LocalDateTime uploadedAt;

    public MaterialBillResponse(
            Long materialBillId,
            Long jobId,
            String originalFileName,
            String contentType,
            Long fileSize,
            LocalDateTime uploadedAt) {

        this.materialBillId = materialBillId;
        this.jobId = jobId;
        this.originalFileName = originalFileName;
        this.contentType = contentType;
        this.fileSize = fileSize;
        this.uploadedAt = uploadedAt;
    }

    public Long getMaterialBillId() {
        return materialBillId;
    }

    public Long getJobId() {
        return jobId;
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

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }
}