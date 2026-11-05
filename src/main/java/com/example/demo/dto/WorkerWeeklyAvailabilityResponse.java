
package com.example.demo.dto;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class WorkerWeeklyAvailabilityResponse {

    private Long scheduleId;
    private Long workerProfileId;
    private DayOfWeek dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public WorkerWeeklyAvailabilityResponse(
            Long scheduleId,
            Long workerProfileId,
            DayOfWeek dayOfWeek,
            LocalTime startTime,
            LocalTime endTime,
            Boolean active,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
        this.scheduleId = scheduleId;
        this.workerProfileId = workerProfileId;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getScheduleId() { return scheduleId; }
    public Long getWorkerProfileId() { return workerProfileId; }
    public DayOfWeek getDayOfWeek() { return dayOfWeek; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public Boolean getActive() { return active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
