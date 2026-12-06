
package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.WorkerProfile;
import com.example.demo.entity.IdentityVerificationStatus;
import com.example.demo.entity.SkillVerificationStatus;

@Repository
public interface WorkerProfileRepository
        extends JpaRepository<WorkerProfile, Long> {

    Optional<WorkerProfile> findByUserUserId(Long userId);

    @Query(value = """
            select * from worker_profiles
            where user_id = :userId
            for update
            """, nativeQuery = true)
    Optional<WorkerProfile> findByUserUserIdForUpdate(
            @Param("userId") Long userId);

    boolean existsByUserUserId(Long userId);

    long countByIdentityVerificationStatus(
            IdentityVerificationStatus status);

    long countBySkillVerificationStatus(
            SkillVerificationStatus status);
}
