package com.example.demo.dto;

import java.time.LocalDateTime;

public record ReviewResponse(
        Long reviewId,
        Long jobId,
        Long workerProfileId,
        String workerName,
        String workerProfession,
        String customerName,
        Integer rating,
        String comment,
        LocalDateTime createdAt
) {
}