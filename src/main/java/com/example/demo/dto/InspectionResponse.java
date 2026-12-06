package com.example.demo.dto;

import java.time.LocalDateTime;

import com.example.demo.entity.InspectionStatus;

public class InspectionResponse {

    private Long inspectionId;
    private Long bookingId;
    private Long customerProfileId;
    private Long workerProfileId;
    private String bookedServiceName;

    private InspectionStatus inspectionStatus;

    private String inspectionFindings;
    private String diagnosis;
    private String recommendedWork;
    private String additionalNotes;

    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public InspectionResponse(
            Long inspectionId,
            Long bookingId,
            Long customerProfileId,
            Long workerProfileId,
            InspectionStatus inspectionStatus,
            String inspectionFindings,
            String diagnosis,
            String recommendedWork,
            String additionalNotes,
            LocalDateTime startedAt,
            LocalDateTime completedAt,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {

        this.inspectionId = inspectionId;
        this.bookingId = bookingId;
        this.customerProfileId = customerProfileId;
        this.workerProfileId = workerProfileId;
        this.inspectionStatus = inspectionStatus;
        this.inspectionFindings = inspectionFindings;
        this.diagnosis = diagnosis;
        this.recommendedWork = recommendedWork;
        this.additionalNotes = additionalNotes;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getInspectionId() {
        return inspectionId;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public Long getCustomerProfileId() {
        return customerProfileId;
    }

    public Long getWorkerProfileId() {
        return workerProfileId;
    }

    public String getBookedServiceName() {
        return bookedServiceName;
    }

    public void setBookedServiceName(String bookedServiceName) {
        this.bookedServiceName = bookedServiceName;
    }

    public InspectionStatus getInspectionStatus() {
        return inspectionStatus;
    }

    public String getInspectionFindings() {
        return inspectionFindings;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public String getRecommendedWork() {
        return recommendedWork;
    }

    public String getAdditionalNotes() {
        return additionalNotes;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}