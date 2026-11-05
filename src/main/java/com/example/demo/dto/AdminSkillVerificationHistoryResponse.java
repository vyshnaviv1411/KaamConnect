
package com.example.demo.dto;

import java.time.LocalDateTime;

import com.example.demo.entity.SkillVerificationStatus;

public class AdminSkillVerificationHistoryResponse {

    private Long reviewId;
    private Long documentId;
    private Long workerId;
    private String workerName;
    private String adminName;
    private SkillVerificationStatus previousStatus;
    private SkillVerificationStatus newStatus;
    private String reason;
    private LocalDateTime reviewedAt;

    public AdminSkillVerificationHistoryResponse(
            Long reviewId,
            Long documentId,
            Long workerId,
            String workerName,
            String adminName,
            SkillVerificationStatus previousStatus,
            SkillVerificationStatus newStatus,
            String reason,
            LocalDateTime reviewedAt) {

        this.reviewId = reviewId;
        this.documentId = documentId;
        this.workerId = workerId;
        this.workerName = workerName;
        this.adminName = adminName;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.reason = reason;
        this.reviewedAt = reviewedAt;
    }

    public Long getReviewId() {
        return reviewId;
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

    public String getAdminName() {
        return adminName;
    }

    public SkillVerificationStatus getPreviousStatus() {
        return previousStatus;
    }

    public SkillVerificationStatus getNewStatus() {
        return newStatus;
    }

    public String getReason() {
        return reason;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }
}
