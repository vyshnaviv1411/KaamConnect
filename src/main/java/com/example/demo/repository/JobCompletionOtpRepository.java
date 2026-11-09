package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.JobCompletionOtp;

@Repository
public interface JobCompletionOtpRepository
        extends JpaRepository<JobCompletionOtp, Long> {

    Optional<JobCompletionOtp> findByJob_JobId(Long jobId);
}