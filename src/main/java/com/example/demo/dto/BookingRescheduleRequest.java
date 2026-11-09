package com.example.demo.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class BookingRescheduleRequest {

    @NotNull(message = "Proposed start date and time are required")
    private LocalDateTime proposedStartDateTime;

    @NotNull(message = "Proposed end date and time are required")
    private LocalDateTime proposedEndDateTime;

    @NotBlank(message = "Rescheduling reason is required")
    @Size(max = 1000, message = "Reason cannot exceed 1000 characters")
    private String reason;

    public LocalDateTime getProposedStartDateTime() {
        return proposedStartDateTime;
    }

    public void setProposedStartDateTime(LocalDateTime proposedStartDateTime) {
        this.proposedStartDateTime = proposedStartDateTime;
    }

    public LocalDateTime getProposedEndDateTime() {
        return proposedEndDateTime;
    }

    public void setProposedEndDateTime(LocalDateTime proposedEndDateTime) {
        this.proposedEndDateTime = proposedEndDateTime;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}