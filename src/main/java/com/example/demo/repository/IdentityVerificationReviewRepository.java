package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.IdentityVerificationReview;

@Repository
public interface IdentityVerificationReviewRepository
        extends JpaRepository<IdentityVerificationReview, Long> {

    List<IdentityVerificationReview>
    findByWorkerProfileWorkerProfileIdOrderByReviewedAtDesc(
            Long workerProfileId);
}