package com.example.demo.dto;

import java.time.LocalDateTime;

public class WorkerAppointmentSlotSettingsResponse {

    private Long workerProfileId;
    private Integer appointmentDurationMinutes;
    private LocalDateTime updatedAt;

    public WorkerAppointmentSlotSettingsResponse(
            Long workerProfileId,
            Integer appointmentDurationMinutes,
            LocalDateTime updatedAt) {

        this.workerProfileId = workerProfileId;
        this.appointmentDurationMinutes = appointmentDurationMinutes;
        this.updatedAt = updatedAt;
    }

    public Long getWorkerProfileId() {
        return workerProfileId;
    }

    public Integer getAppointmentDurationMinutes() {
        return appointmentDurationMinutes;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}