package com.example.demo.dto;

import java.time.LocalDateTime;

public class GenerateJobOtpResponse {

    private Long jobId;
    private String otp;
    private LocalDateTime expiresAt;
    private String message;

    public GenerateJobOtpResponse(
            Long jobId,
            String otp,
            LocalDateTime expiresAt,
            String message) {

        this.jobId = jobId;
        this.otp = otp;
        this.expiresAt = expiresAt;
        this.message = message;
    }

    public Long getJobId() {
        return jobId;
    }

    public String getOtp() {
        return otp;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public String getMessage() {
        return message;
    }
}