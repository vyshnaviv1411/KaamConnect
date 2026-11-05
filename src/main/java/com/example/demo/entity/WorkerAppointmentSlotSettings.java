package com.example.demo.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(
    name = "worker_appointment_slot_settings",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_worker_appointment_slot_settings",
            columnNames = "worker_profile_id"
        )
    }
)
public class WorkerAppointmentSlotSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long settingsId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "worker_profile_id", nullable = false)
    private WorkerProfile workerProfile;

    @Column(nullable = false)
    private Integer appointmentDurationMinutes = 60;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public WorkerAppointmentSlotSettings() {
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;

        if (appointmentDurationMinutes == null) {
            appointmentDurationMinutes = 60;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getSettingsId() {
        return settingsId;
    }

    public WorkerProfile getWorkerProfile() {
        return workerProfile;
    }

    public Integer getAppointmentDurationMinutes() {
        return appointmentDurationMinutes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setWorkerProfile(WorkerProfile workerProfile) {
        this.workerProfile = workerProfile;
    }

    public void setAppointmentDurationMinutes(Integer duration) {
        this.appointmentDurationMinutes = duration;
    }
}