
package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.WorkerBlockedPeriod;

public interface WorkerBlockedPeriodRepository
        extends JpaRepository<WorkerBlockedPeriod, Long> {

    List<WorkerBlockedPeriod>
    findByWorkerProfile_WorkerProfileIdOrderByStartDateTimeAsc(
            Long workerProfileId
    );

    List<WorkerBlockedPeriod>
    findByWorkerProfile_WorkerProfileIdAndActiveTrueOrderByStartDateTimeAsc(
            Long workerProfileId
    );

    Optional<WorkerBlockedPeriod>
    findByBlockedPeriodIdAndWorkerProfile_WorkerProfileId(
            Long blockedPeriodId,
            Long workerProfileId
    );
}
