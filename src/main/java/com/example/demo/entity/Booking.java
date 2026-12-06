
package com.example.demo.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.*;

@Entity
@Table(
    name = "bookings",
    indexes = {
        @Index(name = "idx_booking_customer", columnList = "customer_profile_id"),
        @Index(name = "idx_booking_worker", columnList = "worker_profile_id"),
        @Index(name = "idx_booking_status", columnList = "booking_status"),
        @Index(name = "idx_booking_appointment", columnList = "appointment_start")
    }
)
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long bookingId;

    // Customer who creates the booking
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_profile_id", nullable = false)
    private CustomerProfile customerProfile;

    // Worker selected by the customer
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "worker_profile_id", nullable = false)
    private WorkerProfile workerProfile;

    // Original customer address reference.
    // Snapshot fields below preserve the address independently.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_address_id")
    private CustomerAddress customerAddress;

    // Selected service category
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private ServiceCategory serviceCategory;

    // Selected service specialisation
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "specialisation_id")
    private ServiceSpecialisation serviceSpecialisation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "opportunity_id", unique = true)
    private Opportunity opportunity;

    // Preserve service names at booking creation time
    @Column(name = "category_name_snapshot", nullable = false, length = 150)
    private String categoryNameSnapshot;

    @Column(name = "specialisation_name_snapshot", nullable = false, length = 150)
    private String specialisationNameSnapshot;

    // Appointment details
    @Column(name = "appointment_start", nullable = false)
    private LocalDateTime appointmentStartDateTime;

    @Column(name = "appointment_end", nullable = false)
    private LocalDateTime appointmentEndDateTime;

    // Customer's problem description
    @Column(name = "problem_description", nullable = false, length = 2000)
    private String problemDescription;

    // Customer service address snapshot
    @Column(name = "address_label_snapshot", length = 100)
    private String addressLabelSnapshot;

    @Column(name = "address_line_snapshot", nullable = false, length = 255)
    private String addressLineSnapshot;

    @Column(name = "landmark_snapshot", length = 255)
    private String landmarkSnapshot;

    @Column(name = "locality_snapshot", nullable = false, length = 150)
    private String localitySnapshot;

    @Column(name = "city_snapshot", nullable = false, length = 100)
    private String citySnapshot;

    @Column(name = "state_snapshot", nullable = false, length = 100)
    private String stateSnapshot;

    @Column(name = "pincode_snapshot", nullable = false, length = 6)
    private String pincodeSnapshot;

    @Column(name = "latitude_snapshot")
    private Double latitudeSnapshot;

    @Column(name = "longitude_snapshot")
    private Double longitudeSnapshot;

    // Historical inspection fee calculation snapshot
    @Column(name = "round_trip_distance_km", precision = 10, scale = 3)
    private BigDecimal roundTripDistanceKm;

    @Column(name = "base_inspection_fee", precision = 10, scale = 2)
    private BigDecimal baseInspectionFee;

    @Column(name = "travel_charge_per_km", precision = 10, scale = 2)
    private BigDecimal travelChargePerKm;

    @Column(name = "travel_charge", precision = 10, scale = 2)
    private BigDecimal travelCharge;

    @Column(name = "raw_inspection_fee", precision = 10, scale = 2)
    private BigDecimal rawInspectionFee;

    @Column(name = "minimum_inspection_fee", precision = 10, scale = 2)
    private BigDecimal minimumInspectionFee;

    @Column(name = "maximum_inspection_fee", precision = 10, scale = 2)
    private BigDecimal maximumInspectionFee;

    @Column(name = "inspection_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal inspectionFee;

    @Column(name = "currency_code", nullable = false, length = 3)
    private String currencyCode = "INR";

    // Customer acceptance of the inspection fee
    @Column(name = "inspection_fee_accepted", nullable = false)
    private Boolean inspectionFeeAccepted = false;

    @Column(name = "inspection_fee_accepted_at")
    private LocalDateTime inspectionFeeAcceptedAt;

    @Column(name = "customer_contact_sharing_consent", nullable = false)
    private boolean customerContactSharingConsent;

    @Column(name = "worker_contact_sharing_consent", nullable = false)
    private boolean workerContactSharingConsent;

    // Booking lifecycle
    @Enumerated(EnumType.STRING)
    @Column(name = "booking_status", nullable = false, length = 30)
    private BookingStatus bookingStatus = BookingStatus.REQUESTED;

    // Optional rejection/cancellation reason
    @Column(name = "worker_response_reason", length = 1000)
    private String workerResponseReason;

    @Column(name = "cancellation_reason", length = 1000)
    private String cancellationReason;

    // Timestamps
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // Constructors
    public Booking() {
    }

    // Getters and setters

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public CustomerProfile getCustomerProfile() {
        return customerProfile;
    }

    public void setCustomerProfile(CustomerProfile customerProfile) {
        this.customerProfile = customerProfile;
    }

    public WorkerProfile getWorkerProfile() {
        return workerProfile;
    }

    public void setWorkerProfile(WorkerProfile workerProfile) {
        this.workerProfile = workerProfile;
    }

    public CustomerAddress getCustomerAddress() {
        return customerAddress;
    }

    public void setCustomerAddress(CustomerAddress customerAddress) {
        this.customerAddress = customerAddress;
    }

    public ServiceCategory getServiceCategory() {
        return serviceCategory;
    }

    public void setServiceCategory(ServiceCategory serviceCategory) {
        this.serviceCategory = serviceCategory;
    }

    public ServiceSpecialisation getServiceSpecialisation() {
        return serviceSpecialisation;
    }

    public void setServiceSpecialisation(ServiceSpecialisation serviceSpecialisation) {
        this.serviceSpecialisation = serviceSpecialisation;
    }

    public Opportunity getOpportunity() {
        return opportunity;
    }

    public void setOpportunity(Opportunity opportunity) {
        this.opportunity = opportunity;
    }

    public String getCategoryNameSnapshot() {
        return categoryNameSnapshot;
    }

    public void setCategoryNameSnapshot(String categoryNameSnapshot) {
        this.categoryNameSnapshot = categoryNameSnapshot;
    }

    public String getSpecialisationNameSnapshot() {
        return specialisationNameSnapshot;
    }

    public void setSpecialisationNameSnapshot(String specialisationNameSnapshot) {
        this.specialisationNameSnapshot = specialisationNameSnapshot;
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

    public String getAddressLabelSnapshot() {
        return addressLabelSnapshot;
    }

    public void setAddressLabelSnapshot(String addressLabelSnapshot) {
        this.addressLabelSnapshot = addressLabelSnapshot;
    }

    public String getAddressLineSnapshot() {
        return addressLineSnapshot;
    }

    public void setAddressLineSnapshot(String addressLineSnapshot) {
        this.addressLineSnapshot = addressLineSnapshot;
    }

    public String getLandmarkSnapshot() {
        return landmarkSnapshot;
    }

    public void setLandmarkSnapshot(String landmarkSnapshot) {
        this.landmarkSnapshot = landmarkSnapshot;
    }

    public String getLocalitySnapshot() {
        return localitySnapshot;
    }

    public void setLocalitySnapshot(String localitySnapshot) {
        this.localitySnapshot = localitySnapshot;
    }

    public String getCitySnapshot() {
        return citySnapshot;
    }

    public void setCitySnapshot(String citySnapshot) {
        this.citySnapshot = citySnapshot;
    }

    public String getStateSnapshot() {
        return stateSnapshot;
    }

    public void setStateSnapshot(String stateSnapshot) {
        this.stateSnapshot = stateSnapshot;
    }

    public String getPincodeSnapshot() {
        return pincodeSnapshot;
    }

    public void setPincodeSnapshot(String pincodeSnapshot) {
        this.pincodeSnapshot = pincodeSnapshot;
    }

    public Double getLatitudeSnapshot() {
        return latitudeSnapshot;
    }

    public void setLatitudeSnapshot(Double latitudeSnapshot) {
        this.latitudeSnapshot = latitudeSnapshot;
    }

    public Double getLongitudeSnapshot() {
        return longitudeSnapshot;
    }

    public void setLongitudeSnapshot(Double longitudeSnapshot) {
        this.longitudeSnapshot = longitudeSnapshot;
    }

    public BigDecimal getRoundTripDistanceKm() {
        return roundTripDistanceKm;
    }

    public void setRoundTripDistanceKm(BigDecimal roundTripDistanceKm) {
        this.roundTripDistanceKm = roundTripDistanceKm;
    }

    public BigDecimal getBaseInspectionFee() {
        return baseInspectionFee;
    }

    public void setBaseInspectionFee(BigDecimal baseInspectionFee) {
        this.baseInspectionFee = baseInspectionFee;
    }

    public BigDecimal getTravelChargePerKm() {
        return travelChargePerKm;
    }

    public void setTravelChargePerKm(BigDecimal travelChargePerKm) {
        this.travelChargePerKm = travelChargePerKm;
    }

    public BigDecimal getTravelCharge() {
        return travelCharge;
    }

    public void setTravelCharge(BigDecimal travelCharge) {
        this.travelCharge = travelCharge;
    }

    public BigDecimal getRawInspectionFee() {
        return rawInspectionFee;
    }

    public void setRawInspectionFee(BigDecimal rawInspectionFee) {
        this.rawInspectionFee = rawInspectionFee;
    }

    public BigDecimal getMinimumInspectionFee() {
        return minimumInspectionFee;
    }

    public void setMinimumInspectionFee(BigDecimal minimumInspectionFee) {
        this.minimumInspectionFee = minimumInspectionFee;
    }

    public BigDecimal getMaximumInspectionFee() {
        return maximumInspectionFee;
    }

    public void setMaximumInspectionFee(BigDecimal maximumInspectionFee) {
        this.maximumInspectionFee = maximumInspectionFee;
    }

    public BigDecimal getInspectionFee() {
        return inspectionFee;
    }

    public void setInspectionFee(BigDecimal inspectionFee) {
        this.inspectionFee = inspectionFee;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public Boolean getInspectionFeeAccepted() {
        return inspectionFeeAccepted;
    }

    public void setInspectionFeeAccepted(Boolean inspectionFeeAccepted) {
        this.inspectionFeeAccepted = inspectionFeeAccepted;
    }

    public LocalDateTime getInspectionFeeAcceptedAt() {
        return inspectionFeeAcceptedAt;
    }

    public void setInspectionFeeAcceptedAt(LocalDateTime inspectionFeeAcceptedAt) {
        this.inspectionFeeAcceptedAt = inspectionFeeAcceptedAt;
    }

    public boolean isCustomerContactSharingConsent() {
        return customerContactSharingConsent;
    }

    public void setCustomerContactSharingConsent(
            boolean customerContactSharingConsent) {
        this.customerContactSharingConsent = customerContactSharingConsent;
    }

    public boolean isWorkerContactSharingConsent() {
        return workerContactSharingConsent;
    }

    public void setWorkerContactSharingConsent(
            boolean workerContactSharingConsent) {
        this.workerContactSharingConsent = workerContactSharingConsent;
    }

    public BookingStatus getBookingStatus() {
        return bookingStatus;
    }

    public void setBookingStatus(BookingStatus bookingStatus) {
        this.bookingStatus = bookingStatus;
    }

    public String getWorkerResponseReason() {
        return workerResponseReason;
    }

    public void setWorkerResponseReason(String workerResponseReason) {
        this.workerResponseReason = workerResponseReason;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public void setCancellationReason(String cancellationReason) {
        this.cancellationReason = cancellationReason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
 // Rescheduling details

    @Column(name = "proposed_appointment_start")
    private LocalDateTime proposedAppointmentStartDateTime;

    @Column(name = "proposed_appointment_end")
    private LocalDateTime proposedAppointmentEndDateTime;

    @Column(name = "reschedule_requested_by", length = 20)
    private String rescheduleRequestedBy;

    @Column(name = "reschedule_reason", length = 1000)
    private String rescheduleReason;

    @Enumerated(EnumType.STRING)
    @Column(name = "reschedule_status", length = 20)
    private RescheduleStatus rescheduleStatus;
    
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
