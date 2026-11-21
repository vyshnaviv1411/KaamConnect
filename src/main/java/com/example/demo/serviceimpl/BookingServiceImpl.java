package com.example.demo.serviceimpl;
import com.example.demo.service.WorkerTravelEligibilityService;
import com.example.demo.service.BookingExpiryService;
import java.math.RoundingMode;
import com.example.demo.dto.BookingRescheduleRequest;
import com.example.demo.dto.BookingRescheduleDecisionRequest;
import com.example.demo.entity.RescheduleStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import com.example.demo.dto.WorkerBookingCancellationRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.example.demo.dto.WorkerBookingResponse;
import com.example.demo.dto.WorkerBookingRejectionRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.CustomerBookingRequest;
import com.example.demo.dto.CustomerBookingResponse;
import com.example.demo.dto.InspectionFeeCalculationResponse;

import com.example.demo.entity.AccountStatus;
import com.example.demo.entity.Booking;
import com.example.demo.entity.BookingStatus;
import com.example.demo.entity.CustomerAddress;
import com.example.demo.entity.CustomerProfile;
import com.example.demo.entity.Role;
import com.example.demo.entity.ServiceCategory;
import com.example.demo.entity.ServiceSpecialisation;
import com.example.demo.entity.User;
import com.example.demo.entity.WorkerAvailabilitySettings;
import com.example.demo.entity.WorkerProfile;
import com.example.demo.entity.WorkerServiceArea;
import com.example.demo.entity.WorkerServiceMapping;
import com.example.demo.entity.WorkerTravelOrigin;

import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.ResourceNotFoundException;

import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.CustomerProfileRepository;
import com.example.demo.repository.ServiceSpecialisationRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WorkerAvailabilitySettingsRepository;
import com.example.demo.repository.WorkerProfileRepository;
import com.example.demo.repository.WorkerServiceAreaRepository;
import com.example.demo.repository.WorkerServiceMappingRepository;
import com.example.demo.repository.WorkerTravelOriginRepository;

import com.example.demo.service.BookingService;
import com.example.demo.service.InspectionFeeCalculationService;
import com.example.demo.service.RoadDistanceService;
import com.example.demo.dto.CustomerInspectionFeeQuoteRequest;
import com.example.demo.dto.CustomerInspectionFeeQuoteResponse;

import com.example.demo.dto.CustomerBookingCancellationRequest;
import com.example.demo.dto.WorkerDailySlotsResponse;
import com.example.demo.service.WorkerService;
@Service
@Transactional
public class BookingServiceImpl implements BookingService {

	private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Kolkata");

	private final BookingRepository bookingRepository;
	private final UserRepository userRepository;
	private final CustomerProfileRepository customerProfileRepository;
	private final WorkerProfileRepository workerProfileRepository;
	private final ServiceSpecialisationRepository serviceSpecialisationRepository;
	private final WorkerServiceMappingRepository workerServiceMappingRepository;
	private final WorkerServiceAreaRepository workerServiceAreaRepository;
	private final WorkerAvailabilitySettingsRepository availabilitySettingsRepository;
	private final WorkerTravelOriginRepository workerTravelOriginRepository;
	private final RoadDistanceService roadDistanceService;
	private final InspectionFeeCalculationService inspectionFeeCalculationService;
	private final WorkerTravelEligibilityService travelEligibilityService;
	private final BookingExpiryService bookingExpiryService;
	
	public BookingServiceImpl(BookingRepository bookingRepository, UserRepository userRepository,
			CustomerProfileRepository customerProfileRepository, WorkerProfileRepository workerProfileRepository,
			ServiceSpecialisationRepository serviceSpecialisationRepository,
			WorkerServiceMappingRepository workerServiceMappingRepository,
			WorkerServiceAreaRepository workerServiceAreaRepository,
			WorkerAvailabilitySettingsRepository availabilitySettingsRepository,
			WorkerTravelOriginRepository workerTravelOriginRepository, RoadDistanceService roadDistanceService,
			InspectionFeeCalculationService inspectionFeeCalculationService,WorkerTravelEligibilityService travelEligibilityService,
			BookingExpiryService bookingExpiryService) {

		this.bookingRepository = bookingRepository;
		this.userRepository = userRepository;
		this.customerProfileRepository = customerProfileRepository;
		this.workerProfileRepository = workerProfileRepository;
		this.serviceSpecialisationRepository = serviceSpecialisationRepository;
		this.workerServiceMappingRepository = workerServiceMappingRepository;
		this.workerServiceAreaRepository = workerServiceAreaRepository;
		this.availabilitySettingsRepository = availabilitySettingsRepository;
		this.workerTravelOriginRepository = workerTravelOriginRepository;
		this.roadDistanceService = roadDistanceService;
		this.inspectionFeeCalculationService = inspectionFeeCalculationService;
		this.travelEligibilityService = travelEligibilityService;
		this.bookingExpiryService = bookingExpiryService;
	}

	@Override
	public CustomerBookingResponse createCustomerBooking(Long userId, CustomerBookingRequest request) {

		// 1. Validate appointment details.
		validateAppointment(request);

		// 2. Validate authenticated customer account.
		User customerUser = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Customer account not found"));

		if (customerUser.getRole() != Role.CUSTOMER || customerUser.getAccountStatus() != AccountStatus.ACTIVE) {
			throw new BadRequestException("Only active customer accounts can create bookings");
		}

		// 3. Retrieve customer profile.
		CustomerProfile customerProfile = customerProfileRepository.findByUserUserId(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));

