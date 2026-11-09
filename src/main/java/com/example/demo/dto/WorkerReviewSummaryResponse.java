package com.example.demo.dto;

import java.util.List;

public record WorkerReviewSummaryResponse(
        Long workerProfileId,
        String workerName,
        String profession,
        Double averageRating,
        Long totalReviews,
        List<ReviewResponse> reviews
) {
}