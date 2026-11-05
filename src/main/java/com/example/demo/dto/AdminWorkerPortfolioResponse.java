package com.example.demo.dto;

import java.time.LocalDateTime;

public class AdminWorkerPortfolioResponse {

    private Long portfolioId;
    private String title;
    private String description;
    private String originalFileName;
    private String contentType;
    private LocalDateTime uploadedAt;

    // Six-argument constructor
    public AdminWorkerPortfolioResponse(
            Long portfolioId,
            String title,
            String description,
            String originalFileName,
            String contentType,
            LocalDateTime uploadedAt) {

        this.portfolioId = portfolioId;
        this.title = title;
        this.description = description;
        this.originalFileName = originalFileName;
        this.contentType = contentType;
        this.uploadedAt = uploadedAt;
    }

    public Long getPortfolioId() {
        return portfolioId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public String getContentType() {
        return contentType;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }
}