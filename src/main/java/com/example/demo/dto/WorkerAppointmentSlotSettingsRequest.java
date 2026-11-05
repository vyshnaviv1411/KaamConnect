package com.example.demo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class WorkerAppointmentSlotSettingsRequest {

    @NotNull(message = "Appointment duration is required")
    @Min(value = 15, message = "Minimum appointment duration is 15 minutes")
    @Max(value = 240, message = "Maximum appointment duration is 240 minutes")
    private Integer appointmentDurationMinutes;

    public Integer getAppointmentDurationMinutes() {
        return appointmentDurationMinutes;
    }

    public void setAppointmentDurationMinutes(Integer duration) {
        this.appointmentDurationMinutes = duration;
    }
}