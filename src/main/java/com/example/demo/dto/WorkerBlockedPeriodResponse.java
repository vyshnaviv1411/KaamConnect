
package com.example.demo.dto;

import java.time.LocalDateTime;

public class WorkerBlockedPeriodResponse {

    private Long blockedPeriodId;
    private Long workerProfileId;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private String reason;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public WorkerBlockedPeriodResponse(
            Long blockedPeriodId,
            Long workerProfileId,
            LocalDateTime startDateTime,
            LocalDateTime endDateTime,
            String reason,
            Boolean active,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
        this.blockedPeriodId = blockedPeriodId;
        this.workerProfileId = workerProfileId;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.reason = reason;
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getBlockedPeriodId() { return blockedPeriodId; }
    public Long getWorkerProfileId() { return workerProfileId; }
    public LocalDateTime getStartDateTime() { return startDateTime; }
    public LocalDateTime getEndDateTime() { return endDateTime; }
    public String getReason() { return reason; }
    public Boolean getActive() { return active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
