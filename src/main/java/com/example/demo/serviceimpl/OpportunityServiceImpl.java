
package com.example.demo.serviceimpl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.*;
import com.example.demo.entity.*;
import com.example.demo.repository.*;
import com.example.demo.service.OpportunityExpiryService;
import com.example.demo.service.OpportunityService;
import com.example.demo.service.NotificationEventPublisher;
import com.example.demo.entity.NotificationType;

@Service
public class OpportunityServiceImpl implements OpportunityService {

    private final OpportunityRepository opportunityRepository;
    private final BookingRepository bookingRepository;
    private final InspectionRepository inspectionRepository;
    private final QuotationRepository quotationRepository;
    private final JobRepository jobRepository;
    private final OpportunityInterestRepository interestRepository;
    private final CustomerProfileRepository customerProfileRepository;
    private final CustomerAddressRepository addressRepository;
    private final ServiceCategoryRepository categoryRepository;
    private final WorkerProfileRepository workerProfileRepository;
    private final WorkerServiceMappingRepository mappingRepository;
    private final UserRepository userRepository;
    private final OpportunityExpiryService opportunityExpiryService;
    private final NotificationEventPublisher notificationEvents;

    public OpportunityServiceImpl(
            OpportunityRepository opportunityRepository,
            BookingRepository bookingRepository,
            InspectionRepository inspectionRepository,
            QuotationRepository quotationRepository,
            JobRepository jobRepository,
            OpportunityInterestRepository interestRepository,
            CustomerProfileRepository customerProfileRepository,
            CustomerAddressRepository addressRepository,
            ServiceCategoryRepository categoryRepository,
            WorkerProfileRepository workerProfileRepository,
            WorkerServiceMappingRepository mappingRepository,
            UserRepository userRepository,
            OpportunityExpiryService opportunityExpiryService,
            NotificationEventPublisher notificationEvents) {

        this.opportunityRepository = opportunityRepository;
        this.bookingRepository = bookingRepository;
        this.inspectionRepository = inspectionRepository;
        this.quotationRepository = quotationRepository;
        this.jobRepository = jobRepository;
        this.interestRepository = interestRepository;
        this.customerProfileRepository = customerProfileRepository;
        this.addressRepository = addressRepository;
        this.categoryRepository = categoryRepository;
        this.workerProfileRepository = workerProfileRepository;
        this.mappingRepository = mappingRepository;
        this.userRepository = userRepository;
        this.opportunityExpiryService = opportunityExpiryService;
        this.notificationEvents = notificationEvents;
    }

    // =====================================================
    // CUSTOMER VALIDATION
    // =====================================================

    private CustomerProfile getCustomer(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> notFound("Customer not found"));

        if (user.getRole() != Role.CUSTOMER
                || user.getAccountStatus() != AccountStatus.ACTIVE) {

            throw forbidden("Active customer account required");
        }

