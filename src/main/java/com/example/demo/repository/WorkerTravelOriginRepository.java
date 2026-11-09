
package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.WorkerTravelOrigin;

@Repository
public interface WorkerTravelOriginRepository
        extends JpaRepository<WorkerTravelOrigin, Long> {

    Optional<WorkerTravelOrigin>
    findByWorkerProfile_WorkerProfileId(Long workerProfileId);

    Optional<WorkerTravelOrigin>
    findByOriginIdAndWorkerProfile_WorkerProfileId(
            Long originId,
            Long workerProfileId
    );

    boolean existsByWorkerProfile_WorkerProfileId(
            Long workerProfileId
    );
}
