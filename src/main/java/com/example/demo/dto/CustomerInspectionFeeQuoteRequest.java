
package com.example.demo.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class CustomerInspectionFeeQuoteRequest {

    @NotNull(message = "Worker profile ID is required")
    @Positive(message = "Worker profile ID must be positive")
    private Long workerProfileId;

    @NotNull(message = "Service specialisation ID is required")
    @Positive(message = "Service specialisation ID must be positive")
    private Long specialisationId;

    public Long getWorkerProfileId() {
        return workerProfileId;
    }

    public void setWorkerProfileId(Long workerProfileId) {
        this.workerProfileId = workerProfileId;
    }

    public Long getSpecialisationId() {
        return specialisationId;
    }

    public void setSpecialisationId(Long specialisationId) {
        this.specialisationId = specialisationId;
    }
}
