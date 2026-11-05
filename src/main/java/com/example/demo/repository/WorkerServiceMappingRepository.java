package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.WorkerServiceMapping;

@Repository
public interface WorkerServiceMappingRepository
        extends JpaRepository<WorkerServiceMapping, Long> {

    List<WorkerServiceMapping>
    findByWorkerProfile_WorkerProfileId(Long workerProfileId);

    List<WorkerServiceMapping>
    findByWorkerProfile_WorkerProfileIdAndActiveTrue(Long workerProfileId);

    Optional<WorkerServiceMapping>
    findByWorkerProfile_WorkerProfileIdAndSpecialisation_SpecialisationId(
            Long workerProfileId,
            Long specialisationId
    );

    boolean existsByWorkerProfile_WorkerProfileIdAndSpecialisation_SpecialisationId(
            Long workerProfileId,
            Long specialisationId
    );
    List<WorkerServiceMapping>
    findBySpecialisation_SpecialisationIdAndActiveTrue(
            Long specialisationId
    );
}