		// 4. Retrieve selected service address.
		CustomerAddress customerAddress = customerProfile.getSelectedServiceAddress();

		if (customerAddress == null) {
			throw new BadRequestException("Please select a service address before booking");
		}

		// 5. Validate customer coordinates.
		if (customerAddress.getLatitude() == null || customerAddress.getLongitude() == null) {
			throw new BadRequestException("Your selected service address must have valid coordinates");
		}

		// 6. Retrieve worker.
		WorkerProfile workerProfile = workerProfileRepository.findById(request.getWorkerProfileId())
				.orElseThrow(() -> new ResourceNotFoundException("Worker profile not found"));

		validateWorker(workerProfile);

		// 7. Retrieve service specialisation.
		ServiceSpecialisation specialisation = serviceSpecialisationRepository.findById(request.getSpecialisationId())
				.orElseThrow(() -> new ResourceNotFoundException("Service specialisation not found"));

		ServiceCategory category = specialisation.getCategory();

		if (!Boolean.TRUE.equals(specialisation.getActive()) || category == null
				|| !Boolean.TRUE.equals(category.getActive())) {
			throw new BadRequestException("This service specialisation is currently unavailable");
		}

		// 8. Verify worker service mapping.
		WorkerServiceMapping mapping = workerServiceMappingRepository
				.findByWorkerProfile_WorkerProfileIdAndSpecialisation_SpecialisationId(
						workerProfile.getWorkerProfileId(), specialisation.getSpecialisationId())
				.orElseThrow(() -> new BadRequestException("This worker does not provide the selected service"));

		if (!Boolean.TRUE.equals(mapping.getActive())) {
			throw new BadRequestException("This worker's selected service is currently inactive");
		}

		// 9. Verify worker service area.
		validateWorkerServiceArea(workerProfile.getWorkerProfileId(), customerAddress);

		// 10. Check overall worker availability.
		WorkerAvailabilitySettings availabilitySettings = availabilitySettingsRepository
				.findByWorkerProfile_WorkerProfileId(workerProfile.getWorkerProfileId()).orElse(null);

		if (availabilitySettings != null && !Boolean.TRUE.equals(availabilitySettings.getAvailableForWork())) {
			throw new BadRequestException("This worker is currently unavailable for work");
		}
		// 11. Calculate one-way OSRM distance and validate eligibility.
		BigDecimal oneWayDistanceKm =
		        travelEligibilityService.requireEligibleDistanceKm(
		                workerProfile.getWorkerProfileId(),
		                customerAddress);

		// 12. Calculate round-trip road distance for inspection fee.
		BigDecimal roundTripDistanceKm =
		        oneWayDistanceKm
		                .multiply(BigDecimal.valueOf(2))
		                .setScale(3, RoundingMode.HALF_UP);
		
		// 13. Calculate category-specific inspection fee.
		InspectionFeeCalculationResponse fee = inspectionFeeCalculationService
				.calculateInspectionFeeBreakdown(roundTripDistanceKm, category.getCategoryId());

		BigDecimal calculatedFee = fee.getFinalInspectionFee();

		// DEBUG: Temporary diagnostic output.
		System.out.println();
		System.out.println("========== BOOKING FEE DEBUG ==========");
		System.out.println("Customer User ID: " + userId);
		System.out.println("Worker Profile ID: " + workerProfile.getWorkerProfileId());
		System.out.println("Specialisation ID: " + specialisation.getSpecialisationId());
		System.out.println("Category ID: " + category.getCategoryId());
		System.out.println("Round Trip Distance: " + roundTripDistanceKm);
		System.out.println("Base Inspection Fee: " + fee.getBaseInspectionFee());
		System.out.println("Travel Charge Per KM: " + fee.getTravelChargePerKm());
		System.out.println("Travel Charge: " + fee.getTravelCharge());
		System.out.println("Raw Inspection Fee: " + fee.getRawInspectionFee());
		System.out.println("Final Calculated Fee: " + calculatedFee);
		System.out.println("Customer Accepted Fee: " + request.getAcceptedInspectionFee());
		System.out.println("=======================================");
		System.out.println();

		// 14. Customer must explicitly accept the inspection fee.
		if (!Boolean.TRUE.equals(request.getInspectionFeeAccepted())) {
			throw new BadRequestException("You must accept the inspection fee before confirming the booking");
		}

		if (request.getAcceptedInspectionFee() == null
				|| request.getAcceptedInspectionFee().compareTo(calculatedFee) != 0) {
			throw new BadRequestException(
					"The accepted inspection fee does not match the current calculated fee. Please review the updated fee");
		}

		// 15. Check overlapping worker bookings.
		boolean hasOverlappingBooking = bookingRepository
				.existsByWorkerProfile_WorkerProfileIdAndBookingStatusInAndAppointmentStartDateTimeLessThanAndAppointmentEndDateTimeGreaterThan(
						workerProfile.getWorkerProfileId(), List.of(BookingStatus.REQUESTED, BookingStatus.ACCEPTED),
						request.getAppointmentEndDateTime(), request.getAppointmentStartDateTime());

