package com.example.demo.dto;

import java.time.LocalDateTime;

public class VerifyJobOtpResponse {

    private Long jobId;
    private boolean verified;
    private LocalDateTime verifiedAt;
    private String message;

    public VerifyJobOtpResponse(
            Long jobId,
            boolean verified,
            LocalDateTime verifiedAt,
            String message) {

        this.jobId = jobId;
        this.verified = verified;
        this.verifiedAt = verifiedAt;
        this.message = message;
    }

    public Long getJobId() {
        return jobId;
    }

    public boolean isVerified() {
        return verified;
    }

    public LocalDateTime getVerifiedAt() {
        return verifiedAt;
    }

    public String getMessage() {
        return message;
    }
}