package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.WorkerSkill;

@Repository
public interface WorkerSkillRepository
        extends JpaRepository<WorkerSkill, Long> {

    List<WorkerSkill> findByWorkerProfileWorkerProfileId(Long workerProfileId);

    Optional<WorkerSkill> findBySkillIdAndWorkerProfileWorkerProfileId(
            Long skillId,
            Long workerProfileId
    );
}