        return customerProfileRepository.findByUserUserId(userId)
                .orElseThrow(() -> notFound("Customer profile not found"));
    }

    // =====================================================
    // WORKER VALIDATION
    // =====================================================

    private WorkerProfile getWorker(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> notFound("Worker not found"));

        if (user.getRole() != Role.WORKER
                || user.getAccountStatus() != AccountStatus.ACTIVE) {

            throw forbidden("Active worker account required");
        }

        WorkerProfile worker = workerProfileRepository
                .findByUserUserId(userId)
                .orElseThrow(() -> notFound("Worker profile not found"));

        if (worker.getIdentityVerificationStatus()
                    != IdentityVerificationStatus.VERIFIED
                || worker.getSkillVerificationStatus()
                    != SkillVerificationStatus.VERIFIED) {

            throw forbidden("Worker verification is required");
        }

        return worker;
    }

    // =====================================================
    // CREATE OPPORTUNITY
    // =====================================================

    @Override
    @Transactional
    public OpportunityResponse createOpportunity(
            Long userId,
            OpportunityRequest request) {

        CustomerProfile customer = getCustomer(userId);

        CustomerAddress address = addressRepository
                .findByAddressIdAndCustomerProfileProfileId(
                        request.addressId(),
                        customer.getProfileId())
                .orElseThrow(() -> notFound("Customer address not found"));

        ServiceCategory category = categoryRepository
                .findById(request.categoryId())
                .orElseThrow(() -> notFound("Service category not found"));

        if (!Boolean.TRUE.equals(category.getActive())) {
            throw conflict("Selected service category is inactive");
        }

        validateBudget(request);
        validatePreferredSchedule(request);

        Opportunity opportunity = new Opportunity();

        opportunity.setCustomerProfile(customer);
        opportunity.setCustomerAddress(address);
        opportunity.setServiceCategory(category);

        opportunity.setTitle(request.title().trim());
        opportunity.setDescription(request.description().trim());

        opportunity.setMinimumBudget(request.minimumBudget());
        opportunity.setMaximumBudget(request.maximumBudget());
        opportunity.setPreferredDate(request.preferredDate());

        opportunity.setPreferredTimeSlot(
                request.preferredTimeSlot()
        );

        copyAddress(opportunity, address);

        opportunity.setStatus(OpportunityStatus.OPEN);

        return toOpportunityResponse(
                opportunityRepository.save(opportunity));
    }

    // =====================================================
    // CUSTOMER: LIST OPPORTUNITIES
    // =====================================================

    @Override
    @Transactional
    public List<OpportunityResponse> getCustomerOpportunities(Long userId) {

        opportunityExpiryService.expireOverdueOpenOpportunities();

        CustomerProfile customer = getCustomer(userId);

        return opportunityRepository
                .findByCustomerProfile_ProfileIdOrderByCreatedAtDesc(
                        customer.getProfileId())
                .stream()
                .map(this::toOpportunityResponse)
                .toList();
    }

    // =====================================================
    // CUSTOMER: VIEW SINGLE OPPORTUNITY
    // =====================================================

    @Override
    @Transactional
    public OpportunityResponse getCustomerOpportunity(
            Long userId,
            Long opportunityId) {

        opportunityExpiryService.expireOverdueOpenOpportunities();

        CustomerProfile customer = getCustomer(userId);

        Opportunity opportunity = getCustomerOwnedOpportunity(
                opportunityId,
                customer.getProfileId());

        return toOpportunityResponse(opportunity, true);
    }

    // =====================================================
    // CUSTOMER: UPDATE OPPORTUNITY
    // =====================================================

    @Override
    @Transactional
    public OpportunityResponse updateOpportunity(
            Long userId,
            Long opportunityId,
            OpportunityRequest request) {

        opportunityExpiryService.expireOverdueOpenOpportunities();

        CustomerProfile customer = getCustomer(userId);

        Opportunity opportunity = getCustomerOwnedOpportunity(
                opportunityId,
                customer.getProfileId());

        if (opportunity.getStatus() != OpportunityStatus.OPEN) {
            throw conflict("Only open opportunities can be updated");
        }

        CustomerAddress address = addressRepository
                .findByAddressIdAndCustomerProfileProfileId(
                        request.addressId(),
                        customer.getProfileId())
                .orElseThrow(() -> notFound("Customer address not found"));

        ServiceCategory category = categoryRepository
                .findById(request.categoryId())
                .orElseThrow(() -> notFound("Service category not found"));

        if (!Boolean.TRUE.equals(category.getActive())) {
            throw conflict("Selected service category is inactive");
        }

        validateBudget(request);
        validatePreferredSchedule(request);

        opportunity.setTitle(request.title().trim());
        opportunity.setDescription(request.description().trim());

        opportunity.setServiceCategory(category);
        opportunity.setCustomerAddress(address);

        opportunity.setMinimumBudget(request.minimumBudget());
        opportunity.setMaximumBudget(request.maximumBudget());

        opportunity.setPreferredDate(request.preferredDate());

        opportunity.setPreferredTimeSlot(
                request.preferredTimeSlot()
        );

        copyAddress(opportunity, address);

        return toOpportunityResponse(
                opportunityRepository.save(opportunity));
    }

    // =====================================================
    // CUSTOMER: CLOSE OPPORTUNITY
    // =====================================================

    @Override
    @Transactional
    public OpportunityResponse closeOpportunity(
            Long userId,
            Long opportunityId) {

        opportunityExpiryService.expireOverdueOpenOpportunities();

        CustomerProfile customer = getCustomer(userId);

        Opportunity opportunity = getCustomerOwnedOpportunity(
                opportunityId,
                customer.getProfileId());

        if (opportunity.getStatus() != OpportunityStatus.OPEN) {
            throw conflict("Only open opportunities can be closed");
        }

        opportunity.setStatus(OpportunityStatus.CLOSED);

        return toOpportunityResponse(
                opportunityRepository.save(opportunity));
    }
    
 // =====================================================
 // CUSTOMER: REPOST EXPIRED OPPORTUNITY
 // =====================================================

 @Override
 @Transactional
 public OpportunityResponse repostExpiredOpportunity(
         Long userId,
         Long opportunityId,
         OpportunityRepostRequest request) {

     opportunityExpiryService.expireOverdueOpenOpportunities();

     CustomerProfile customer = getCustomer(userId);

     Opportunity original = getCustomerOwnedOpportunity(
             opportunityId,
             customer.getProfileId()
     );

     if (original.getStatus() != OpportunityStatus.EXPIRED) {
         throw conflict("Only expired opportunities can be reposted");
     }

     /*
      * Reuse the existing schedule validation.
      * The original job details remain unchanged.
      */
     OpportunityRequest validationRequest = new OpportunityRequest(
             original.getServiceCategory().getCategoryId(),
             original.getCustomerAddress().getAddressId(),
             original.getTitle(),
             original.getDescription(),
             original.getMinimumBudget(),
             original.getMaximumBudget(),
             request.preferredDate(),
             request.preferredTimeSlot()
     );

     validatePreferredSchedule(validationRequest);

     Opportunity reposted = new Opportunity();

     reposted.setCustomerProfile(customer);
     reposted.setServiceCategory(original.getServiceCategory());
     reposted.setCustomerAddress(original.getCustomerAddress());

     reposted.setTitle(original.getTitle());
     reposted.setDescription(original.getDescription());

     reposted.setMinimumBudget(original.getMinimumBudget());
     reposted.setMaximumBudget(original.getMaximumBudget());

     reposted.setPreferredDate(request.preferredDate());
     reposted.setPreferredTimeSlot(request.preferredTimeSlot());

     /*
      * Preserve the original location snapshot.
      * Do not silently replace it with a subsequently
      * edited saved address.
      */
     reposted.setAddressLine(original.getAddressLine());
     reposted.setLandmark(original.getLandmark());
     reposted.setLocality(original.getLocality());
     reposted.setCity(original.getCity());
     reposted.setState(original.getState());
     reposted.setPincode(original.getPincode());
     reposted.setLatitude(original.getLatitude());
     reposted.setLongitude(original.getLongitude());

     /*
      * This is a new opportunity.
      * It has no selected worker and no inherited interests.
      */
     reposted.setStatus(OpportunityStatus.OPEN);

     return toOpportunityResponse(
             opportunityRepository.save(reposted)
     );
 }

    // =====================================================
    // WORKER: LOCAL OPPORTUNITY FEED
    // =====================================================

    @Override
    @Transactional
    public List<OpportunityResponse> getWorkerOpportunityFeed(Long userId) {

        opportunityExpiryService.expireOverdueOpenOpportunities();

        WorkerProfile worker = getWorker(userId);

        if (worker.getCity() == null || worker.getCity().isBlank()) {
            throw conflict("Please update your worker profile city");
        }

        List<Long> categoryIds = mappingRepository
                .findActiveCategoryIdsByWorkerId(
                        worker.getWorkerProfileId());

        if (categoryIds.isEmpty()) {
            return List.of();
        }

        return opportunityRepository
                .findByStatusAndCityIgnoreCaseAndServiceCategory_CategoryIdInOrderByCreatedAtDesc(
                        OpportunityStatus.OPEN,
                        worker.getCity(),
                        categoryIds)
                .stream()
                .map(opportunity -> toOpportunityResponse(opportunity, false))
                .toList();
    }

    // =====================================================
    // WORKER: VIEW OPPORTUNITY DETAILS
    // =====================================================

    @Override
    @Transactional
    public OpportunityResponse getWorkerOpportunity(
            Long userId,
            Long opportunityId) {

        opportunityExpiryService.expireOverdueOpenOpportunities();

        WorkerProfile worker = getWorker(userId);

        Opportunity opportunity = getWorkerEligibleOpportunity(
                worker,
                opportunityId);

        return toOpportunityResponse(opportunity, false);
    }

    // =====================================================
    // WORKER: EXPRESS INTEREST
    // =====================================================

    @Override
    @Transactional
    public OpportunityInterestResponse expressInterest(
            Long userId,
            Long opportunityId,
            OpportunityInterestRequest request) {

        opportunityExpiryService.expireOverdueOpenOpportunities();

        WorkerProfile worker = getWorker(userId);

        Opportunity opportunity = getWorkerEligibleOpportunity(
                worker,
                opportunityId);

        if (opportunity.getStatus() != OpportunityStatus.OPEN) {
            throw conflict("This opportunity is no longer open");
        }

        if (interestRepository
                .findByOpportunity_OpportunityIdAndWorkerProfile_WorkerProfileId(
                        opportunityId,
                        worker.getWorkerProfileId())
                .isPresent()) {

            throw conflict("You have already expressed interest");
        }

        OpportunityInterest interest = new OpportunityInterest();

        interest.setOpportunity(opportunity);
        interest.setWorkerProfile(worker);

        interest.setMessage(
                request == null || request.message() == null
                        ? null
                        : request.message().trim());

        interest.setStatus(OpportunityInterestStatus.PENDING);

        OpportunityInterest saved = interestRepository.save(interest);
        publishInterestNotification(
                saved.getOpportunity().getCustomerProfile().getUser()
                        .getUserId(),
                saved,
                "Worker response received",
                saved.getWorkerProfile().getUser().getFullName()
                        + " expressed interest in your posted job.",
                "submitted");
        return toInterestResponse(saved);
    }

    // =====================================================
    // WORKER: VIEW OWN INTERESTS
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public List<OpportunityInterestResponse> getWorkerInterests(Long userId) {

        WorkerProfile worker = getWorker(userId);

        return interestRepository
                .findByWorkerProfile_WorkerProfileIdOrderByCreatedAtDesc(
                        worker.getWorkerProfileId())
                .stream()
                .map(this::toInterestResponse)
                .toList();
    }

    // =====================================================
    // OWNERSHIP CHECK
    // =====================================================

    private Opportunity getCustomerOwnedOpportunity(
            Long opportunityId,
            Long profileId) {

        return opportunityRepository
                .findByOpportunityIdAndCustomerProfile_ProfileId(
                        opportunityId,
                        profileId)
                .orElseThrow(() -> notFound("Opportunity not found"));
    }

    // =====================================================
    // WORKER ELIGIBILITY CHECK
    // =====================================================

    private Opportunity getWorkerEligibleOpportunity(
            WorkerProfile worker,
            Long opportunityId) {

        Opportunity opportunity = opportunityRepository
                .findById(opportunityId)
                .orElseThrow(() -> notFound("Opportunity not found"));

        if (!OpportunityStatus.OPEN.equals(opportunity.getStatus())
                || worker.getCity() == null
                || !worker.getCity().equalsIgnoreCase(
                        opportunity.getCity())) {

            throw notFound("Opportunity not found");
        }

        List<Long> categoryIds = mappingRepository
                .findActiveCategoryIdsByWorkerId(
                        worker.getWorkerProfileId());

        if (!categoryIds.contains(
                opportunity.getServiceCategory().getCategoryId())) {

            throw notFound("Opportunity not found");
        }

        return opportunity;
    }

    // =====================================================
    // ADDRESS SNAPSHOT
    // =====================================================

    private void copyAddress(
            Opportunity opportunity,
            CustomerAddress address) {

        opportunity.setAddressLine(address.getAddressLine());
        opportunity.setLandmark(address.getLandmark());
        opportunity.setLocality(address.getLocality());
        opportunity.setCity(address.getCity());
        opportunity.setState(address.getState());
        opportunity.setPincode(address.getPincode());
        opportunity.setLatitude(address.getLatitude());
        opportunity.setLongitude(address.getLongitude());
    }

    // =====================================================
    // BUDGET VALIDATION
    // =====================================================

    private void validateBudget(OpportunityRequest request) {

        if (request.minimumBudget() != null
                && request.maximumBudget() != null
                && request.minimumBudget()
                        .compareTo(request.maximumBudget()) > 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Minimum budget cannot exceed maximum budget");
        }
    }

    // =====================================================
    // RESPONSE MAPPING
    // =====================================================

    private OpportunityResponse toOpportunityResponse(
            Opportunity opportunity) {

        return toOpportunityResponse(opportunity, true);
    }

    private OpportunityResponse toOpportunityResponse(
            Opportunity opportunity,
            boolean includePreciseAddress) {

        Booking booking = bookingRepository
                .findByOpportunity_OpportunityId(opportunity.getOpportunityId())
                .orElse(null);
        return new OpportunityResponse(
                opportunity.getOpportunityId(),
                opportunity.getCustomerProfile().getProfileId(),
                opportunity.getServiceCategory().getCategoryId(),
                opportunity.getServiceCategory().getCategoryName(),
                includePreciseAddress
                        ? opportunity.getCustomerAddress().getAddressId()
                        : null,
                opportunity.getTitle(),
                opportunity.getDescription(),
                opportunity.getMinimumBudget(),
                opportunity.getMaximumBudget(),
                opportunity.getPreferredDate(),
                opportunity.getPreferredTimeSlot(),
                includePreciseAddress ? opportunity.getAddressLine() : null,
                includePreciseAddress ? opportunity.getLandmark() : null,
                includePreciseAddress ? opportunity.getLocality() : null,
                opportunity.getCity(),
                includePreciseAddress ? opportunity.getState() : null,
                includePreciseAddress ? opportunity.getPincode() : null,
                includePreciseAddress ? opportunity.getLatitude() : null,
                includePreciseAddress ? opportunity.getLongitude() : null,
                opportunity.getStatus(),
                interestRepository.countByOpportunity_OpportunityId(
                        opportunity.getOpportunityId()),
                opportunity.getCreatedAt(),
                opportunity.getUpdatedAt(),
                opportunity.getSelectedWorkerProfile() == null
                        ? null
                        : opportunity.getSelectedWorkerProfile().getWorkerProfileId(),
                booking == null ? null : booking.getBookingId(),
                getWorkflowStatus(opportunity, booking)
        );
    }

    private String getWorkflowStatus(Opportunity opportunity, Booking booking) {
        if (opportunity.getStatus() != OpportunityStatus.FILLED) {
            return opportunity.getStatus().name();
        }
        if (booking == null) {
            return "WORKER_SELECTED";
        }
        if (booking.getBookingStatus() == BookingStatus.CANCELLED
                || booking.getBookingStatus() == BookingStatus.REJECTED) {
            return "BOOKING_" + booking.getBookingStatus().name();
        }
        Inspection inspection = inspectionRepository
                .findByBooking_BookingId(booking.getBookingId())
                .orElse(null);
        if (inspection == null) {
            return "INSPECTION_SCHEDULED";
        }
        if (inspection.getInspectionStatus() == InspectionStatus.CANCELLED) {
            return "INSPECTION_CANCELLED";
        }
        if (inspection.getInspectionStatus() != InspectionStatus.COMPLETED) {
            return inspection.getInspectionStatus().name();
        }
        Quotation quotation = quotationRepository
                .findTopByInspection_InspectionIdOrderByRevisionNumberDesc(
                        inspection.getInspectionId())
                .orElse(null);
        if (quotation == null) {
            return "AWAITING_QUOTATION";
        }
        if (quotation.getQuotationStatus() != QuotationStatus.APPROVED) {
            return quotation.getQuotationStatus().name();
        }
        Job job = jobRepository.findByQuotation_QuotationId(
                quotation.getQuotationId()).orElse(null);
        if (job == null) {
            return "QUOTATION_APPROVED";
        }
        return job.getJobStatus() == JobStatus.COMPLETED
                ? "COMPLETED"
                : job.getJobStatus().name();
    }

    // =====================================================
    // INTEREST RESPONSE MAPPING
    // =====================================================

    private OpportunityInterestResponse toInterestResponse(
            OpportunityInterest interest) {

        WorkerProfile worker = interest.getWorkerProfile();
        Opportunity opportunity = interest.getOpportunity();
        Booking booking = bookingRepository
                .findByOpportunity_OpportunityId(opportunity.getOpportunityId())
                .orElse(null);

        return new OpportunityInterestResponse(
                interest.getInterestId(),
                opportunity.getOpportunityId(),
                opportunity.getTitle(),
                worker.getWorkerProfileId(),
                "Worker #" + worker.getWorkerProfileId(),
                worker.getProfession(),
                interest.getMessage(),
                interest.getStatus(),
                interest.getCreatedAt(),
                booking == null ? null : booking.getBookingId(),
                getWorkflowStatus(opportunity, booking)
        );
    }

    // =====================================================
    // COMMON EXCEPTION HELPERS
    // =====================================================

    private ResponseStatusException notFound(String message) {

        return new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                message);
    }

    private ResponseStatusException forbidden(String message) {

        return new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                message);
    }

    private ResponseStatusException conflict(String message) {

        return new ResponseStatusException(
                HttpStatus.CONFLICT,
                message);
    }

    // =====================================================
    // CUSTOMER: VIEW INTERESTED WORKERS
    // =====================================================

    @Override
    @Transactional
    public List<OpportunityInterestResponse> getCustomerOpportunityInterests(
            Long userId,
            Long opportunityId) {

        opportunityExpiryService.expireOverdueOpenOpportunities();

        CustomerProfile customer = getCustomer(userId);

        Opportunity opportunity = getCustomerOwnedOpportunity(
                opportunityId,
                customer.getProfileId());

        return interestRepository
                .findByOpportunity_OpportunityIdOrderByCreatedAtDesc(
                        opportunity.getOpportunityId())
                .stream()
                .map(this::toInterestResponse)
                .toList();
    }

    // =====================================================
    // CUSTOMER: ACCEPT WORKER INTEREST
    // =====================================================

    @Override
    @Transactional
    public OpportunityInterestResponse acceptOpportunityInterest(
            Long userId,
            Long opportunityId,
            Long interestId) {

        opportunityExpiryService.expireOverdueOpenOpportunities();

        CustomerProfile customer = getCustomer(userId);

        Opportunity opportunity = getCustomerOwnedOpportunity(
                opportunityId,
                customer.getProfileId());

        if (opportunity.getStatus() != OpportunityStatus.OPEN) {
            throw conflict("This opportunity is no longer open");
        }

        OpportunityInterest interest = interestRepository
                .findById(interestId)
                .orElseThrow(() -> notFound("Interest not found"));

        if (!interest.getOpportunity().getOpportunityId()
                .equals(opportunityId)) {

            throw notFound("Interest not found for this opportunity");
        }

        if (interest.getStatus() != OpportunityInterestStatus.PENDING) {
            throw conflict("This interest has already been processed");
        }

        WorkerProfile selectedWorker = interest.getWorkerProfile();

        int updated = opportunityRepository.assignWorkerIfOpen(
                opportunityId,
                customer.getProfileId(),
                selectedWorker);

        if (updated == 0) {
            throw conflict("Another worker has already been selected");
        }

        interest.setStatus(OpportunityInterestStatus.ACCEPTED);

        interestRepository.save(interest);
        publishInterestNotification(
                interest.getWorkerProfile().getUser().getUserId(),
                interest,
                "Your response was accepted",
                "The customer selected you for the posted job.",
                "accepted");

        // Reject all remaining pending interests.
        List<OpportunityInterest> remainingInterests =
                interestRepository
                        .findByOpportunity_OpportunityIdAndStatusOrderByCreatedAtDesc(
                                opportunityId,
                                OpportunityInterestStatus.PENDING);

        for (OpportunityInterest other : remainingInterests) {

            if (!other.getInterestId().equals(interestId)) {
                other.setStatus(OpportunityInterestStatus.REJECTED);
            }
        }

        interestRepository.saveAll(remainingInterests);

        return toInterestResponse(interest);
    }

    // =====================================================
    // CUSTOMER: REJECT WORKER INTEREST
    // =====================================================

    @Override
    @Transactional
    public OpportunityInterestResponse rejectOpportunityInterest(
            Long userId,
            Long opportunityId,
            Long interestId) {

        opportunityExpiryService.expireOverdueOpenOpportunities();

        CustomerProfile customer = getCustomer(userId);

        Opportunity opportunity = getCustomerOwnedOpportunity(
                opportunityId,
                customer.getProfileId());

        OpportunityInterest interest = interestRepository
                .findById(interestId)
                .orElseThrow(() -> notFound("Interest not found"));

        if (!interest.getOpportunity().getOpportunityId()
                .equals(opportunityId)) {

            throw notFound("Interest not found for this opportunity");
        }

        if (opportunity.getStatus() != OpportunityStatus.OPEN) {
            throw conflict("Only open opportunities can process rejections");
        }

        if (interest.getStatus() != OpportunityInterestStatus.PENDING) {
            throw conflict("This interest has already been processed");
        }

        interest.setStatus(OpportunityInterestStatus.REJECTED);

        OpportunityInterest saved = interestRepository.save(interest);
        publishInterestNotification(
                saved.getWorkerProfile().getUser().getUserId(),
                saved,
                "Your response was declined",
                "The customer did not select your response for this job.",
                "rejected");
        return toInterestResponse(saved);
    }

    private void publishInterestNotification(
            Long recipientId,
            OpportunityInterest interest,
            String title,
            String message,
            String transition) {
        notificationEvents.publish(
                recipientId,
                title,
                message,
                NotificationType.OPPORTUNITY,
                "OPPORTUNITY",
                interest.getOpportunity().getOpportunityId(),
                "opportunity-interest:" + interest.getInterestId()
                        + ":" + transition + ":user:" + recipientId);
    }

    // =====================================================
    // PREFERRED DATE AND TIME VALIDATION
    // =====================================================

    private static final ZoneId BUSINESS_ZONE =
            ZoneId.of("Asia/Kolkata");

    private void validatePreferredSchedule(
            OpportunityRequest request) {

        LocalDate preferredDate = request.preferredDate();

        String timeSlot = request.preferredTimeSlot();

        // No date means flexible scheduling.
        if (preferredDate == null) {

            if (timeSlot != null && !timeSlot.isBlank()) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Select a preferred date before choosing a time slot"
                );
            }

            return;
        }

        LocalDateTime now =
                LocalDateTime.now(BUSINESS_ZONE);

        LocalDate today = now.toLocalDate();

        // Reject dates in the past.
        if (preferredDate.isBefore(today)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Preferred service date cannot be in the past"
            );
        }

        // Reject time slots that have already started.
        if (preferredDate.equals(today)
                && timeSlot != null
                && !timeSlot.isBlank()) {

            try {

                String[] times = timeSlot.split("-", 2);

                if (times.length != 2) {
                    throw new IllegalArgumentException();
                }

                LocalTime slotStart =
                        LocalTime.parse(times[0]);

                LocalDateTime slotStartDateTime =
                        preferredDate.atTime(slotStart);

                if (!slotStartDateTime.isAfter(now)) {

                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Please select a future time slot"
                    );
                }

            } catch (DateTimeParseException
                    | IllegalArgumentException exception) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid preferred time slot"
                );
            }
        }
    }
}
