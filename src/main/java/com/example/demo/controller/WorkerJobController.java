package com.example.demo.controller;
import com.example.demo.dto.InspectionFeePaymentResponse;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.JobProgressResponse;
import com.example.demo.dto.JobResponse;
import com.example.demo.dto.VerifyJobOtpRequest;
import com.example.demo.dto.VerifyJobOtpResponse;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.service.JobService;
import com.example.demo.service.UserService;

import jakarta.validation.Valid;
import com.example.demo.dto.OfflinePaymentConfirmationRequest;
import jakarta.validation.Valid;
@RestController
@RequestMapping("/api/worker/jobs")
public class WorkerJobController {

    private final JobService jobService;
    private final UserService userService;

    public WorkerJobController(
            JobService jobService,
            UserService userService) {

        this.jobService = jobService;
        this.userService = userService;
    }

    // =====================================================
    // GET LOGGED-IN WORKER ID
    // =====================================================

    private Long getLoggedInWorkerId(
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

        if (user.getRole() != Role.WORKER) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only workers can access these operations");
        }

        return user.getUserId();
    }

    // =====================================================
    // 1. CREATE JOB FROM APPROVED QUOTATION
    // =====================================================

    @PostMapping("/quotations/{quotationId}")
    public ResponseEntity<JobResponse> createJob(
            Authentication authentication,
            @PathVariable Long quotationId) {

        JobResponse response =
                jobService.createJobFromApprovedQuotation(
                        getLoggedInWorkerId(authentication),
                        quotationId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // =====================================================
    // 2. GET SINGLE JOB
    // =====================================================

    @GetMapping("/{jobId}")
    public ResponseEntity<JobResponse> getJob(
            Authentication authentication,
            @PathVariable Long jobId) {

        return ResponseEntity.ok(
                jobService.getWorkerJob(
                        getLoggedInWorkerId(authentication),
                        jobId));
    }

    // =====================================================
    // 3. GET ALL WORKER JOBS
    // =====================================================

    @GetMapping
    public ResponseEntity<List<JobResponse>> getMyJobs(
            Authentication authentication) {

        return ResponseEntity.ok(
                jobService.getWorkerJobs(
                        getLoggedInWorkerId(authentication)));
    }

    // =====================================================
    // 4. START JOB
    // =====================================================

    @PatchMapping("/{jobId}/start")
    public ResponseEntity<JobResponse> startJob(
            Authentication authentication,
            @PathVariable Long jobId) {

        return ResponseEntity.ok(
                jobService.startJob(
                        getLoggedInWorkerId(authentication),
                        jobId));
    }

    // =====================================================
    // 5. REQUEST JOB COMPLETION
    // =====================================================

    @PatchMapping("/{jobId}/request-completion")
    public ResponseEntity<JobResponse> requestCompletion(
            Authentication authentication,
            @PathVariable Long jobId) {

        return ResponseEntity.ok(
                jobService.requestCompletion(
                        getLoggedInWorkerId(authentication),
                        jobId));
    }
 // =====================================================
 // WORKER CONFIRMS OFFLINE PAYMENT
 // =====================================================

 @PostMapping("/{jobId}/payment-confirmation")
 public ResponseEntity<JobResponse> confirmPayment(
         Authentication authentication,
         @PathVariable Long jobId,
         @Valid @RequestBody OfflinePaymentConfirmationRequest request) {

     return ResponseEntity.ok(
             jobService.confirmWorkerPayment(
                     getLoggedInWorkerId(authentication),
                     jobId,
                     request));
 }
    // =====================================================
    // 6. VERIFY CUSTOMER COMPLETION OTP
    // =====================================================

    @PostMapping("/{jobId}/verify-otp")
    public ResponseEntity<VerifyJobOtpResponse> verifyOtp(
            Authentication authentication,
            @PathVariable Long jobId,
            @Valid @RequestBody VerifyJobOtpRequest request) {

        return ResponseEntity.ok(
                jobService.verifyCompletionOtp(
                        getLoggedInWorkerId(authentication),
                        jobId,
                        request));
    }

    // =====================================================
    // 7. VIEW JOB PROGRESS TIMELINE
    // =====================================================

    @GetMapping("/{jobId}/progress")
    public ResponseEntity<List<JobProgressResponse>> getJobProgress(
            Authentication authentication,
            @PathVariable Long jobId) {

        return ResponseEntity.ok(
                jobService.getWorkerJobProgress(
                        getLoggedInWorkerId(authentication),
                        jobId));
    }
    
    @PostMapping("/bookings/{bookingId}/inspection-fee-payment")
    public ResponseEntity<InspectionFeePaymentResponse> confirmInspectionFeePayment(
            Authentication authentication,
            @PathVariable Long bookingId,
            @Valid @RequestBody OfflinePaymentConfirmationRequest request) {

        return ResponseEntity.ok(
                jobService.confirmWorkerInspectionFeePayment(
                        getLoggedInWorkerId(authentication),
                        bookingId,
                        request));
    }

    @GetMapping("/bookings/{bookingId}/inspection-fee-payment")
    public ResponseEntity<InspectionFeePaymentResponse> getInspectionFeePayment(
            Authentication authentication,
            @PathVariable Long bookingId) {

        return ResponseEntity.ok(
                jobService.getWorkerInspectionFeePayment(
                        getLoggedInWorkerId(authentication),
                        bookingId));
    }
}