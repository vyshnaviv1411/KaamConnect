
package com.example.demo.dto;

import java.time.LocalDateTime;
import com.example.demo.entity.RescheduleStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.example.demo.entity.BookingStatus;

public class CustomerBookingResponse {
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

	private BigDecimal roundTripDistanceKm;
	private BigDecimal baseInspectionFee;
	private BigDecimal travelChargePerKm;
	private BigDecimal travelCharge;
	private BigDecimal rawInspectionFee;
	private BigDecimal minimumInspectionFee;
	private BigDecimal maximumInspectionFee;
	private BigDecimal inspectionFee;

	private String currencyCode;
	private Boolean inspectionFeeAccepted;
	private LocalDateTime inspectionFeeAcceptedAt;

	private LocalDateTime createdAt;
	private String cancellationReason;
	// Professional display information
	private String workerName;
	private String workerProfession;
	private String workerSpecialization;
	private Integer workerExperienceYears;
	private String workerProfilePhoto;
	private String workerCity;
	private String workerLocality;
	private String workerIdentityVerificationStatus;
	private String workerSkillVerificationStatus;
	private String effectiveServiceStatus;
	private Boolean appointmentManagementOpen;
	private String workerPhone;
	private List<String> workerSkills;
	private Long workerCompletedJobsCount;
	private boolean customerContactSharingConsent;
	private boolean contactSharingAvailable;

	// Customer service address snapshots
	private String addressLabel;
	private String addressLine;
	private String landmark;
	private String locality;
	private String city;
	private String state;
	private String pincode;

