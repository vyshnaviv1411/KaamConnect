
package com.example.demo.dto;

import java.time.LocalDateTime;

public class AdminWorkerAccountActionResponse {

    private Long actionId;
    private Long workerId;
    private String workerName;
    private Long adminId;
    private String adminName;
    private String adminEmail;
    private String previousStatus;
    private String newStatus;
    private String reason;
    private LocalDateTime actionAt;

    public AdminWorkerAccountActionResponse(
            Long actionId,
            Long workerId,
            String workerName,
            Long adminId,
            String adminName,
            String adminEmail,
            String previousStatus,
            String newStatus,
            String reason,
            LocalDateTime actionAt) {

        this.actionId = actionId;
        this.workerId = workerId;
        this.workerName = workerName;
        this.adminId = adminId;
        this.adminName = adminName;
        this.adminEmail = adminEmail;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.reason = reason;
        this.actionAt = actionAt;
    }

    public Long getActionId() {
        return actionId;
    }

    public Long getWorkerId() {
        return workerId;
    }

    public String getWorkerName() {
        return workerName;
    }

    public Long getAdminId() {
        return adminId;
    }

    public String getAdminName() {
        return adminName;
    }

    public String getAdminEmail() {
        return adminEmail;
    }

    public String getPreviousStatus() {
        return previousStatus;
    }

    public String getNewStatus() {
        return newStatus;
    }

    public String getReason() {
        return reason;
    }

    public LocalDateTime getActionAt() {
        return actionAt;
    }
}
