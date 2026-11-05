
package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.WorkerAvailabilitySettings;

public interface WorkerAvailabilitySettingsRepository
        extends JpaRepository<WorkerAvailabilitySettings, Long> {

    Optional<WorkerAvailabilitySettings>
    findByWorkerProfile_WorkerProfileId(Long workerProfileId);
}