	public CustomerBookingResponse(Long bookingId, Long customerProfileId, Long workerProfileId, Long categoryId,
			String categoryName, Long specialisationId, String specialisationName,
			LocalDateTime appointmentStartDateTime, LocalDateTime appointmentEndDateTime, String problemDescription,
			BookingStatus bookingStatus, BigDecimal roundTripDistanceKm, BigDecimal baseInspectionFee,
			BigDecimal travelChargePerKm, BigDecimal travelCharge, BigDecimal rawInspectionFee,
			BigDecimal minimumInspectionFee, BigDecimal maximumInspectionFee, BigDecimal inspectionFee,
			String currencyCode, Boolean inspectionFeeAccepted, LocalDateTime inspectionFeeAcceptedAt,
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
		this.roundTripDistanceKm = roundTripDistanceKm;
		this.baseInspectionFee = baseInspectionFee;
		this.travelChargePerKm = travelChargePerKm;
		this.travelCharge = travelCharge;
		this.rawInspectionFee = rawInspectionFee;
		this.minimumInspectionFee = minimumInspectionFee;
		this.maximumInspectionFee = maximumInspectionFee;
		this.inspectionFee = inspectionFee;
		this.currencyCode = currencyCode;
		this.inspectionFeeAccepted = inspectionFeeAccepted;
		this.inspectionFeeAcceptedAt = inspectionFeeAcceptedAt;
		this.createdAt = createdAt;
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

	public Long getCategoryId() {
		return categoryId;
	}

	public String getCategoryName() {
		return categoryName;
	}

	public Long getSpecialisationId() {
		return specialisationId;
	}

	public String getSpecialisationName() {
		return specialisationName;
	}

	public LocalDateTime getAppointmentStartDateTime() {
		return appointmentStartDateTime;
	}

	public LocalDateTime getAppointmentEndDateTime() {
		return appointmentEndDateTime;
	}

	public String getProblemDescription() {
		return problemDescription;
	}

	public BookingStatus getBookingStatus() {
		return bookingStatus;
	}

	public BigDecimal getRoundTripDistanceKm() {
		return roundTripDistanceKm;
	}

	public BigDecimal getBaseInspectionFee() {
		return baseInspectionFee;
	}

	public BigDecimal getTravelChargePerKm() {
		return travelChargePerKm;
	}

	public BigDecimal getTravelCharge() {
		return travelCharge;
	}

	public BigDecimal getRawInspectionFee() {
		return rawInspectionFee;
	}

	public BigDecimal getMinimumInspectionFee() {
		return minimumInspectionFee;
	}

	public BigDecimal getMaximumInspectionFee() {
		return maximumInspectionFee;
	}

	public BigDecimal getInspectionFee() {
		return inspectionFee;
	}

	public String getCurrencyCode() {
		return currencyCode;
	}

	public Boolean getInspectionFeeAccepted() {
		return inspectionFeeAccepted;
	}

	public LocalDateTime getInspectionFeeAcceptedAt() {
		return inspectionFeeAcceptedAt;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public String getCancellationReason() {
		return cancellationReason;
	}

	public void setCancellationReason(String cancellationReason) {
		this.cancellationReason = cancellationReason;
	}

	public LocalDateTime getProposedAppointmentStartDateTime() {
		return proposedAppointmentStartDateTime;
	}

	public void setProposedAppointmentStartDateTime(LocalDateTime proposedAppointmentStartDateTime) {
		this.proposedAppointmentStartDateTime = proposedAppointmentStartDateTime;
	}

	public LocalDateTime getProposedAppointmentEndDateTime() {
		return proposedAppointmentEndDateTime;
	}

	public void setProposedAppointmentEndDateTime(LocalDateTime proposedAppointmentEndDateTime) {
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

	// --------------------------------------------------
	// PROFESSIONAL DISPLAY INFORMATION
	// --------------------------------------------------

	public String getWorkerName() {
		return workerName;
	}

	public void setWorkerName(String workerName) {
		this.workerName = workerName;
	}

	public String getWorkerProfession() {
		return workerProfession;
	}

	public void setWorkerProfession(String workerProfession) {
		this.workerProfession = workerProfession;
	}

	public String getWorkerSpecialization() {
		return workerSpecialization;
	}

	public void setWorkerSpecialization(String workerSpecialization) {
		this.workerSpecialization = workerSpecialization;
	}

	public Integer getWorkerExperienceYears() {
		return workerExperienceYears;
	}

	public void setWorkerExperienceYears(Integer workerExperienceYears) {
		this.workerExperienceYears = workerExperienceYears;
	}

	public String getWorkerProfilePhoto() {
		return workerProfilePhoto;
	}

	public void setWorkerProfilePhoto(String workerProfilePhoto) {
		this.workerProfilePhoto = workerProfilePhoto;
	}

	public String getWorkerPhone() {
		return workerPhone;
	}

	public void setWorkerPhone(String workerPhone) {
		this.workerPhone = workerPhone;
	}

	public List<String> getWorkerSkills() {
		return workerSkills;
	}

	public void setWorkerSkills(List<String> workerSkills) {
		this.workerSkills = workerSkills;
	}

	public Long getWorkerCompletedJobsCount() {
		return workerCompletedJobsCount;
	}

	public void setWorkerCompletedJobsCount(Long workerCompletedJobsCount) {
		this.workerCompletedJobsCount = workerCompletedJobsCount;
	}

	public boolean isCustomerContactSharingConsent() {
		return customerContactSharingConsent;
	}

	public void setCustomerContactSharingConsent(
			boolean customerContactSharingConsent) {
		this.customerContactSharingConsent = customerContactSharingConsent;
	}

	public boolean isContactSharingAvailable() {
		return contactSharingAvailable;
	}

	public void setContactSharingAvailable(boolean contactSharingAvailable) {
		this.contactSharingAvailable = contactSharingAvailable;
	}

	public String getWorkerCity() {
		return workerCity;
	}

	public void setWorkerCity(String workerCity) {
		this.workerCity = workerCity;
	}

	public String getWorkerLocality() {
		return workerLocality;
	}

	public void setWorkerLocality(String workerLocality) {
		this.workerLocality = workerLocality;
	}

	public String getWorkerIdentityVerificationStatus() {
		return workerIdentityVerificationStatus;
	}

	public void setWorkerIdentityVerificationStatus(
			String workerIdentityVerificationStatus) {
		this.workerIdentityVerificationStatus =
				workerIdentityVerificationStatus;
	}

	public String getWorkerSkillVerificationStatus() {
		return workerSkillVerificationStatus;
	}

	public void setWorkerSkillVerificationStatus(
			String workerSkillVerificationStatus) {
		this.workerSkillVerificationStatus =
				workerSkillVerificationStatus;
	}

	public String getEffectiveServiceStatus() {
		return effectiveServiceStatus;
	}

	public void setEffectiveServiceStatus(String effectiveServiceStatus) {
		this.effectiveServiceStatus = effectiveServiceStatus;
	}

	public Boolean getAppointmentManagementOpen() {
		return appointmentManagementOpen;
	}

	public void setAppointmentManagementOpen(Boolean appointmentManagementOpen) {
		this.appointmentManagementOpen = appointmentManagementOpen;
	}

	// --------------------------------------------------
	// CUSTOMER SERVICE ADDRESS SNAPSHOTS
	// --------------------------------------------------

	public String getAddressLabel() {
		return addressLabel;
	}

	public void setAddressLabel(String addressLabel) {
		this.addressLabel = addressLabel;
	}

	public String getAddressLine() {
		return addressLine;
	}

	public void setAddressLine(String addressLine) {
		this.addressLine = addressLine;
	}

	public String getLandmark() {
		return landmark;
	}

	public void setLandmark(String landmark) {
		this.landmark = landmark;
	}

	public String getLocality() {
		return locality;
	}

	public void setLocality(String locality) {
		this.locality = locality;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}

	public String getPincode() {
		return pincode;
	}

	public void setPincode(String pincode) {
		this.pincode = pincode;
	}
}
