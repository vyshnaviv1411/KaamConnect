package com.example.demo.dto;

import java.time.LocalDateTime;

public class JobProgressResponse {

    private Long progressId;
    private Long jobId;
    private String status;
    private String description;
    private String updatedByRole;
    private LocalDateTime createdAt;

    public JobProgressResponse(
            Long progressId,
            Long jobId,
            String status,
            String description,
            String updatedByRole,
            LocalDateTime createdAt) {

        this.progressId = progressId;
        this.jobId = jobId;
        this.status = status;
        this.description = description;
        this.updatedByRole = updatedByRole;
        this.createdAt = createdAt;
    }

    public Long getProgressId() {
        return progressId;
    }

    public Long getJobId() {
        return jobId;
    }

    public String getStatus() {
        return status;
    }

    public String getDescription() {
        return description;
    }

    public String getUpdatedByRole() {
        return updatedByRole;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}