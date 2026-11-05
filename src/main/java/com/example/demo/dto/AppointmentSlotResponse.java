package com.example.demo.dto;

import java.time.LocalDateTime;

public class AppointmentSlotResponse {

    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;

    public AppointmentSlotResponse(
            LocalDateTime startDateTime,
            LocalDateTime endDateTime) {

        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
    }

    public LocalDateTime getStartDateTime() {
        return startDateTime;
    }

    public LocalDateTime getEndDateTime() {
        return endDateTime;
    }
}