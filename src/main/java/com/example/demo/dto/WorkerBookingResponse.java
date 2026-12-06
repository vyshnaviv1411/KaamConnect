package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.demo.entity.BookingStatus;
import java.time.LocalDateTime;
import com.example.demo.entity.RescheduleStatus;
public class WorkerBookingResponse {
	private LocalDateTime proposedAppointmentStartDateTime;
	private LocalDateTime proposedAppointmentEndDateTime;
	private String rescheduleRequestedBy;
	private String rescheduleReason;
	private RescheduleStatus rescheduleStatus;
    private Long bookingId;
    private Long customerProfileId;
    private Long workerProfileId;

    private Long categoryId;
    private String categoryName;

    private Long specialisationId;
    private String specialisationName;

    private LocalDateTime appointmentStartDateTime;
    private LocalDateTime appointmentEndDateTime;

    private String problemDescription;
    private BookingStatus bookingStatus;

    private String addressLabel;
    private String addressLine;
    private String landmark;
    private String locality;
    private String city;
    private String state;
    private String pincode;
    private String customerName;
    private String customerPhone;
    private boolean workerContactSharingConsent;
    private Boolean activeServiceAppointment;
    private Boolean appointmentManagementOpen;
    private String effectiveServiceStatus;
    private Double latitudeSnapshot;
    private Double longitudeSnapshot;

    private BigDecimal roundTripDistanceKm;
    private BigDecimal inspectionFee;
    private String currencyCode;
    private Boolean inspectionFeeAccepted;

    private String workerResponseReason;
    private String cancellationReason;

    private LocalDateTime createdAt;

    public WorkerBookingResponse(
            Long bookingId,
            Long customerProfileId,
            Long workerProfileId,
            Long categoryId,
            String categoryName,
            Long specialisationId,
            String specialisationName,
            LocalDateTime appointmentStartDateTime,
            LocalDateTime appointmentEndDateTime,
            String problemDescription,
            BookingStatus bookingStatus,
            String addressLabel,
            String addressLine,
            String landmark,
            String locality,
            String city,
            String state,
            String pincode,
            BigDecimal roundTripDistanceKm,
            BigDecimal inspectionFee,
            String currencyCode,
            Boolean inspectionFeeAccepted,
            String workerResponseReason,
            String cancellationReason,
            LocalDateTime createdAt) {

        this.bookingId = bookingId;
        this.customerProfileId = customerProfileId;
        this.workerProfileId = workerProfileId;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.specialisationId = specialisationId;
        this.specialisationName = specialisationName;
        this.appointmentStartDateTime = appointmentStartDateTime;
        this.appointmentEndDateTime = appointmentEndDateTime;
        this.problemDescription = problemDescription;
        this.bookingStatus = bookingStatus;
        this.addressLabel = addressLabel;
        this.addressLine = addressLine;
        this.landmark = landmark;
        this.locality = locality;
        this.city = city;
        this.state = state;
        this.pincode = pincode;
        this.roundTripDistanceKm = roundTripDistanceKm;
        this.inspectionFee = inspectionFee;
        this.currencyCode = currencyCode;
        this.inspectionFeeAccepted = inspectionFeeAccepted;
        this.workerResponseReason = workerResponseReason;
        this.cancellationReason = cancellationReason;
        this.createdAt = createdAt;
    }

    public Long getBookingId() { return bookingId; }
    public Long getCustomerProfileId() { return customerProfileId; }
    public Long getWorkerProfileId() { return workerProfileId; }
    public Long getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }
    public Long getSpecialisationId() { return specialisationId; }
    public String getSpecialisationName() { return specialisationName; }
    public LocalDateTime getAppointmentStartDateTime() { return appointmentStartDateTime; }
    public LocalDateTime getAppointmentEndDateTime() { return appointmentEndDateTime; }
    public String getProblemDescription() { return problemDescription; }
    public BookingStatus getBookingStatus() { return bookingStatus; }
    public String getAddressLabel() { return addressLabel; }
    public String getAddressLine() { return addressLine; }
    public String getLandmark() { return landmark; }
    public String getLocality() { return locality; }
    public String getCity() { return city; }
    public String getState() { return state; }
    public String getPincode() { return pincode; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }
    public boolean isWorkerContactSharingConsent() {
        return workerContactSharingConsent;
    }
    public void setWorkerContactSharingConsent(
            boolean workerContactSharingConsent) {
        this.workerContactSharingConsent = workerContactSharingConsent;
    }
    public Boolean getActiveServiceAppointment() { return activeServiceAppointment; }
    public void setActiveServiceAppointment(Boolean activeServiceAppointment) {
        this.activeServiceAppointment = activeServiceAppointment;
    }
    public Double getLatitudeSnapshot() { return latitudeSnapshot; }
    public void setLatitudeSnapshot(Double latitudeSnapshot) {
        this.latitudeSnapshot = latitudeSnapshot;
    }
    public Double getLongitudeSnapshot() { return longitudeSnapshot; }
    public void setLongitudeSnapshot(Double longitudeSnapshot) {
        this.longitudeSnapshot = longitudeSnapshot;
    }
    public Boolean getAppointmentManagementOpen() { return appointmentManagementOpen; }
    public void setAppointmentManagementOpen(Boolean appointmentManagementOpen) {
        this.appointmentManagementOpen = appointmentManagementOpen;
    }
    public String getEffectiveServiceStatus() { return effectiveServiceStatus; }
    public void setEffectiveServiceStatus(String effectiveServiceStatus) {
        this.effectiveServiceStatus = effectiveServiceStatus;
    }
    public BigDecimal getRoundTripDistanceKm() { return roundTripDistanceKm; }
    public BigDecimal getInspectionFee() { return inspectionFee; }
    public String getCurrencyCode() { return currencyCode; }
    public Boolean getInspectionFeeAccepted() { return inspectionFeeAccepted; }
    public String getWorkerResponseReason() { return workerResponseReason; }
    public String getCancellationReason() { return cancellationReason; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    
    public LocalDateTime getProposedAppointmentStartDateTime() {
        return proposedAppointmentStartDateTime;
    }

    public void setProposedAppointmentStartDateTime(
            LocalDateTime proposedAppointmentStartDateTime) {
        this.proposedAppointmentStartDateTime = proposedAppointmentStartDateTime;
    }

    public LocalDateTime getProposedAppointmentEndDateTime() {
        return proposedAppointmentEndDateTime;
    }

    public void setProposedAppointmentEndDateTime(
            LocalDateTime proposedAppointmentEndDateTime) {
        this.proposedAppointmentEndDateTime = proposedAppointmentEndDateTime;
    }

    public String getRescheduleRequestedBy() {
        return rescheduleRequestedBy;
    }

    public void setRescheduleRequestedBy(String rescheduleRequestedBy) {
        this.rescheduleRequestedBy = rescheduleRequestedBy;
    }

    public String getRescheduleReason() {
        return rescheduleReason;
    }

    public void setRescheduleReason(String rescheduleReason) {
        this.rescheduleReason = rescheduleReason;
    }

    public RescheduleStatus getRescheduleStatus() {
        return rescheduleStatus;
    }

    public void setRescheduleStatus(RescheduleStatus rescheduleStatus) {
        this.rescheduleStatus = rescheduleStatus;
    }
}
