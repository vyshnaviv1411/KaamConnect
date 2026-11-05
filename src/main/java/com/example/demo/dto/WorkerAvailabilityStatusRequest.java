
package com.example.demo.dto;

import jakarta.validation.constraints.NotNull;

public class WorkerAvailabilityStatusRequest {

    @NotNull(message = "Availability status is required")
    private Boolean availableForWork;

    public WorkerAvailabilityStatusRequest() {
    }

    public Boolean getAvailableForWork() {
        return availableForWork;
    }

    public void setAvailableForWork(Boolean availableForWork) {
        this.availableForWork = availableForWork;
    }
}
