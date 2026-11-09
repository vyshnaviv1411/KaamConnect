
package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

import jakarta.validation.constraints.Size;

public class CustomerBookingRequest {

    @NotNull(message = "Worker profile ID is required")
    private Long workerProfileId;

    @NotNull(message = "Service specialisation ID is required")
    private Long specialisationId;

    @NotNull(message = "Appointment start time is required")
    private LocalDateTime appointmentStartDateTime;

    @NotNull(message = "Appointment end time is required")
    private LocalDateTime appointmentEndDateTime;

    @NotBlank(message = "Problem description is required")
    @Size(max = 2000, message = "Problem description cannot exceed 2000 characters")
    private String problemDescription;

    @NotNull(message = "Inspection fee acceptance is required")
    private Boolean inspectionFeeAccepted;

    @NotNull(message = "Accepted inspection fee is required")
    @DecimalMin(value = "0.00", message = "Accepted inspection fee cannot be negative")
    private BigDecimal acceptedInspectionFee;

    public Long getWorkerProfileId() {
        return workerProfileId;
    }

    public void setWorkerProfileId(Long workerProfileId) {
        this.workerProfileId = workerProfileId;
    }

    public Long getSpecialisationId() {
        return specialisationId;
    }

    public void setSpecialisationId(Long specialisationId) {
        this.specialisationId = specialisationId;
    }

    public LocalDateTime getAppointmentStartDateTime() {
        return appointmentStartDateTime;
    }

    public void setAppointmentStartDateTime(LocalDateTime appointmentStartDateTime) {
        this.appointmentStartDateTime = appointmentStartDateTime;
    }

    public LocalDateTime getAppointmentEndDateTime() {
        return appointmentEndDateTime;
    }

    public void setAppointmentEndDateTime(LocalDateTime appointmentEndDateTime) {
        this.appointmentEndDateTime = appointmentEndDateTime;
    }

    public String getProblemDescription() {
        return problemDescription;
    }

    public void setProblemDescription(String problemDescription) {
        this.problemDescription = problemDescription;
    }

    public Boolean getInspectionFeeAccepted() {
        return inspectionFeeAccepted;
    }

    public void setInspectionFeeAccepted(Boolean inspectionFeeAccepted) {
        this.inspectionFeeAccepted = inspectionFeeAccepted;
    }

    public BigDecimal getAcceptedInspectionFee() {
        return acceptedInspectionFee;
    }

    public void setAcceptedInspectionFee(BigDecimal acceptedInspectionFee) {
        this.acceptedInspectionFee = acceptedInspectionFee;
    }
}
