package com.example.demo.dto;

import java.time.LocalDate;
import java.time.DayOfWeek;
import java.util.List;

public class WorkerDailySlotsResponse {

    private Long workerProfileId;
    private LocalDate date;
    private DayOfWeek dayOfWeek;
    private Integer appointmentDurationMinutes;
    private Boolean availableForWork;
    private List<AppointmentSlotResponse> slots;

    public WorkerDailySlotsResponse(
            Long workerProfileId,
            LocalDate date,
            DayOfWeek dayOfWeek,
            Integer appointmentDurationMinutes,
            Boolean availableForWork,
            List<AppointmentSlotResponse> slots) {

        this.workerProfileId = workerProfileId;
        this.date = date;
        this.dayOfWeek = dayOfWeek;
        this.appointmentDurationMinutes = appointmentDurationMinutes;
        this.availableForWork = availableForWork;
        this.slots = slots;
    }

    public Long getWorkerProfileId() {
        return workerProfileId;
    }

    public LocalDate getDate() {
        return date;
    }

    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    public Integer getAppointmentDurationMinutes() {
        return appointmentDurationMinutes;
    }

    public Boolean getAvailableForWork() {
        return availableForWork;
    }

    public List<AppointmentSlotResponse> getSlots() {
        return slots;
    }
}