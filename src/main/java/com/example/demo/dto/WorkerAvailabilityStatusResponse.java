
package com.example.demo.dto;

import java.time.LocalDateTime;

public class WorkerAvailabilityStatusResponse {

    private Long workerProfileId;
    private Boolean availableForWork;
    private LocalDateTime updatedAt;

    public WorkerAvailabilityStatusResponse(
            Long workerProfileId,
            Boolean availableForWork,
            LocalDateTime updatedAt) {
        this.workerProfileId = workerProfileId;
        this.availableForWork = availableForWork;
        this.updatedAt = updatedAt;
    }

    public Long getWorkerProfileId() { return workerProfileId; }
    public Boolean getAvailableForWork() { return availableForWork; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
