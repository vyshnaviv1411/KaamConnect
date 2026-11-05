
package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.SkillVerificationReview;

@Repository
public interface SkillVerificationReviewRepository
        extends JpaRepository<SkillVerificationReview, Long> {

    List<SkillVerificationReview>
    findByWorkerProfileWorkerProfileIdOrderByReviewedAtDesc(
            Long workerProfileId);
}
