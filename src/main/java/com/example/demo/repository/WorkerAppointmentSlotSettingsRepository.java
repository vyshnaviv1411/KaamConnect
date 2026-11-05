package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.WorkerAppointmentSlotSettings;

public interface WorkerAppointmentSlotSettingsRepository
        extends JpaRepository<WorkerAppointmentSlotSettings, Long> {

    Optional<WorkerAppointmentSlotSettings>
        findByWorkerProfile_WorkerProfileId(Long workerProfileId);
}