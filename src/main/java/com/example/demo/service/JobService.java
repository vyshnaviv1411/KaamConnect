package com.example.demo.service;

import java.util.List;
import com.example.demo.dto.GenerateJobOtpResponse;
import com.example.demo.dto.VerifyJobOtpRequest;
import com.example.demo.dto.VerifyJobOtpResponse;
import com.example.demo.dto.JobResponse;
import java.util.List;
import com.example.demo.dto.JobProgressResponse;
public interface JobService {

    JobResponse createJobFromApprovedQuotation(
            Long userId,
            Long quotationId);

    JobResponse getWorkerJob(
            Long userId,
            Long jobId);

    JobResponse getCustomerJob(
            Long userId,
            Long jobId);

    List<JobResponse> getWorkerJobs(Long userId);

    List<JobResponse> getCustomerJobs(Long userId);

    JobResponse startJob(Long userId, Long jobId);
    JobResponse requestCompletion(Long userId, Long jobId);

    GenerateJobOtpResponse generateCompletionOtp(
            Long userId,
            Long jobId);

    VerifyJobOtpResponse verifyCompletionOtp(
            Long userId,
            Long jobId,
            VerifyJobOtpRequest request);
    
    List<JobProgressResponse> getWorkerJobProgress(
            Long userId,
            Long jobId);

    List<JobProgressResponse> getCustomerJobProgress(
            Long userId,
            Long jobId);

    JobResponse confirmJobCompletion(
            Long userId,
            Long jobId);
}