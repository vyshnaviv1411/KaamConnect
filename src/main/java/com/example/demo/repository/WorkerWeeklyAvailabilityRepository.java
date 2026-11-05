
package com.example.demo.repository;

import java.util.List;
import java.util.Optional;
import java.time.DayOfWeek;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.WorkerWeeklyAvailability;

public interface WorkerWeeklyAvailabilityRepository
        extends JpaRepository<WorkerWeeklyAvailability, Long> {

    List<WorkerWeeklyAvailability>
    findByWorkerProfile_WorkerProfileIdOrderByDayOfWeekAscStartTimeAsc(
            Long workerProfileId
    );

    List<WorkerWeeklyAvailability>
    findByWorkerProfile_WorkerProfileIdAndActiveTrueOrderByDayOfWeekAscStartTimeAsc(
            Long workerProfileId
    );

    List<WorkerWeeklyAvailability>
    findByWorkerProfile_WorkerProfileIdAndDayOfWeekAndActiveTrue(
            Long workerProfileId,
            DayOfWeek dayOfWeek
    );

    Optional<WorkerWeeklyAvailability>
    findByScheduleIdAndWorkerProfile_WorkerProfileId(
            Long scheduleId,
            Long workerProfileId
    );
}
