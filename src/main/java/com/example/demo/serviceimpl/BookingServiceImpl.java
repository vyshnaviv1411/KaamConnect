package com.example.demo.serviceimpl;
import com.example.demo.service.WorkerTravelEligibilityService;
import com.example.demo.service.BookingExpiryService;
import java.math.RoundingMode;
import com.example.demo.dto.BookingRescheduleRequest;
import com.example.demo.dto.BookingRescheduleDecisionRequest;
import com.example.demo.entity.RescheduleStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;

import com.example.demo.dto.WorkerBookingCancellationRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.example.demo.dto.WorkerBookingResponse;
import com.example.demo.dto.WorkerBookingRejectionRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.CustomerBookingRequest;
import com.example.demo.dto.CustomerBookingResponse;
import com.example.demo.dto.OpportunityBookingRequest;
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
import com.example.demo.entity.WorkerSkill;
import com.example.demo.entity.WorkerServiceArea;
import com.example.demo.entity.WorkerServiceMapping;
import com.example.demo.entity.WorkerTravelOrigin;

import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.ResourceNotFoundException;

import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.CustomerProfileRepository;
import com.example.demo.repository.OpportunityRepository;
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
import com.example.demo.service.NotificationEventPublisher;
import com.example.demo.entity.NotificationType;
import com.example.demo.entity.Opportunity;
import com.example.demo.entity.OpportunityStatus;
@Service
@Transactional
public class BookingServiceImpl implements BookingService {

	private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Kolkata");

	private final BookingRepository bookingRepository;
	private final OpportunityRepository opportunityRepository;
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
	private final WorkerService workerService;
	private final NotificationEventPublisher notificationEvents;
	
	public BookingServiceImpl(BookingRepository bookingRepository,
			OpportunityRepository opportunityRepository,
			UserRepository userRepository,
			CustomerProfileRepository customerProfileRepository, WorkerProfileRepository workerProfileRepository,
			ServiceSpecialisationRepository serviceSpecialisationRepository,
			WorkerServiceMappingRepository workerServiceMappingRepository,
			WorkerServiceAreaRepository workerServiceAreaRepository,
			WorkerAvailabilitySettingsRepository availabilitySettingsRepository,
			WorkerTravelOriginRepository workerTravelOriginRepository, RoadDistanceService roadDistanceService,
			InspectionFeeCalculationService inspectionFeeCalculationService,WorkerTravelEligibilityService travelEligibilityService,
			BookingExpiryService bookingExpiryService,
			WorkerService workerService,
			NotificationEventPublisher notificationEvents) {

		this.bookingRepository = bookingRepository;
		this.opportunityRepository = opportunityRepository;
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
		this.workerService = workerService;
		this.notificationEvents = notificationEvents;
	}

	@Override
	@Transactional(isolation = Isolation.READ_COMMITTED)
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

		// 14. Customer must explicitly accept the inspection fee.
		if (!Boolean.TRUE.equals(request.getInspectionFeeAccepted())) {
			throw new BadRequestException("You must accept the inspection fee before confirming the booking");
		}

		if (request.getAcceptedInspectionFee() == null
				|| request.getAcceptedInspectionFee().compareTo(calculatedFee) != 0) {
			throw new BadRequestException(
					"The accepted inspection fee does not match the current calculated fee. Please review the updated fee");
		}

		// Serialize the final availability check and booking insert per worker.
		workerProfile = lockWorkerProfile(workerProfile.getUser().getUserId());