		if (hasOverlappingBooking) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"Worker already has a booking during the requested time slot.");
		}

		// 16. Create booking.
		Booking booking = new Booking();

		booking.setCustomerProfile(customerProfile);
		booking.setWorkerProfile(workerProfile);
		booking.setCustomerAddress(customerAddress);

		booking.setServiceCategory(category);
		booking.setServiceSpecialisation(specialisation);

		// Preserve service names.
		booking.setCategoryNameSnapshot(category.getCategoryName());
		booking.setSpecialisationNameSnapshot(specialisation.getSpecialisationName());

		// Appointment information.
		booking.setAppointmentStartDateTime(request.getAppointmentStartDateTime());
		booking.setAppointmentEndDateTime(request.getAppointmentEndDateTime());
		String problemDescription = request.getProblemDescription();

		booking.setProblemDescription(
		        problemDescription == null
		                ? ""
		                : problemDescription.trim()
		);

		// Preserve customer address details.
		booking.setAddressLabelSnapshot(customerAddress.getAddressLabel());
		booking.setAddressLineSnapshot(customerAddress.getAddressLine());
		booking.setLandmarkSnapshot(customerAddress.getLandmark());
		booking.setLocalitySnapshot(customerAddress.getLocality());
		booking.setCitySnapshot(customerAddress.getCity());
		booking.setStateSnapshot(customerAddress.getState());
		booking.setPincodeSnapshot(customerAddress.getPincode());

		booking.setLatitudeSnapshot(customerAddress.getLatitude());
		booking.setLongitudeSnapshot(customerAddress.getLongitude());

		// Preserve inspection fee calculation.
		booking.setRoundTripDistanceKm(fee.getRoundTripDistanceKm());
		booking.setBaseInspectionFee(fee.getBaseInspectionFee());
		booking.setTravelChargePerKm(fee.getTravelChargePerKm());
		booking.setTravelCharge(fee.getTravelCharge());
		booking.setRawInspectionFee(fee.getRawInspectionFee());
		booking.setMinimumInspectionFee(fee.getMinimumInspectionFee());
		booking.setMaximumInspectionFee(fee.getMaximumInspectionFee());
		booking.setInspectionFee(calculatedFee);
		booking.setCurrencyCode(fee.getCurrencyCode());

		// Record fee acceptance.
		booking.setInspectionFeeAccepted(true);
		booking.setInspectionFeeAcceptedAt(LocalDateTime.now(BUSINESS_ZONE));

		// Initial booking status.
		booking.setBookingStatus(BookingStatus.REQUESTED);

		// 17. Save booking.
		Booking savedBooking = bookingRepository.saveAndFlush(booking);

		// 18. Return response.
		return convertToResponse(savedBooking);
	}

	@Override
	public CustomerInspectionFeeQuoteResponse getCustomerInspectionFeeQuote(Long userId,
			CustomerInspectionFeeQuoteRequest request) {

		// 1. Validate request.
		if (request == null || request.getWorkerProfileId() == null || request.getSpecialisationId() == null) {
			throw new BadRequestException("Worker and service specialisation are required");
		}

		// 2. Validate customer account.
		User customerUser = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Customer account not found"));

		if (customerUser.getRole() != Role.CUSTOMER || customerUser.getAccountStatus() != AccountStatus.ACTIVE) {
			throw new BadRequestException("Only active customer accounts can request inspection fee quotes");
		}

		// 3. Retrieve customer profile.
		CustomerProfile customerProfile = customerProfileRepository.findByUserUserId(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));

		// 4. Retrieve selected service address.
		CustomerAddress customerAddress = customerProfile.getSelectedServiceAddress();

		if (customerAddress == null) {
			throw new BadRequestException("Please select a service address before requesting a quote");
		}

		if (customerAddress.getLatitude() == null || customerAddress.getLongitude() == null) {
			throw new BadRequestException("Your selected service address must have valid coordinates");
		}

		// 5. Retrieve worker.
		WorkerProfile workerProfile = workerProfileRepository.findById(request.getWorkerProfileId())
				.orElseThrow(() -> new ResourceNotFoundException("Worker profile not found"));

		// Reuse existing worker eligibility validation.
		validateWorker(workerProfile);

		// 6. Retrieve service specialisation.
		ServiceSpecialisation specialisation = serviceSpecialisationRepository.findById(request.getSpecialisationId())
				.orElseThrow(() -> new ResourceNotFoundException("Service specialisation not found"));

		ServiceCategory category = specialisation.getCategory();

		if (!Boolean.TRUE.equals(specialisation.getActive()) || category == null
				|| !Boolean.TRUE.equals(category.getActive())) {
			throw new BadRequestException("This service specialisation is currently unavailable");
		}

		// 7. Verify worker provides the selected service.
		WorkerServiceMapping mapping = workerServiceMappingRepository
				.findByWorkerProfile_WorkerProfileIdAndSpecialisation_SpecialisationId(
						workerProfile.getWorkerProfileId(), specialisation.getSpecialisationId())
				.orElseThrow(() -> new BadRequestException("This worker does not provide the selected service"));

		if (!Boolean.TRUE.equals(mapping.getActive())) {
			throw new BadRequestException("This worker's selected service is currently inactive");
		}

		// 8. Verify worker serves the customer's locality.
		validateWorkerServiceArea(workerProfile.getWorkerProfileId(), customerAddress);

		// 9. Check overall worker availability.
		WorkerAvailabilitySettings availabilitySettings = availabilitySettingsRepository
				.findByWorkerProfile_WorkerProfileId(workerProfile.getWorkerProfileId()).orElse(null);

		if (availabilitySettings != null && !Boolean.TRUE.equals(availabilitySettings.getAvailableForWork())) {
			throw new BadRequestException("This worker is currently unavailable for work");
		}

		// 10. Calculate one-way OSRM distance and validate eligibility.
		BigDecimal oneWayDistanceKm =
		        travelEligibilityService.requireEligibleDistanceKm(
		                workerProfile.getWorkerProfileId(),
		                customerAddress);

		// 11. Calculate round-trip road distance.
		BigDecimal roundTripDistanceKm =
		        oneWayDistanceKm
		                .multiply(BigDecimal.valueOf(2))
		                .setScale(3, RoundingMode.HALF_UP);

		// 12. Calculate category-specific inspection fee.
		InspectionFeeCalculationResponse fee = inspectionFeeCalculationService
				.calculateInspectionFeeBreakdown(roundTripDistanceKm, category.getCategoryId());

		// 13. Return quotation.
		return new CustomerInspectionFeeQuoteResponse(workerProfile.getWorkerProfileId(),
				specialisation.getSpecialisationId(), specialisation.getSpecialisationName(), category.getCategoryId(),
				category.getCategoryName(), fee);
	}
	
	// --------------------------------------------------
	// CUSTOMER BOOKING MANAGEMENT
	// --------------------------------------------------

	// 1. GET PAGINATED CUSTOMER BOOKING HISTORY

	@Override
	@Transactional
	public Page<CustomerBookingResponse> getCustomerBookings(Long userId, int page, int size) {

		
		bookingExpiryService.expireOverdueRequestedBookings();
		// Validate pagination inputs.
		if (page < 0) {
			throw new BadRequestException("Page number cannot be negative");
		}

		if (size < 1 || size > 50) {
			throw new BadRequestException("Page size must be between 1 and 50");
		}

		// Verify customer account.
		User customerUser = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Customer account not found"));

		if (customerUser.getRole() != Role.CUSTOMER || customerUser.getAccountStatus() != AccountStatus.ACTIVE) {
			throw new BadRequestException("Only active customer accounts can access bookings");
		}

		// Retrieve customer profile.
		CustomerProfile customerProfile = customerProfileRepository.findByUserUserId(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));

		// Newest bookings appear first.
		Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

		Page<Booking> bookings = bookingRepository
				.findByCustomerProfile_ProfileIdOrderByCreatedAtDesc(customerProfile.getProfileId(), pageable);

		return bookings.map(this::convertToResponse);
	}

	// 2. GET INDIVIDUAL CUSTOMER BOOKING

	@Override
	@Transactional
	public CustomerBookingResponse getCustomerBookingById(Long userId, Long bookingId) {

		bookingExpiryService.expireOverdueRequestedBookings();
		if (bookingId == null || bookingId <= 0) {
			throw new BadRequestException("Invalid booking ID");
		}

		// Verify customer profile.
		CustomerProfile customerProfile = customerProfileRepository.findByUserUserId(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));

		// Find booking only if it belongs to this customer.
		Booking booking = bookingRepository
				.findByBookingIdAndCustomerProfile_ProfileId(bookingId, customerProfile.getProfileId())
				.orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

		return convertToResponse(booking);
	}

	// 3. CANCEL CUSTOMER BOOKING

	@Override
	public CustomerBookingResponse cancelCustomerBooking(Long userId, Long bookingId,
			CustomerBookingCancellationRequest request) {

		if (bookingId == null || bookingId <= 0) {
			throw new BadRequestException("Invalid booking ID");
		}

		if (request == null || request.getCancellationReason() == null || request.getCancellationReason().isBlank()) {
			throw new BadRequestException("Cancellation reason is required");
		}

		String cancellationReason = request.getCancellationReason().trim();

		if (cancellationReason.length() > 1000) {
			throw new BadRequestException("Cancellation reason cannot exceed 1000 characters");
		}

		// Verify customer profile.
		CustomerProfile customerProfile = customerProfileRepository.findByUserUserId(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));

		// Retrieve booking with ownership validation.
		Booking booking = bookingRepository
				.findByBookingIdAndCustomerProfile_ProfileId(bookingId, customerProfile.getProfileId())
				.orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

		// Only REQUESTED and ACCEPTED bookings can be cancelled.
		if (booking.getBookingStatus() != BookingStatus.REQUESTED
				&& booking.getBookingStatus() != BookingStatus.ACCEPTED) {
			throw new BadRequestException("Only requested or accepted bookings can be cancelled");
		}

		// Cancellation must happen before the appointment begins.
		LocalDateTime now = LocalDateTime.now(BUSINESS_ZONE);

		if (booking.getAppointmentStartDateTime() == null || !booking.getAppointmentStartDateTime().isAfter(now)) {
			throw new BadRequestException("Booking cannot be cancelled after the appointment has started");
		}

		// Update cancellation details.
		booking.setBookingStatus(BookingStatus.CANCELLED);
		booking.setCancellationReason(cancellationReason);

		Booking savedBooking = bookingRepository.saveAndFlush(booking);

		return convertToResponse(savedBooking);
	}

	// 5. WORKER CANCEL / WITHDRAW ACCEPTED BOOKING

	@Override
	public WorkerBookingResponse cancelWorkerBooking(
			Long userId,
			Long bookingId,
			WorkerBookingCancellationRequest request) {

		// 1. Validate booking ID.
		validateBookingId(bookingId);

		// 2. Validate cancellation reason.
		if (request == null
				|| request.getCancellationReason() == null
				|| request.getCancellationReason().isBlank()) {
			throw new BadRequestException("Cancellation reason is required");
		}

		String cancellationReason = request.getCancellationReason().trim();

		if (cancellationReason.length() > 1000) {
			throw new BadRequestException("Cancellation reason cannot exceed 1000 characters");
		}

		// 3. Validate active worker and retrieve profile.
		WorkerProfile workerProfile = getActiveWorkerProfile(userId);

		// 4. Retrieve booking belonging to this worker.
		Booking booking = bookingRepository
				.findByBookingIdAndWorkerProfile_WorkerProfileId(
						bookingId,
						workerProfile.getWorkerProfileId())
				.orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

		// 5. Only ACCEPTED bookings can be cancelled by workers.
		if (booking.getBookingStatus() != BookingStatus.ACCEPTED) {
			throw new BadRequestException("Only accepted bookings can be cancelled by workers");
		}

		// 6. Cancellation must happen before appointment starts.
		LocalDateTime now = LocalDateTime.now(BUSINESS_ZONE);

		if (booking.getAppointmentStartDateTime() == null
				|| !booking.getAppointmentStartDateTime().isAfter(now)) {
			throw new BadRequestException("Booking cannot be cancelled after the appointment has started");
		}

		// 7. Update booking status and reason.
		booking.setBookingStatus(BookingStatus.CANCELLED);
		booking.setCancellationReason(cancellationReason);

		// 8. Save changes.
		Booking savedBooking = bookingRepository.saveAndFlush(booking);

		// 9. Return updated booking.
		return convertToWorkerResponse(savedBooking);
	}

	// --------------------------------------------------
	// WORKER BOOKING MANAGEMENT
	// --------------------------------------------------

	// 1. GET INCOMING BOOKING REQUESTS

	@Override
	@Transactional
	public Page<WorkerBookingResponse> getWorkerBookingRequests(
			Long userId,
			int page,
			int size) {

		bookingExpiryService.expireOverdueRequestedBookings();
		if (page < 0) {
			throw new BadRequestException("Page number cannot be negative");
		}

		if (size < 1 || size > 50) {
			throw new BadRequestException("Page size must be between 1 and 50");
		}

		WorkerProfile workerProfile = getActiveWorkerProfile(userId);

		Pageable pageable = PageRequest.of(
				page,
				size,
				Sort.by(Sort.Direction.DESC, "createdAt"));

		Page<Booking> bookings = bookingRepository
				.findByWorkerProfile_WorkerProfileIdAndBookingStatusOrderByCreatedAtDesc(
						workerProfile.getWorkerProfileId(),
						BookingStatus.REQUESTED,
						pageable);

		return bookings.map(this::convertToWorkerResponse);
	}

	// 2. GET INDIVIDUAL WORKER BOOKING

	@Override
	@Transactional
	public WorkerBookingResponse getWorkerBookingById(
			Long userId,
			Long bookingId) {
		bookingExpiryService.expireOverdueRequestedBookings();
		validateBookingId(bookingId);

		WorkerProfile workerProfile = getActiveWorkerProfile(userId);

		Booking booking = bookingRepository
				.findByBookingIdAndWorkerProfile_WorkerProfileId(
						bookingId,
						workerProfile.getWorkerProfileId())
				.orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

		return convertToWorkerResponse(booking);
	}

	// 3. ACCEPT BOOKING

	@Override
	public WorkerBookingResponse acceptWorkerBooking(
			Long userId,
			Long bookingId) {

		validateBookingId(bookingId);

		WorkerProfile workerProfile = getActiveWorkerProfile(userId);

		Booking booking = bookingRepository
				.findByBookingIdAndWorkerProfile_WorkerProfileId(
						bookingId,
						workerProfile.getWorkerProfileId())
				.orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

		// Only REQUESTED bookings can be accepted.
		if (booking.getBookingStatus() != BookingStatus.REQUESTED) {
		    throw new BadRequestException(
		            "This booking can only be cancelled while awaiting worker acceptance."
		    );
		}

		LocalDateTime now = LocalDateTime.now(BUSINESS_ZONE);

		if (booking.getAppointmentStartDateTime() == null
				|| !booking.getAppointmentStartDateTime().isAfter(now)) {
			throw new BadRequestException(
					"This booking cannot be accepted because its appointment has started or passed");
		}

		// Check overall worker availability.
		WorkerAvailabilitySettings availabilitySettings = availabilitySettingsRepository
				.findByWorkerProfile_WorkerProfileId(workerProfile.getWorkerProfileId())
				.orElse(null);

		if (availabilitySettings != null
				&& !Boolean.TRUE.equals(availabilitySettings.getAvailableForWork())) {
			throw new BadRequestException("You are currently unavailable for work");
		}

		// Recheck overlap, excluding this booking itself.
		boolean hasOverlappingBooking = bookingRepository
				.existsByWorkerProfile_WorkerProfileIdAndBookingStatusInAndAppointmentStartDateTimeLessThanAndAppointmentEndDateTimeGreaterThanAndBookingIdNot(
						workerProfile.getWorkerProfileId(),
						List.of(BookingStatus.REQUESTED, BookingStatus.ACCEPTED),
						booking.getAppointmentEndDateTime(),
						booking.getAppointmentStartDateTime(),
						booking.getBookingId());

		if (hasOverlappingBooking) {
			throw new ResponseStatusException(
					HttpStatus.CONFLICT,
					"You already have another booking during this appointment time");
		}

		// Accept booking.
		booking.setBookingStatus(BookingStatus.ACCEPTED);
		booking.setWorkerResponseReason(null);

		Booking savedBooking = bookingRepository.saveAndFlush(booking);

		return convertToWorkerResponse(savedBooking);
	}

	// 4. REJECT BOOKING

	@Override
	public WorkerBookingResponse rejectWorkerBooking(
			Long userId,
			Long bookingId,
			WorkerBookingRejectionRequest request) {

		validateBookingId(bookingId);

		if (request == null
				|| request.getRejectionReason() == null
				|| request.getRejectionReason().isBlank()) {
			throw new BadRequestException("Rejection reason is required");
		}

		String rejectionReason = request.getRejectionReason().trim();

		if (rejectionReason.length() > 1000) {
			throw new BadRequestException("Rejection reason cannot exceed 1000 characters");
		}

		WorkerProfile workerProfile = getActiveWorkerProfile(userId);

		Booking booking = bookingRepository
				.findByBookingIdAndWorkerProfile_WorkerProfileId(
						bookingId,
						workerProfile.getWorkerProfileId())
				.orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

		// Only REQUESTED bookings can be rejected.
		if (booking.getBookingStatus() != BookingStatus.REQUESTED) {
			throw new BadRequestException("Only requested bookings can be rejected");
		}

		booking.setBookingStatus(BookingStatus.REJECTED);
		booking.setWorkerResponseReason(rejectionReason);

		Booking savedBooking = bookingRepository.saveAndFlush(booking);

		return convertToWorkerResponse(savedBooking);
	}
	
	// --------------------------------------------------
	// BOOKING RESCHEDULING
	// --------------------------------------------------

	@Override
	public CustomerBookingResponse requestCustomerBookingReschedule(
			Long userId,
			Long bookingId,
			BookingRescheduleRequest request) {

		validateBookingId(bookingId);

		CustomerProfile customerProfile = customerProfileRepository
				.findByUserUserId(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));

		Booking booking = bookingRepository
				.findByBookingIdAndCustomerProfile_ProfileId(
						bookingId,
						customerProfile.getProfileId())
				.orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

		submitRescheduleProposal(booking, request, "CUSTOMER");

		return convertToResponse(bookingRepository.saveAndFlush(booking));
	}

	@Override
	public WorkerBookingResponse requestWorkerBookingReschedule(
			Long userId,
			Long bookingId,
			BookingRescheduleRequest request) {

		validateBookingId(bookingId);

		WorkerProfile workerProfile = getActiveWorkerProfile(userId);

		Booking booking = bookingRepository
				.findByBookingIdAndWorkerProfile_WorkerProfileId(
						bookingId,
						workerProfile.getWorkerProfileId())
				.orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

		submitRescheduleProposal(booking, request, "WORKER");

		return convertToWorkerResponse(bookingRepository.saveAndFlush(booking));
	}

	private void submitRescheduleProposal(
			Booking booking,
			BookingRescheduleRequest request,
			String requestedBy) {

		if (request == null
				|| request.getProposedStartDateTime() == null
				|| request.getProposedEndDateTime() == null
				|| request.getReason() == null
				|| request.getReason().isBlank()) {
			throw new BadRequestException("Complete rescheduling details are required");
		}

		if (booking.getBookingStatus() != BookingStatus.ACCEPTED) {
			throw new BadRequestException("Only accepted bookings can be rescheduled");
		}

		LocalDateTime now = LocalDateTime.now(BUSINESS_ZONE);

		if (booking.getAppointmentStartDateTime() == null
				|| !booking.getAppointmentStartDateTime().isAfter(now)) {
			throw new BadRequestException("The original appointment has already started or passed");
		}

		LocalDateTime proposedStart = request.getProposedStartDateTime();
		LocalDateTime proposedEnd = request.getProposedEndDateTime();

		if (!proposedStart.isAfter(now)) {
			throw new BadRequestException("The proposed appointment must be in the future");
		}

		if (!proposedEnd.isAfter(proposedStart)) {
			throw new BadRequestException("Proposed end time must be after proposed start time");
		}

		if (booking.getRescheduleStatus() == RescheduleStatus.PENDING) {
			throw new BadRequestException("A rescheduling proposal is already awaiting a response");
		}

		String reason = request.getReason().trim();

		if (reason.length() > 1000) {
			throw new BadRequestException("Reason cannot exceed 1000 characters");
		}

		booking.setProposedAppointmentStartDateTime(proposedStart);
		booking.setProposedAppointmentEndDateTime(proposedEnd);
		booking.setRescheduleRequestedBy(requestedBy);
		booking.setRescheduleReason(reason);
		booking.setRescheduleStatus(RescheduleStatus.PENDING);
	}

	@Override
	public CustomerBookingResponse respondToWorkerReschedule(
			Long userId,
			Long bookingId,
			BookingRescheduleDecisionRequest request) {

		validateBookingId(bookingId);

		if (request == null || request.getApproved() == null) {
			throw new BadRequestException("Approval decision is required");
		}

		CustomerProfile customerProfile = customerProfileRepository
				.findByUserUserId(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));

		Booking booking = bookingRepository
				.findByBookingIdAndCustomerProfile_ProfileId(
						bookingId,
						customerProfile.getProfileId())
				.orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

		processRescheduleDecision(booking, request, "WORKER");

		return convertToResponse(bookingRepository.saveAndFlush(booking));
	}

	@Override
	public WorkerBookingResponse respondToCustomerReschedule(
			Long userId,
			Long bookingId,
			BookingRescheduleDecisionRequest request) {

		validateBookingId(bookingId);

		if (request == null || request.getApproved() == null) {
			throw new BadRequestException("Approval decision is required");
		}

		WorkerProfile workerProfile = getActiveWorkerProfile(userId);

		Booking booking = bookingRepository
				.findByBookingIdAndWorkerProfile_WorkerProfileId(
						bookingId,
						workerProfile.getWorkerProfileId())
				.orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

		processRescheduleDecision(booking, request, "CUSTOMER");

		return convertToWorkerResponse(bookingRepository.saveAndFlush(booking));
	}

	private void processRescheduleDecision(
			Booking booking,
			BookingRescheduleDecisionRequest request,
			String expectedRequester) {

		if (booking.getBookingStatus() != BookingStatus.ACCEPTED) {
			throw new BadRequestException("Only accepted bookings can be rescheduled");
		}

		if (booking.getRescheduleStatus() != RescheduleStatus.PENDING) {
			throw new BadRequestException("There is no pending rescheduling proposal");
		}

		if (!expectedRequester.equals(booking.getRescheduleRequestedBy())) {
			throw new BadRequestException("You cannot respond to your own rescheduling proposal");
		}

		if (Boolean.TRUE.equals(request.getApproved())) {

			LocalDateTime now = LocalDateTime.now(BUSINESS_ZONE);

			LocalDateTime proposedStart = booking.getProposedAppointmentStartDateTime();
			LocalDateTime proposedEnd = booking.getProposedAppointmentEndDateTime();

			if (proposedStart == null || proposedEnd == null
					|| !proposedStart.isAfter(now)
					|| !proposedEnd.isAfter(proposedStart)) {
				throw new BadRequestException("The proposed appointment is no longer valid");
			}

			boolean hasOverlap = bookingRepository
					.existsByWorkerProfile_WorkerProfileIdAndBookingStatusInAndAppointmentStartDateTimeLessThanAndAppointmentEndDateTimeGreaterThanAndBookingIdNot(
							booking.getWorkerProfile().getWorkerProfileId(),
							List.of(BookingStatus.REQUESTED, BookingStatus.ACCEPTED),
							proposedEnd,
							proposedStart,
							booking.getBookingId());

			if (hasOverlap) {
				throw new BadRequestException("The worker already has another booking during this time");
			}

			// Update confirmed appointment only after approval.
			booking.setAppointmentStartDateTime(proposedStart);
			booking.setAppointmentEndDateTime(proposedEnd);

			booking.setRescheduleStatus(RescheduleStatus.APPROVED);

		} else {

			booking.setRescheduleStatus(RescheduleStatus.REJECTED);

			if (request.getResponseReason() != null
					&& request.getResponseReason().length() > 1000) {
				throw new BadRequestException("Response reason cannot exceed 1000 characters");
			}

			// Original appointment remains unchanged.
		}
	}

	// --------------------------------------------------
	// WORKER BOOKING HELPERS
	// --------------------------------------------------

	private WorkerProfile getActiveWorkerProfile(Long userId) {

		User workerUser = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Worker account not found"));

		if (workerUser.getRole() != Role.WORKER
				|| workerUser.getAccountStatus() != AccountStatus.ACTIVE) {
			throw new BadRequestException("Only active worker accounts can manage bookings");
		}

		WorkerProfile workerProfile = workerProfileRepository.findByUserUserId(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Worker profile not found"));

		validateWorker(workerProfile);

		return workerProfile;
	}

	private void validateBookingId(Long bookingId) {

		if (bookingId == null || bookingId <= 0) {
			throw new BadRequestException("Invalid booking ID");
		}
	}

	// --------------------------------------------------
	// WORKER RESPONSE MAPPING
	// --------------------------------------------------

	private WorkerBookingResponse convertToWorkerResponse(Booking booking) {

		WorkerBookingResponse response = new WorkerBookingResponse(
				booking.getBookingId(),
				booking.getCustomerProfile().getProfileId(),
				booking.getWorkerProfile().getWorkerProfileId(),
				booking.getServiceCategory().getCategoryId(),
				booking.getCategoryNameSnapshot(),
				booking.getServiceSpecialisation().getSpecialisationId(),
				booking.getSpecialisationNameSnapshot(),
				booking.getAppointmentStartDateTime(),
				booking.getAppointmentEndDateTime(),
				booking.getProblemDescription(),
				booking.getBookingStatus(),
				booking.getAddressLabelSnapshot(),
				booking.getAddressLineSnapshot(),
				booking.getLandmarkSnapshot(),
				booking.getLocalitySnapshot(),
				booking.getCitySnapshot(),
				booking.getStateSnapshot(),
				booking.getPincodeSnapshot(),
				booking.getRoundTripDistanceKm(),
				booking.getInspectionFee(),
				booking.getCurrencyCode(),
				booking.getInspectionFeeAccepted(),
				booking.getWorkerResponseReason(),
				booking.getCancellationReason(),
				booking.getCreatedAt()
		);

		response.setProposedAppointmentStartDateTime(
				booking.getProposedAppointmentStartDateTime());
		response.setProposedAppointmentEndDateTime(
				booking.getProposedAppointmentEndDateTime());
		response.setRescheduleRequestedBy(booking.getRescheduleRequestedBy());
		response.setRescheduleReason(booking.getRescheduleReason());
		response.setRescheduleStatus(booking.getRescheduleStatus());

		return response;
	}

	// --------------------------------------------------
	// APPOINTMENT VALIDATION
	// --------------------------------------------------

	private void validateAppointment(CustomerBookingRequest request) {

		if (request == null) {
			throw new BadRequestException("Booking request is required");
		}

		if (request.getAppointmentStartDateTime() == null || request.getAppointmentEndDateTime() == null) {
			throw new BadRequestException("Appointment start and end times are required");
		}

		LocalDateTime now = LocalDateTime.now(BUSINESS_ZONE);

		if (!request.getAppointmentStartDateTime().isAfter(now)) {
			throw new BadRequestException("Appointment must be scheduled for a future time");
		}

		if (!request.getAppointmentEndDateTime().isAfter(request.getAppointmentStartDateTime())) {
			throw new BadRequestException("Appointment end time must be after start time");
		}

		

		if (request.getWorkerProfileId() == null || request.getSpecialisationId() == null) {
			throw new BadRequestException("Worker and service specialisation are required");
		}
	}

	// --------------------------------------------------
	// WORKER VALIDATION
	// --------------------------------------------------

	private void validateWorker(WorkerProfile workerProfile) {

		User workerUser = workerProfile.getUser();

		if (workerUser == null || workerUser.getRole() != Role.WORKER
				|| workerUser.getAccountStatus() != AccountStatus.ACTIVE) {
			throw new BadRequestException("This worker account is not active");
		}

		if (workerProfile.getIdentityVerificationStatus()
				!= com.example.demo.entity.IdentityVerificationStatus.VERIFIED) {
			throw new BadRequestException("This worker has not completed identity verification");
		}

		if (workerProfile.getSkillVerificationStatus()
				!= com.example.demo.entity.SkillVerificationStatus.VERIFIED) {
			throw new BadRequestException("This worker has not completed skill verification");
		}
	}

	// --------------------------------------------------
	// SERVICE AREA VALIDATION
	// --------------------------------------------------

	private void validateWorkerServiceArea(
	        Long workerProfileId,
	        CustomerAddress customerAddress) {

	    if (customerAddress.getState() == null
	            || customerAddress.getState().isBlank()) {
	        throw new BadRequestException(
	                "Customer address state is required");
	    }

	    boolean workerServesState =
	            workerServiceAreaRepository
	                    .existsByWorkerProfile_WorkerProfileIdAndStateIgnoreCaseAndActiveTrue(
	                            workerProfileId,
	                            customerAddress.getState().trim());

	    if (!workerServesState) {
	        throw new BadRequestException(
	                "This professional does not serve your selected region");
	    }
	}
	// --------------------------------------------------
	// CUSTOMER RESPONSE MAPPING
	// --------------------------------------------------

	private CustomerBookingResponse convertToResponse(Booking booking) {

		CustomerBookingResponse response = new CustomerBookingResponse(
				booking.getBookingId(),
				booking.getCustomerProfile().getProfileId(),
				booking.getWorkerProfile().getWorkerProfileId(),
				booking.getServiceCategory().getCategoryId(),
				booking.getCategoryNameSnapshot(),
				booking.getServiceSpecialisation().getSpecialisationId(),
				booking.getSpecialisationNameSnapshot(),
				booking.getAppointmentStartDateTime(),
				booking.getAppointmentEndDateTime(),
				booking.getProblemDescription(),
				booking.getBookingStatus(),
				booking.getRoundTripDistanceKm(),
				booking.getBaseInspectionFee(),
				booking.getTravelChargePerKm(),
				booking.getTravelCharge(),
				booking.getRawInspectionFee(),
				booking.getMinimumInspectionFee(),
				booking.getMaximumInspectionFee(),
				booking.getInspectionFee(),
				booking.getCurrencyCode(),
				booking.getInspectionFeeAccepted(),
				booking.getInspectionFeeAcceptedAt(),
				booking.getCreatedAt());

		response.setCancellationReason(booking.getCancellationReason());

		response.setProposedAppointmentStartDateTime(
				booking.getProposedAppointmentStartDateTime());
		response.setProposedAppointmentEndDateTime(
				booking.getProposedAppointmentEndDateTime());
		response.setRescheduleRequestedBy(booking.getRescheduleRequestedBy());
		response.setRescheduleReason(booking.getRescheduleReason());
		response.setRescheduleStatus(booking.getRescheduleStatus());

		// --------------------------------------------------
		// PROFESSIONAL DISPLAY INFORMATION
		// --------------------------------------------------

		WorkerProfile worker = booking.getWorkerProfile();

		if (worker != null) {

		    response.setWorkerProfession(worker.getProfession());
		    response.setWorkerSpecialization(worker.getSpecialization());
		    response.setWorkerExperienceYears(worker.getExperienceYears());
		    response.setWorkerProfilePhoto(worker.getProfilePhoto());
		    response.setWorkerCity(worker.getCity());
		    response.setWorkerLocality(worker.getLocality());

		    // Retrieve only the professional's display name.
		    if (worker.getUser() != null) {
		        response.setWorkerName(worker.getUser().getFullName());
		    }
		}

		// --------------------------------------------------
		// CUSTOMER SERVICE ADDRESS SNAPSHOTS
		// --------------------------------------------------

		response.setAddressLabel(booking.getAddressLabelSnapshot());
		response.setAddressLine(booking.getAddressLineSnapshot());
		response.setLandmark(booking.getLandmarkSnapshot());
		response.setLocality(booking.getLocalitySnapshot());
		response.setCity(booking.getCitySnapshot());
		response.setState(booking.getStateSnapshot());
		response.setPincode(booking.getPincodeSnapshot());
		
		return response;
	}
}