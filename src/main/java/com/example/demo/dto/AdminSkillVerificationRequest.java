
package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AdminSkillVerificationRequest {

    @NotBlank(message = "Review reason is required")
    @Size(max = 500, message = "Reason cannot exceed 500 characters")
    private String reason;

    public AdminSkillVerificationRequest() {
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
