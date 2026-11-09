package com.example.demo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.GenerateJobOtpResponse;
import com.example.demo.dto.JobProgressResponse;
import com.example.demo.dto.JobResponse;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.service.JobService;
import com.example.demo.service.UserService;

@RestController
@RequestMapping("/api/customer/jobs")
public class CustomerJobController {

    private final JobService jobService;
    private final UserService userService;

    public CustomerJobController(
            JobService jobService,
            UserService userService) {

        this.jobService = jobService;
        this.userService = userService;
    }

    // =====================================================
    // GET LOGGED-IN CUSTOMER ID
    // =====================================================

    private Long getLoggedInCustomerId(
            Authentication authentication) {

        if (authentication == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication is required");
        }

        User user = userService.getUserByEmail(
                authentication.getName())
                .orElseThrow(() ->
                        new org.springframework.web.server.ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Authenticated user not found"));

        if (user.getRole() != Role.CUSTOMER) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only customers can access these operations");
        }

        return user.getUserId();
    }

    // =====================================================
    // 1. GET SINGLE JOB
    // =====================================================

    @GetMapping("/{jobId}")
    public ResponseEntity<JobResponse> getJob(
            Authentication authentication,
            @PathVariable Long jobId) {

        return ResponseEntity.ok(
                jobService.getCustomerJob(
                        getLoggedInCustomerId(authentication),
                        jobId));
    }

    // =====================================================
    // 2. GET ALL CUSTOMER JOBS
    // =====================================================

    @GetMapping
    public ResponseEntity<List<JobResponse>> getMyJobs(
            Authentication authentication) {

        return ResponseEntity.ok(
                jobService.getCustomerJobs(
                        getLoggedInCustomerId(authentication)));
    }

    // =====================================================
    // 3. GENERATE COMPLETION OTP
    // =====================================================

    @PostMapping("/{jobId}/generate-otp")
    public ResponseEntity<GenerateJobOtpResponse> generateOtp(
            Authentication authentication,
            @PathVariable Long jobId) {

        return ResponseEntity.ok(
                jobService.generateCompletionOtp(
                        getLoggedInCustomerId(authentication),
                        jobId));
    }

    // =====================================================
    // 4. CONFIRM JOB COMPLETION
    // =====================================================

    @PatchMapping("/{jobId}/confirm-completion")
    public ResponseEntity<JobResponse> confirmCompletion(
            Authentication authentication,
            @PathVariable Long jobId) {

        return ResponseEntity.ok(
                jobService.confirmJobCompletion(
                        getLoggedInCustomerId(authentication),
                        jobId));
    }

    // =====================================================
    // 5. VIEW JOB PROGRESS TIMELINE
    // =====================================================

    @GetMapping("/{jobId}/progress")
    public ResponseEntity<List<JobProgressResponse>> getJobProgress(
            Authentication authentication,
            @PathVariable Long jobId) {

        return ResponseEntity.ok(
                jobService.getCustomerJobProgress(
                        getLoggedInCustomerId(authentication),
                        jobId));
    }
}