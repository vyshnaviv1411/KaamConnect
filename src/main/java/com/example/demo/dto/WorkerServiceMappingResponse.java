package com.example.demo.dto;

import java.time.LocalDateTime;

public class WorkerServiceMappingResponse {

    private Long mappingId;
    private Long workerProfileId;
    private Long specialisationId;
    private String specialisationName;
    private Long categoryId;
    private String categoryName;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public WorkerServiceMappingResponse(
            Long mappingId,
            Long workerProfileId,
            Long specialisationId,
            String specialisationName,
            Long categoryId,
            String categoryName,
            Boolean active,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {

        this.mappingId = mappingId;
        this.workerProfileId = workerProfileId;
        this.specialisationId = specialisationId;
        this.specialisationName = specialisationName;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getMappingId() {
        return mappingId;
    }

    public Long getWorkerProfileId() {
        return workerProfileId;
    }

    public Long getSpecialisationId() {
        return specialisationId;
    }

    public String getSpecialisationName() {
        return specialisationName;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public Boolean getActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}