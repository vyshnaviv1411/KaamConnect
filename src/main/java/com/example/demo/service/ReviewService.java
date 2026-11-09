package com.example.demo.service;

import com.example.demo.dto.ReviewRequest;
import com.example.demo.dto.ReviewResponse;
import com.example.demo.dto.WorkerReviewSummaryResponse;

import java.util.List;

public interface ReviewService {

    ReviewResponse submitReview(
            Long userId,
            Long jobId,
            ReviewRequest request
    );

    List<ReviewResponse> getCustomerReviews(Long userId);

    List<ReviewResponse> getWorkerReviews(Long userId);

    WorkerReviewSummaryResponse getPublicWorkerReviews(Long workerProfileId);
}