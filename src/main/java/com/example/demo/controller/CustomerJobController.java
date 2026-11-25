package com.example.demo.controller;
import com.example.demo.dto.InspectionFeePaymentResponse;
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
import com.example.demo.dto.CustomerWorkDecisionRequest;
import com.example.demo.dto.OfflinePaymentConfirmationRequest;
import jakarta.validation.Valid;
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
 // CUSTOMER ACCEPTS WORK OR REPORTS AN ISSUE
 // =====================================================

 @PatchMapping("/{jobId}/work-decision")
 public ResponseEntity<JobResponse> decideWork(
         Authentication authentication,
         @PathVariable Long jobId,
         @Valid @RequestBody CustomerWorkDecisionRequest request) {

     return ResponseEntity.ok(
             jobService.decideWork(
                     getLoggedInCustomerId(authentication),
                     jobId,
                     request));
 }


 // =====================================================
 // CUSTOMER CONFIRMS OFFLINE PAYMENT
 // =====================================================

 @PostMapping("/{jobId}/payment-confirmation")
 public ResponseEntity<JobResponse> confirmPayment(
         Authentication authentication,
         @PathVariable Long jobId,
         @Valid @RequestBody OfflinePaymentConfirmationRequest request) {

     return ResponseEntity.ok(
             jobService.confirmCustomerPayment(
                     getLoggedInCustomerId(authentication),
                     jobId,
                     request));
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
    
    @PostMapping("/bookings/{bookingId}/inspection-fee-payment")
    public ResponseEntity<InspectionFeePaymentResponse> confirmInspectionFeePayment(
            Authentication authentication,
            @PathVariable Long bookingId,
            @Valid @RequestBody OfflinePaymentConfirmationRequest request) {

        return ResponseEntity.ok(
                jobService.confirmCustomerInspectionFeePayment(
                        getLoggedInCustomerId(authentication),
                        bookingId,
                        request));
    }

    @GetMapping("/bookings/{bookingId}/inspection-fee-payment")
    public ResponseEntity<InspectionFeePaymentResponse> getInspectionFeePayment(
            Authentication authentication,
            @PathVariable Long bookingId) {

        return ResponseEntity.ok(
                jobService.getCustomerInspectionFeePayment(
                        getLoggedInCustomerId(authentication),
                        bookingId));
    }
}