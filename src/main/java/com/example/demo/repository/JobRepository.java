package com.example.demo.repository;

import java.util.List;
import java.util.Optional;
import java.util.Collection;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Job;
import com.example.demo.entity.JobStatus;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    long countByJobStatusIn(Collection<JobStatus> statuses);

    long countByQuotation_Inspection_Booking_WorkerProfile_WorkerProfileIdAndJobStatusIn(
            Long workerProfileId,
            Collection<JobStatus> statuses);

    long countByQuotation_Inspection_Booking_CustomerProfile_ProfileIdAndJobStatusIn(
            Long customerProfileId,
            Collection<JobStatus> statuses);

    Optional<Job> findByQuotation_QuotationId(Long quotationId);

    Optional<Job> findByJobIdAndQuotation_Inspection_Booking_WorkerProfile_WorkerProfileId(
            Long jobId,
            Long workerProfileId);

    Optional<Job> findByJobIdAndQuotation_Inspection_Booking_CustomerProfile_ProfileId(
            Long jobId,
            Long customerProfileId);

    List<Job> findByQuotation_Inspection_Booking_WorkerProfile_WorkerProfileIdOrderByCreatedAtDesc(
            Long workerProfileId);

    List<Job> findByQuotation_Inspection_Booking_CustomerProfile_ProfileIdOrderByCreatedAtDesc(
            Long customerProfileId);

    boolean existsByQuotation_QuotationId(Long quotationId);
}