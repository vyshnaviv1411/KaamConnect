package com.example.demo.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class BookingRescheduleDecisionRequest {

    @NotNull(message = "Approval decision is required")
    private Boolean approved;

    @Size(max = 1000, message = "Response reason cannot exceed 1000 characters")
    private String responseReason;

    public Boolean getApproved() {
        return approved;
    }

    public void setApproved(Boolean approved) {
        this.approved = approved;
    }

    public String getResponseReason() {
        return responseReason;
    }

    public void setResponseReason(String responseReason) {
        this.responseReason = responseReason;
    }
}