		// 15. Check overlapping worker bookings and validate the generated slot.
		if (hasOverlappingBooking(
				workerProfile.getWorkerProfileId(),
				request.getAppointmentStartDateTime(),
				request.getAppointmentEndDateTime(),
				null)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"Worker already has a booking during the requested time slot.");
		}

		validateAppointmentSlot(
				workerProfile,
				request.getAppointmentStartDateTime(),
				request.getAppointmentEndDateTime(),
				null);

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
		notificationEvents.publish(
				savedBooking.getWorkerProfile().getUser().getUserId(),
				"New booking request",
				"A customer requested an appointment for "
						+ savedBooking.getSpecialisationNameSnapshot() + ".",
				NotificationType.BOOKING,
				"BOOKING",
				savedBooking.getBookingId(),
				"booking:" + savedBooking.getBookingId() + ":requested");

		// 18. Return response.
		return convertToResponse(savedBooking);
	}

	@Override
	@Transactional(readOnly = true)
	public CustomerInspectionFeeQuoteResponse getOpportunityInspectionFeeQuote(
			Long userId, Long opportunityId) {
		OpportunityBookingContext context = getOpportunityBookingContext(userId, opportunityId);
		if (bookingRepository.existsByOpportunity_OpportunityId(opportunityId)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"An inspection booking already exists for this opportunity");
		}
		return new CustomerInspectionFeeQuoteResponse(
				context.worker().getWorkerProfileId(),
				null,
				null,
				context.opportunity().getServiceCategory().getCategoryId(),
				context.opportunity().getServiceCategory().getCategoryName(),
				context.fee());
	}

	@Override
	@Transactional(readOnly = true)
	public WorkerDailySlotsResponse getOpportunityDailySlots(
			Long userId, Long opportunityId, LocalDate date) {
		if (date == null) {
			throw new BadRequestException("Choose a date to view available inspection times");
		}
		OpportunityBookingContext context = getOpportunityBookingContext(userId, opportunityId);
		if (bookingRepository.existsByOpportunity_OpportunityId(opportunityId)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"An inspection booking already exists for this opportunity");
		}
		return workerService.getMyDailySlotsForBooking(
				context.worker().getUser().getUserId(), date, null);
	}

	@Override
	@Transactional(isolation = Isolation.READ_COMMITTED)
	public CustomerBookingResponse createOpportunityInspectionBooking(
			Long userId,
			Long opportunityId,
			OpportunityBookingRequest request) {
		validateOpportunityAppointment(request);
		OpportunityBookingContext context = getOpportunityBookingContext(userId, opportunityId);
		if (!Boolean.TRUE.equals(request.inspectionFeeAccepted())) {
			throw new BadRequestException(
					"You must accept the inspection and travel charges before confirming");
		}
		if (request.acceptedInspectionFee() == null
				|| request.acceptedInspectionFee().compareTo(
						context.fee().getFinalInspectionFee()) != 0) {
			throw new BadRequestException(
					"The inspection charges changed. Review the updated amount before confirming");
		}

		WorkerProfile lockedWorker = lockWorkerProfile(
				context.worker().getUser().getUserId());
		Opportunity opportunity = opportunityRepository
				.findByOpportunityIdAndCustomerProfile_ProfileId(
						opportunityId, context.customer().getProfileId())
				.orElseThrow(() -> new ResourceNotFoundException("Opportunity not found"));
		if (opportunity.getStatus() != OpportunityStatus.FILLED
				|| opportunity.getSelectedWorkerProfile() == null
				|| !Objects.equals(
						opportunity.getSelectedWorkerProfile().getWorkerProfileId(),
						lockedWorker.getWorkerProfileId())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"The selected worker is no longer assigned to this opportunity");
		}
		if (bookingRepository.existsByOpportunity_OpportunityId(opportunityId)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"An inspection booking already exists for this opportunity");
		}
		if (hasOverlappingBooking(
				lockedWorker.getWorkerProfileId(),
				request.appointmentStartDateTime(),
				request.appointmentEndDateTime(),
				null)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"Worker already has a booking during the requested time slot.");
		}
		validateAppointmentSlot(
				lockedWorker,
				request.appointmentStartDateTime(),
				request.appointmentEndDateTime(),
				null);

		CustomerAddress address = addressFromOpportunity(opportunity);
		BigDecimal oneWayDistanceKm = travelEligibilityService.requireEligibleDistanceKm(
				lockedWorker.getWorkerProfileId(), address);
		BigDecimal roundTripDistanceKm = oneWayDistanceKm
				.multiply(BigDecimal.valueOf(2))
				.setScale(3, RoundingMode.HALF_UP);
		InspectionFeeCalculationResponse fee = inspectionFeeCalculationService
				.calculateInspectionFeeBreakdown(
						roundTripDistanceKm,
						opportunity.getServiceCategory().getCategoryId());
		if (request.acceptedInspectionFee().compareTo(fee.getFinalInspectionFee()) != 0) {
			throw new BadRequestException(
					"The inspection charges changed. Review the updated amount before confirming");
		}

		Booking booking = new Booking();
		booking.setCustomerProfile(context.customer());
		booking.setWorkerProfile(lockedWorker);
		booking.setCustomerAddress(opportunity.getCustomerAddress());
		booking.setOpportunity(opportunity);
		booking.setServiceCategory(opportunity.getServiceCategory());
		booking.setCategoryNameSnapshot(opportunity.getServiceCategory().getCategoryName());
		booking.setSpecialisationNameSnapshot(opportunity.getTitle());
		booking.setAppointmentStartDateTime(request.appointmentStartDateTime());
		booking.setAppointmentEndDateTime(request.appointmentEndDateTime());
		booking.setProblemDescription(opportunity.getDescription());
		booking.setAddressLabelSnapshot(opportunity.getCustomerAddress().getAddressLabel());
		booking.setAddressLineSnapshot(opportunity.getAddressLine());
		booking.setLandmarkSnapshot(opportunity.getLandmark());
		booking.setLocalitySnapshot(opportunity.getLocality());
		booking.setCitySnapshot(opportunity.getCity());
		booking.setStateSnapshot(opportunity.getState());
		booking.setPincodeSnapshot(opportunity.getPincode());
		booking.setLatitudeSnapshot(opportunity.getLatitude());
		booking.setLongitudeSnapshot(opportunity.getLongitude());
		booking.setRoundTripDistanceKm(fee.getRoundTripDistanceKm());
		booking.setBaseInspectionFee(fee.getBaseInspectionFee());
		booking.setTravelChargePerKm(fee.getTravelChargePerKm());
		booking.setTravelCharge(fee.getTravelCharge());
		booking.setRawInspectionFee(fee.getRawInspectionFee());
		booking.setMinimumInspectionFee(fee.getMinimumInspectionFee());
		booking.setMaximumInspectionFee(fee.getMaximumInspectionFee());
		booking.setInspectionFee(fee.getFinalInspectionFee());
		booking.setCurrencyCode(fee.getCurrencyCode());
		booking.setInspectionFeeAccepted(true);
		booking.setInspectionFeeAcceptedAt(LocalDateTime.now(BUSINESS_ZONE));
		booking.setBookingStatus(BookingStatus.ACCEPTED);

		Booking savedBooking = bookingRepository.saveAndFlush(booking);
		notificationEvents.publish(
				lockedWorker.getUser().getUserId(),
				"Custom job inspection confirmed",
				"The customer confirmed an inspection for " + opportunity.getTitle() + ".",
				NotificationType.BOOKING,
				"BOOKING",
				savedBooking.getBookingId(),
				"booking:" + savedBooking.getBookingId() + ":requested");
		notificationEvents.publish(
				context.customer().getUser().getUserId(),
				"Inspection scheduled",
				"Your inspection for " + opportunity.getTitle() + " has been scheduled.",
				NotificationType.BOOKING,
				"BOOKING",
				savedBooking.getBookingId(),
				"booking:" + savedBooking.getBookingId() + ":custom-confirmed");
		return convertToResponse(savedBooking);
	}

	private void validateOpportunityAppointment(OpportunityBookingRequest request) {
		if (request == null || request.appointmentStartDateTime() == null
				|| request.appointmentEndDateTime() == null) {
			throw new BadRequestException("Appointment start and end times are required");
		}
		LocalDateTime now = LocalDateTime.now(BUSINESS_ZONE);
		if (!request.appointmentStartDateTime().isAfter(now)
				|| !request.appointmentEndDateTime().isAfter(request.appointmentStartDateTime())
				|| !request.appointmentStartDateTime().toLocalDate()
						.equals(request.appointmentEndDateTime().toLocalDate())) {
			throw new BadRequestException("Choose a valid future inspection time slot");
		}
	}

	private OpportunityBookingContext getOpportunityBookingContext(
			Long userId, Long opportunityId) {
		User customerUser = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Customer account not found"));
		if (customerUser.getRole() != Role.CUSTOMER
				|| customerUser.getAccountStatus() != AccountStatus.ACTIVE) {
			throw new BadRequestException("Only active customers can schedule inspections");
		}
		CustomerProfile customer = customerProfileRepository.findByUserUserId(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));
		Opportunity opportunity = opportunityRepository
				.findByOpportunityIdAndCustomerProfile_ProfileId(
						opportunityId, customer.getProfileId())
				.orElseThrow(() -> new ResourceNotFoundException("Opportunity not found"));
		if (opportunity.getStatus() != OpportunityStatus.FILLED
				|| opportunity.getSelectedWorkerProfile() == null) {
			throw new BadRequestException("Select a worker before scheduling an inspection");
		}
		WorkerProfile worker = workerProfileRepository
				.findById(opportunity.getSelectedWorkerProfile().getWorkerProfileId())
				.orElseThrow(() -> new ResourceNotFoundException("Selected worker not found"));
		validateWorker(worker);
		if (!Boolean.TRUE.equals(opportunity.getServiceCategory().getActive())) {
			throw new BadRequestException("This service category is currently unavailable");
		}
		if (!workerServiceMappingRepository
				.findActiveCategoryIdsByWorkerId(worker.getWorkerProfileId())
				.contains(opportunity.getServiceCategory().getCategoryId())) {
			throw new BadRequestException(
					"The selected worker no longer provides this service category");
		}
		CustomerAddress address = addressFromOpportunity(opportunity);
		if (address.getLatitude() == null || address.getLongitude() == null) {
			throw new BadRequestException("The job location must have valid coordinates");
		}
		validateWorkerServiceArea(worker.getWorkerProfileId(), address);
		WorkerAvailabilitySettings availability = availabilitySettingsRepository
				.findByWorkerProfile_WorkerProfileId(worker.getWorkerProfileId())
				.orElse(null);
		if (availability != null && !Boolean.TRUE.equals(availability.getAvailableForWork())) {
			throw new BadRequestException("This worker is currently unavailable for work");
		}
		BigDecimal oneWayDistanceKm = travelEligibilityService.requireEligibleDistanceKm(
				worker.getWorkerProfileId(), address);
		BigDecimal roundTripDistanceKm = oneWayDistanceKm
				.multiply(BigDecimal.valueOf(2))
				.setScale(3, RoundingMode.HALF_UP);
		InspectionFeeCalculationResponse fee = inspectionFeeCalculationService
				.calculateInspectionFeeBreakdown(
						roundTripDistanceKm, opportunity.getServiceCategory().getCategoryId());
		return new OpportunityBookingContext(opportunity, customer, worker, fee);
	}

	private CustomerAddress addressFromOpportunity(Opportunity opportunity) {
		CustomerAddress address = new CustomerAddress();
		address.setAddressLine(opportunity.getAddressLine());
		address.setLandmark(opportunity.getLandmark());
		address.setLocality(opportunity.getLocality());
		address.setCity(opportunity.getCity());
		address.setState(opportunity.getState());
		address.setPincode(opportunity.getPincode());
		address.setLatitude(opportunity.getLatitude());
		address.setLongitude(opportunity.getLongitude());
		return address;
	}

	private record OpportunityBookingContext(
			Opportunity opportunity,
			CustomerProfile customer,
			WorkerProfile worker,
			InspectionFeeCalculationResponse fee) {}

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

	@Override
	@Transactional
	public CustomerBookingResponse updateCustomerContactSharingConsent(
			Long userId,
			Long bookingId,
			com.example.demo.dto.ContactSharingConsentRequest request) {
		validateBookingId(bookingId);
		if (request == null || request.consent() == null) {
			throw new BadRequestException("Contact-sharing consent is required");
		}

		User customer = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Customer account not found"));
		if (customer.getRole() != Role.CUSTOMER
				|| customer.getAccountStatus() != AccountStatus.ACTIVE) {
			throw new BadRequestException("Only active customers can update contact-sharing consent");
		}
		CustomerProfile profile = customerProfileRepository.findByUserUserId(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Customer profile not found"));
		Booking booking = bookingRepository
				.findByBookingIdAndCustomerProfile_ProfileId(
						bookingId, profile.getProfileId())
				.orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
		if (request.consent() && !isServiceContactAvailable(booking)) {
			throw new BadRequestException(
					"Contact sharing can only be enabled for an active accepted service");
		}

		booking.setCustomerContactSharingConsent(request.consent());
		return convertToResponse(bookingRepository.saveAndFlush(booking));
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
		if (bookingRepository.countInspectionsForBooking(bookingId) > 0) {
			throw new BadRequestException(
					"Appointment management has ended; continue through the inspection workflow");
		}

		// Update cancellation details.
		booking.setBookingStatus(BookingStatus.CANCELLED);
		booking.setCancellationReason(cancellationReason);

		Booking savedBooking = bookingRepository.saveAndFlush(booking);
		notificationEvents.publish(
				savedBooking.getWorkerProfile().getUser().getUserId(),
				"Booking cancelled",
				"The customer cancelled booking #"
						+ savedBooking.getBookingId() + ".",
				NotificationType.BOOKING,
				"BOOKING",
				savedBooking.getBookingId(),
				"booking:" + savedBooking.getBookingId() + ":customer-cancelled");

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
		if (bookingRepository.countInspectionsForBooking(bookingId) > 0) {
			throw new BadRequestException(
					"Appointment management has ended; continue through the inspection workflow");
		}

		// 7. Update booking status and reason.
		booking.setBookingStatus(BookingStatus.CANCELLED);
		booking.setCancellationReason(cancellationReason);

		// 8. Save changes.
		Booking savedBooking = bookingRepository.saveAndFlush(booking);
		notificationEvents.publish(
				savedBooking.getCustomerProfile().getUser().getUserId(),
				"Booking cancelled",
				"The Worker cancelled booking #"
						+ savedBooking.getBookingId() + ".",
				NotificationType.BOOKING,
				"BOOKING",
				savedBooking.getBookingId(),
				"booking:" + savedBooking.getBookingId() + ":worker-cancelled");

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

		WorkerProfile workerProfile = getWorkerProfileForRead(userId);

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

	@Override
	@Transactional
	public Page<WorkerBookingResponse> getWorkerBookings(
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

		WorkerProfile workerProfile = getWorkerProfileForRead(userId);
		Pageable pageable = PageRequest.of(
				page,
				size,
				Sort.by(Sort.Direction.DESC, "createdAt"));

		Page<Booking> bookings = bookingRepository
				.findByWorkerProfile_WorkerProfileIdOrderByCreatedAtDesc(
						workerProfile.getWorkerProfileId(),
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

		WorkerProfile workerProfile = getWorkerProfileForRead(userId);

		Booking booking = bookingRepository
				.findByBookingIdAndWorkerProfile_WorkerProfileId(
						bookingId,
						workerProfile.getWorkerProfileId())
				.orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

		return convertToWorkerResponse(booking);
	}

	@Override
	@Transactional
	public WorkerBookingResponse updateWorkerContactSharingConsent(
			Long userId,
			Long bookingId,
			com.example.demo.dto.ContactSharingConsentRequest request) {
		validateBookingId(bookingId);
		if (request == null || request.consent() == null) {
			throw new BadRequestException("Contact-sharing consent is required");
		}

		WorkerProfile profile = getActiveWorkerProfile(userId);
		Booking booking = bookingRepository
				.findByBookingIdAndWorkerProfile_WorkerProfileId(
						bookingId, profile.getWorkerProfileId())
				.orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
		if (request.consent() && !isServiceContactAvailable(booking)) {
			throw new BadRequestException(
					"Contact sharing can only be enabled for an active accepted service");
		}

		booking.setWorkerContactSharingConsent(request.consent());
		return convertToWorkerResponse(bookingRepository.saveAndFlush(booking));
	}

	// 3. ACCEPT BOOKING

	@Override
	@Transactional(isolation = Isolation.READ_COMMITTED)
	public WorkerBookingResponse acceptWorkerBooking(
			Long userId,
			Long bookingId) {

		validateBookingId(bookingId);

		WorkerProfile workerProfile = getActiveWorkerProfile(userId);
		workerProfile = lockWorkerProfile(userId);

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

		// Recheck overlap and current availability, excluding this booking.
		if (hasOverlappingBooking(
				workerProfile.getWorkerProfileId(),
				booking.getAppointmentStartDateTime(),
				booking.getAppointmentEndDateTime(),
				booking.getBookingId())) {
			throw new ResponseStatusException(
					HttpStatus.CONFLICT,
					"You already have another booking during this appointment time");
		}

		validateAppointmentSlot(
				workerProfile,
				booking.getAppointmentStartDateTime(),
				booking.getAppointmentEndDateTime(),
				booking.getBookingId());

		// Accept booking.
		booking.setBookingStatus(BookingStatus.ACCEPTED);
		booking.setWorkerResponseReason(null);

		Booking savedBooking = bookingRepository.saveAndFlush(booking);
		notificationEvents.publish(
				savedBooking.getCustomerProfile().getUser().getUserId(),
				"Booking accepted",
				"Your booking request was accepted by the Worker.",
				NotificationType.BOOKING,
				"BOOKING",
				savedBooking.getBookingId(),
				"booking:" + savedBooking.getBookingId() + ":accepted");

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
		notificationEvents.publish(
				savedBooking.getCustomerProfile().getUser().getUserId(),
				"Booking declined",
				"The Worker declined booking #"
						+ savedBooking.getBookingId() + ".",
				NotificationType.BOOKING,
				"BOOKING",
				savedBooking.getBookingId(),
				"booking:" + savedBooking.getBookingId() + ":rejected");

		return convertToWorkerResponse(savedBooking);
	}
	
	// --------------------------------------------------
	// BOOKING RESCHEDULING
	// --------------------------------------------------

	@Override
	@Transactional(isolation = Isolation.READ_COMMITTED)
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

		lockWorkerProfile(booking.getWorkerProfile().getUser().getUserId());
		booking = bookingRepository
				.findByBookingIdAndCustomerProfile_ProfileId(
						bookingId,
						customerProfile.getProfileId())
				.orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

		submitRescheduleProposal(booking, request, "CUSTOMER");

		return convertToResponse(bookingRepository.saveAndFlush(booking));
	}

	@Override
	@Transactional(isolation = Isolation.READ_COMMITTED)
	public WorkerBookingResponse requestWorkerBookingReschedule(
			Long userId,
			Long bookingId,
			BookingRescheduleRequest request) {

		validateBookingId(bookingId);

		WorkerProfile workerProfile = getActiveWorkerProfile(userId);
		workerProfile = lockWorkerProfile(userId);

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
		if (bookingRepository.countInspectionsForBooking(
				booking.getBookingId()) > 0) {
			throw new BadRequestException(
					"Appointment management has ended; continue through the inspection workflow");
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

		if (hasOverlappingBooking(
				booking.getWorkerProfile().getWorkerProfileId(),
				proposedStart,
				proposedEnd,
				booking.getBookingId())) {
			throw new BadRequestException(
					"The worker already has another booking during this time");
		}

		validateAppointmentSlot(
				booking.getWorkerProfile(),
				proposedStart,
				proposedEnd,
				booking.getBookingId());

		booking.setProposedAppointmentStartDateTime(proposedStart);
		booking.setProposedAppointmentEndDateTime(proposedEnd);
		booking.setRescheduleRequestedBy(requestedBy);
		booking.setRescheduleReason(reason);
		booking.setRescheduleStatus(RescheduleStatus.PENDING);
	}

	@Override
	@Transactional(isolation = Isolation.READ_COMMITTED)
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

		lockWorkerProfile(booking.getWorkerProfile().getUser().getUserId());
		booking = bookingRepository
				.findByBookingIdAndCustomerProfile_ProfileId(
						bookingId,
						customerProfile.getProfileId())
				.orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

		processRescheduleDecision(booking, request, "WORKER");

		return convertToResponse(bookingRepository.saveAndFlush(booking));
	}

	@Override
	@Transactional(isolation = Isolation.READ_COMMITTED)
	public WorkerBookingResponse respondToCustomerReschedule(
			Long userId,
			Long bookingId,
			BookingRescheduleDecisionRequest request) {

		validateBookingId(bookingId);

		if (request == null || request.getApproved() == null) {
			throw new BadRequestException("Approval decision is required");
		}

		WorkerProfile workerProfile = getActiveWorkerProfile(userId);
		workerProfile = lockWorkerProfile(userId);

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
		if (bookingRepository.countInspectionsForBooking(
				booking.getBookingId()) > 0) {
			throw new BadRequestException(
					"Appointment management has ended; continue through the inspection workflow");
		}
		LocalDateTime now = LocalDateTime.now(BUSINESS_ZONE);
		if (booking.getAppointmentStartDateTime() == null
				|| !booking.getAppointmentStartDateTime().isAfter(now)) {
			throw new BadRequestException(
					"Rescheduling is unavailable after the appointment has started or passed");
		}

		if (booking.getRescheduleStatus() != RescheduleStatus.PENDING) {
			throw new BadRequestException("There is no pending rescheduling proposal");
		}

		if (!expectedRequester.equals(booking.getRescheduleRequestedBy())) {
			throw new BadRequestException("You cannot respond to your own rescheduling proposal");
		}

		if (Boolean.TRUE.equals(request.getApproved())) {

			LocalDateTime proposedStart = booking.getProposedAppointmentStartDateTime();
			LocalDateTime proposedEnd = booking.getProposedAppointmentEndDateTime();

			if (proposedStart == null || proposedEnd == null
					|| !proposedStart.isAfter(now)
					|| !proposedEnd.isAfter(proposedStart)) {
				throw new BadRequestException("The proposed appointment is no longer valid");
			}

			if (hasOverlappingBooking(
					booking.getWorkerProfile().getWorkerProfileId(),
					proposedStart,
					proposedEnd,
					booking.getBookingId())) {
				throw new BadRequestException(
						"The worker already has another booking during this time");
			}

			validateAppointmentSlot(
					booking.getWorkerProfile(),
					proposedStart,
					proposedEnd,
					booking.getBookingId());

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
		WorkerProfile workerProfile = getWorkerProfileForRead(userId);
		validateWorker(workerProfile);
		return workerProfile;
	}

	private WorkerProfile getWorkerProfileForRead(Long userId) {

		User workerUser = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Worker account not found"));

		if (workerUser.getRole() != Role.WORKER
				|| workerUser.getAccountStatus() != AccountStatus.ACTIVE) {
			throw new BadRequestException("Only active worker accounts can manage bookings");
		}

		WorkerProfile workerProfile = workerProfileRepository.findByUserUserId(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Worker profile not found"));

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
		boolean appointmentManagementOpen = isAppointmentManagementOpen(booking);
		boolean activeServiceAppointment = isServiceContactAvailable(booking);
		String customerFullName = booking.getCustomerProfile() == null
				|| booking.getCustomerProfile().getUser() == null
				? null
				: booking.getCustomerProfile().getUser().getFullName();
		String customerName = customerFullName;
		if (!activeServiceAppointment && customerFullName != null) {
			String trimmedName = customerFullName.trim();
			int firstSpace = trimmedName.indexOf(' ');
			customerName = firstSpace < 0
					? trimmedName
					: trimmedName.substring(0, firstSpace);
		}

		WorkerBookingResponse response = new WorkerBookingResponse(
				booking.getBookingId(),
				booking.getCustomerProfile().getProfileId(),
				booking.getWorkerProfile().getWorkerProfileId(),
				booking.getServiceCategory().getCategoryId(),
				booking.getCategoryNameSnapshot(),
				booking.getServiceSpecialisation() == null
						? null
						: booking.getServiceSpecialisation().getSpecialisationId(),
				booking.getSpecialisationNameSnapshot(),
				booking.getAppointmentStartDateTime(),
				booking.getAppointmentEndDateTime(),
				activeServiceAppointment ? booking.getProblemDescription() : null,
				booking.getBookingStatus(),
				activeServiceAppointment ? booking.getAddressLabelSnapshot() : null,
				activeServiceAppointment ? booking.getAddressLineSnapshot() : null,
				activeServiceAppointment ? booking.getLandmarkSnapshot() : null,
				booking.getLocalitySnapshot(),
				booking.getCitySnapshot(),
				activeServiceAppointment ? booking.getStateSnapshot() : null,
				activeServiceAppointment ? booking.getPincodeSnapshot() : null,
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
		response.setCustomerName(customerName);
		response.setCustomerPhone(
				activeServiceAppointment
						&& booking.isCustomerContactSharingConsent()
						? booking.getCustomerProfile().getUser().getPhone()
						: null);
		response.setWorkerContactSharingConsent(
				booking.isWorkerContactSharingConsent());
		response.setActiveServiceAppointment(activeServiceAppointment);
		response.setAppointmentManagementOpen(appointmentManagementOpen);
		response.setEffectiveServiceStatus(
				bookingRepository.findEffectiveServiceStatus(
						booking.getBookingId()));
		if (activeServiceAppointment) {
			response.setLatitudeSnapshot(booking.getLatitudeSnapshot());
			response.setLongitudeSnapshot(booking.getLongitudeSnapshot());
		}

		return response;
	}

	// --------------------------------------------------
	// APPOINTMENT VALIDATION
	// --------------------------------------------------

	private WorkerProfile lockWorkerProfile(Long userId) {
		return workerProfileRepository
				.findByUserUserIdForUpdate(userId)
				.orElseThrow(() ->
						new ResourceNotFoundException("Worker profile not found"));
	}

	private boolean hasOverlappingBooking(
			Long workerProfileId,
			LocalDateTime start,
			LocalDateTime end,
			Long excludedBookingId) {

		List<BookingStatus> activeStatuses =
				List.of(BookingStatus.REQUESTED, BookingStatus.ACCEPTED);

		return bookingRepository
				.findOverlappingBookingsForUpdate(
						workerProfileId, activeStatuses, end, start)
				.stream()
				.anyMatch(booking ->
						!Objects.equals(
								booking.getBookingId(),
								excludedBookingId));
	}

	private void validateAppointmentSlot(
			WorkerProfile workerProfile,
			LocalDateTime start,
			LocalDateTime end,
			Long excludedBookingId) {

		if (start == null || end == null
				|| !start.toLocalDate().equals(end.toLocalDate())) {
			throw new BadRequestException(
					"Appointment must match an available time slot");
		}

		WorkerDailySlotsResponse availability =
				workerService.getMyDailySlotsForBooking(
						workerProfile.getUser().getUserId(),
						start.toLocalDate(),
						excludedBookingId);

		boolean matchesAvailableSlot =
				availability.getSlots() != null
						&& availability.getSlots().stream().anyMatch(slot ->
								start.equals(slot.getStartDateTime())
										&& end.equals(slot.getEndDateTime()));

		if (!matchesAvailableSlot) {
			throw new BadRequestException(
					"Appointment must match an available time slot");
		}
	}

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
		boolean contactSharingAvailable = isServiceContactAvailable(booking);

		CustomerBookingResponse response = new CustomerBookingResponse(
				booking.getBookingId(),
				booking.getCustomerProfile().getProfileId(),
				booking.getWorkerProfile().getWorkerProfileId(),
				booking.getServiceCategory().getCategoryId(),
				booking.getCategoryNameSnapshot(),
				booking.getServiceSpecialisation() == null
						? null
						: booking.getServiceSpecialisation().getSpecialisationId(),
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
		response.setEffectiveServiceStatus(
				bookingRepository.findEffectiveServiceStatus(
						booking.getBookingId()));
		response.setAppointmentManagementOpen(
				isAppointmentManagementOpen(booking));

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
		    response.setWorkerIdentityVerificationStatus(
		            worker.getIdentityVerificationStatus() == null
		                    ? null
		                    : worker.getIdentityVerificationStatus().name());
		    response.setWorkerSkillVerificationStatus(
		            worker.getSkillVerificationStatus() == null
		                    ? null
		                    : worker.getSkillVerificationStatus().name());

		    // Retrieve only the professional's display name.
		    if (worker.getUser() != null) {
		        response.setWorkerName(worker.getUser().getFullName());
				response.setWorkerPhone(
						contactSharingAvailable
								&& booking.isWorkerContactSharingConsent()
								? worker.getUser().getPhone()
								: null);
		    }
			response.setWorkerSkills(worker.getSkills().stream()
					.map(WorkerSkill::getSkillName)
					.toList());
			response.setWorkerCompletedJobsCount(
						bookingRepository.countCompletedJobsForWorker(
								worker.getWorkerProfileId()));
		}
		response.setCustomerContactSharingConsent(
				booking.isCustomerContactSharingConsent());
		response.setContactSharingAvailable(contactSharingAvailable);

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

	private boolean isAppointmentManagementOpen(Booking booking) {
		if (booking.getBookingStatus() != BookingStatus.REQUESTED
				&& booking.getBookingStatus() != BookingStatus.ACCEPTED) {
			return false;
		}
		LocalDateTime appointmentStart = booking.getAppointmentStartDateTime();
		return appointmentStart != null
				&& appointmentStart.isAfter(LocalDateTime.now(BUSINESS_ZONE))
				&& bookingRepository.countInspectionsForBooking(
						booking.getBookingId()) == 0;
	}

	private boolean isServiceContactAvailable(Booking booking) {
		return BookingStatus.ACCEPTED.equals(booking.getBookingStatus())
				&& bookingRepository.countTerminalContactStagesForBooking(
						booking.getBookingId()) == 0;
	}
}