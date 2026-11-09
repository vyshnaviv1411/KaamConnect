package com.example.demo.controller;

import com.example.demo.dto.ReviewRequest;
import com.example.demo.dto.ReviewResponse;
import com.example.demo.dto.WorkerReviewSummaryResponse;
import com.example.demo.entity.User;
import com.example.demo.service.ReviewService;
import com.example.demo.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ReviewController {

    private final ReviewService reviewService;
    private final UserService userService;

    public ReviewController(
            ReviewService reviewService,
            UserService userService
    ) {
        this.reviewService = reviewService;
        this.userService = userService;
    }

    // CUSTOMER SUBMITS REVIEW

    @PostMapping("/customer/reviews/jobs/{jobId}")
    public ResponseEntity<ReviewResponse> submitReview(
            @PathVariable Long jobId,
            @Valid @RequestBody ReviewRequest request,
            Authentication authentication
    ) {

        User user = userService
                .getUserByEmail(authentication.getName())
                .orElseThrow();

        ReviewResponse response = reviewService.submitReview(
                user.getUserId(),
                jobId,
                request
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // CUSTOMER VIEW OWN REVIEWS

    @GetMapping("/customer/reviews")
    public ResponseEntity<List<ReviewResponse>> getCustomerReviews(
            Authentication authentication
    ) {

        User user = userService
                .getUserByEmail(authentication.getName())
                .orElseThrow();

        return ResponseEntity.ok(
                reviewService.getCustomerReviews(user.getUserId())
        );
    }

    // WORKER VIEW OWN REVIEWS

    @GetMapping("/worker/reviews")
    public ResponseEntity<List<ReviewResponse>> getWorkerReviews(
            Authentication authentication
    ) {

        User user = userService
                .getUserByEmail(authentication.getName())
                .orElseThrow();

        return ResponseEntity.ok(
                reviewService.getWorkerReviews(user.getUserId())
        );
    }

    // PUBLIC WORKER REVIEW SUMMARY

    @GetMapping("/workers/{workerProfileId}/reviews")
    public ResponseEntity<WorkerReviewSummaryResponse> getPublicWorkerReviews(
            @PathVariable Long workerProfileId
    ) {

        return ResponseEntity.ok(
                reviewService.getPublicWorkerReviews(workerProfileId)
        );
    }
}