package com.example.demo.service;

import java.util.List;
import com.example.demo.dto.InspectionFeePaymentResponse;
import com.example.demo.dto.CustomerWorkDecisionRequest;
import com.example.demo.dto.GenerateJobOtpResponse;
import com.example.demo.dto.JobProgressResponse;
import com.example.demo.dto.JobResponse;
import com.example.demo.dto.OfflinePaymentConfirmationRequest;
import com.example.demo.dto.VerifyJobOtpRequest;
import com.example.demo.dto.VerifyJobOtpResponse;

public interface JobService {

    JobResponse createJobFromApprovedQuotation(Long userId, Long quotationId);

    JobResponse getWorkerJob(Long userId, Long jobId);

    JobResponse getCustomerJob(Long userId, Long jobId);

    List<JobResponse> getWorkerJobs(Long userId);

    List<JobResponse> getCustomerJobs(Long userId);

    JobResponse startJob(Long userId, Long jobId);

    JobResponse requestCompletion(Long userId, Long jobId);

    JobResponse decideWork(
            Long userId,
            Long jobId,
            CustomerWorkDecisionRequest request);

    JobResponse confirmCustomerPayment(
            Long userId,
            Long jobId,
            OfflinePaymentConfirmationRequest request);

    JobResponse confirmWorkerPayment(
            Long userId,
            Long jobId,
            OfflinePaymentConfirmationRequest request);

    GenerateJobOtpResponse generateCompletionOtp(Long userId, Long jobId);

    VerifyJobOtpResponse verifyCompletionOtp(
            Long userId,
            Long jobId,
            VerifyJobOtpRequest request);

    List<JobProgressResponse> getWorkerJobProgress(Long userId, Long jobId);

    List<JobProgressResponse> getCustomerJobProgress(Long userId, Long jobId);

    JobResponse confirmJobCompletion(Long userId, Long jobId);
    
    InspectionFeePaymentResponse confirmCustomerInspectionFeePayment(
            Long userId,
            Long bookingId,
            OfflinePaymentConfirmationRequest request);

    InspectionFeePaymentResponse confirmWorkerInspectionFeePayment(
            Long userId,
            Long bookingId,
            OfflinePaymentConfirmationRequest request);

    InspectionFeePaymentResponse getCustomerInspectionFeePayment(
            Long userId,
            Long bookingId);

    InspectionFeePaymentResponse getWorkerInspectionFeePayment(
            Long userId,
            Long bookingId);
}