package com.example.demo.repository;

import com.example.demo.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    boolean existsByJob_JobId(Long jobId);

    List<Review> findByWorkerProfile_WorkerProfileIdOrderByCreatedAtDesc(
            Long workerProfileId
    );

    List<Review> findByCustomerProfile_ProfileIdOrderByCreatedAtDesc(
            Long customerProfileId
    );

    long countByWorkerProfile_WorkerProfileId(Long workerProfileId);
}