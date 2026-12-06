package com.example.demo.serviceimpl;

import java.time.LocalDateTime;
import java.time.ZoneId;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.InspectionRequest;
import com.example.demo.dto.InspectionResponse;
import com.example.demo.entity.AccountStatus;
import com.example.demo.entity.Booking;
import com.example.demo.entity.BookingStatus;
import com.example.demo.entity.CustomerProfile;
import com.example.demo.entity.IdentityVerificationStatus;
import com.example.demo.entity.Inspection;
import com.example.demo.entity.InspectionStatus;
import com.example.demo.entity.Role;
import com.example.demo.entity.SkillVerificationStatus;
import com.example.demo.entity.User;
import com.example.demo.entity.WorkerProfile;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.CustomerProfileRepository;
import com.example.demo.service.NotificationEventPublisher;
import com.example.demo.entity.NotificationType;
import com.example.demo.repository.InspectionRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WorkerProfileRepository;
import com.example.demo.service.InspectionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
@Service
@Transactional
public class InspectionServiceImpl implements InspectionService {

    private static final ZoneId BUSINESS_ZONE =
            ZoneId.of("Asia/Kolkata");

    private final InspectionRepository inspectionRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final WorkerProfileRepository workerProfileRepository;
    private final CustomerProfileRepository customerProfileRepository;
    private final NotificationEventPublisher notificationEvents;

    public InspectionServiceImpl(
            InspectionRepository inspectionRepository,
            BookingRepository bookingRepository,
            UserRepository userRepository,
            WorkerProfileRepository workerProfileRepository,
            CustomerProfileRepository customerProfileRepository,
            NotificationEventPublisher notificationEvents) {

        this.inspectionRepository = inspectionRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.workerProfileRepository = workerProfileRepository;
        this.customerProfileRepository = customerProfileRepository;
        this.notificationEvents = notificationEvents;
    }

    // 1. CREATE INSPECTION

    @Override
    public InspectionResponse createInspection(
            Long userId,
            Long bookingId) {

        validateId(bookingId, "booking");

        WorkerProfile worker = getActiveWorkerProfile(userId);

        Booking booking = bookingRepository
                .findByBookingIdAndWorkerProfile_WorkerProfileId(
                        bookingId,
                        worker.getWorkerProfileId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Booking not found"));

        if (booking.getBookingStatus() != BookingStatus.ACCEPTED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Inspection can only be created for accepted bookings");
        }

        if (inspectionRepository.existsByBooking_BookingId(bookingId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An inspection already exists for this booking");
        }

        Inspection inspection = new Inspection();
        inspection.setBooking(booking);
        inspection.setInspectionStatus(InspectionStatus.SCHEDULED);

        Inspection saved = inspectionRepository.saveAndFlush(inspection);
        publishToCustomer(saved, "Inspection scheduled",
                "The Worker scheduled an inspection for booking #"
                        + booking.getBookingId(),
                "inspection:" + saved.getInspectionId() + ":scheduled");
        return convertToResponse(saved);
    }

    // 2. START INSPECTION

    @Override
    public InspectionResponse startInspection(
            Long userId,
            Long inspectionId) {

        validateId(inspectionId, "inspection");

        WorkerProfile worker = getActiveWorkerProfile(userId);

        Inspection inspection = getWorkerOwnedInspection(
                inspectionId,
                worker.getWorkerProfileId());

        if (inspection.getInspectionStatus() != InspectionStatus.SCHEDULED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only scheduled inspections can be started");
        }

        if (inspection.getBooking().getBookingStatus()
                != BookingStatus.ACCEPTED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "The booking is not eligible for inspection");
        }

        inspection.setInspectionStatus(InspectionStatus.IN_PROGRESS);
        inspection.setStartedAt(LocalDateTime.now(BUSINESS_ZONE));

        Inspection saved = inspectionRepository.saveAndFlush(inspection);
        publishToCustomer(saved, "Inspection started",
                "The Worker has started inspection #"
                        + saved.getInspectionId() + ".",
                "inspection:" + saved.getInspectionId() + ":started");
        return convertToResponse(saved);
    }

    // 3. COMPLETE INSPECTION

    @Override
    public InspectionResponse completeInspection(
            Long userId,
            Long inspectionId,
            InspectionRequest request) {

        validateId(inspectionId, "inspection");

        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Inspection details are required");
        }

        WorkerProfile worker = getActiveWorkerProfile(userId);

        Inspection inspection = getWorkerOwnedInspection(
                inspectionId,
                worker.getWorkerProfileId());

        if (inspection.getInspectionStatus()
                != InspectionStatus.IN_PROGRESS) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only in-progress inspections can be completed");
        }

        validateText(request.getInspectionFindings(), 3000,
                "Inspection findings");

        validateText(request.getDiagnosis(), 2000,
                "Diagnosis");

        validateText(request.getRecommendedWork(), 2000,
                "Recommended work");

        validateOptionalText(request.getAdditionalNotes(), 2000,
                "Additional notes");

        inspection.setInspectionFindings(
                request.getInspectionFindings().trim());

        inspection.setDiagnosis(
                request.getDiagnosis().trim());

        inspection.setRecommendedWork(
                request.getRecommendedWork().trim());

        inspection.setAdditionalNotes(
                request.getAdditionalNotes() == null
                        ? null
                        : request.getAdditionalNotes().trim());

        inspection.setInspectionStatus(InspectionStatus.COMPLETED);
        inspection.setCompletedAt(LocalDateTime.now(BUSINESS_ZONE));

        Inspection saved = inspectionRepository.saveAndFlush(inspection);
        publishToCustomer(saved, "Inspection completed",
                "Inspection #" + saved.getInspectionId()
                        + " is complete. Review the findings and quotation.",
                "inspection:" + saved.getInspectionId() + ":completed");
        return convertToResponse(saved);
    }

    private void publishToCustomer(
            Inspection inspection,
            String title,
            String message,
            String eventKey) {
        notificationEvents.publish(
                inspection.getBooking().getCustomerProfile()
                        .getUser().getUserId(),
                title,
                message,
                NotificationType.INSPECTION,
                "INSPECTION",
                inspection.getInspectionId(),
                eventKey);
    }

    // 4. GET WORKER INSPECTION

    @Override
    @Transactional(readOnly = true)
    public InspectionResponse getWorkerInspection(
            Long userId,
            Long inspectionId) {

        validateId(inspectionId, "inspection");

        WorkerProfile worker = getWorkerProfileForRead(userId);

        Inspection inspection = getWorkerOwnedInspection(
                inspectionId,
                worker.getWorkerProfileId());

        return convertToResponse(inspection);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InspectionResponse> getWorkerInspectionHistory(
            Long userId,
            int page,
            int size) {

        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page number cannot be negative");
        }

        if (size < 1 || size > 50) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be between 1 and 50");
        }

        WorkerProfile worker = getWorkerProfileForRead(userId);
        PageRequest pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt"));

        return inspectionRepository
                .findByBooking_WorkerProfile_WorkerProfileIdOrderByCreatedAtDesc(
                        worker.getWorkerProfileId(),
                        pageable)
                .map(this::convertToResponse);
    }

    // 5. GET CUSTOMER INSPECTION

    @Override
    @Transactional(readOnly = true)
    public InspectionResponse getCustomerInspection(
            Long userId,
            Long inspectionId) {

        validateId(inspectionId, "inspection");

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer account not found"));

        if (user.getRole() != Role.CUSTOMER
                || user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only active customers can access inspections");
        }

        CustomerProfile customer = customerProfileRepository
                .findByUserUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer profile not found"));

        Inspection inspection = inspectionRepository
                .findByInspectionIdAndBooking_CustomerProfile_ProfileId(
                        inspectionId,
                        customer.getProfileId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Inspection not found"));

        return convertToResponse(inspection);
    }
    
 // 6. GET CUSTOMER INSPECTION HISTORY

    @Override
    @Transactional(readOnly = true)
    public Page<InspectionResponse> getCustomerInspectionHistory(
            Long userId,
            int page,
            int size) {

        validateId(userId, "customer");

        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page number cannot be negative");
        }

        if (size < 1 || size > 50) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be between 1 and 50");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer account not found"));

        if (user.getRole() != Role.CUSTOMER
                || user.getAccountStatus() != AccountStatus.ACTIVE) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only active customers can access inspections");
        }

        CustomerProfile customer = customerProfileRepository
                .findByUserUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer profile not found"));

        PageRequest pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        Page<Inspection> inspections =
                inspectionRepository
                        .findByBooking_CustomerProfile_ProfileIdOrderByCreatedAtDesc(
                                customer.getProfileId(),
                                pageable
                        );

        return inspections.map(this::convertToResponse);
    }

    // HELPERS

    private WorkerProfile getActiveWorkerProfile(Long userId) {
        WorkerProfile worker = getWorkerProfileForRead(userId);

        if (worker.getIdentityVerificationStatus()
                != IdentityVerificationStatus.VERIFIED) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Worker identity verification is incomplete");
        }

        if (worker.getSkillVerificationStatus()
                != SkillVerificationStatus.VERIFIED) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Worker skill verification is incomplete");
        }

        return worker;
    }

    private WorkerProfile getWorkerProfileForRead(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Worker account not found"));

        if (user.getRole() != Role.WORKER
                || user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only active workers can manage inspections");
        }

        WorkerProfile worker = workerProfileRepository
                .findByUserUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Worker profile not found"));

        return worker;
    }

    private Inspection getWorkerOwnedInspection(
            Long inspectionId,
            Long workerProfileId) {

        return inspectionRepository
                .findByInspectionIdAndBooking_WorkerProfile_WorkerProfileId(
                        inspectionId,
                        workerProfileId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Inspection not found"));
    }

    private void validateId(Long id, String name) {
        if (id == null || id <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid " + name + " ID");
        }
    }

    private void validateText(
            String value,
            int maxLength,
            String fieldName) {

        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " is required");
        }

        if (value.trim().length() > maxLength) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " cannot exceed "
                            + maxLength + " characters");
        }
    }

    private void validateOptionalText(
            String value,
            int maxLength,
            String fieldName) {

        if (value != null && value.trim().length() > maxLength) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " cannot exceed "
                            + maxLength + " characters");
        }
    }

    private InspectionResponse convertToResponse(Inspection inspection) {

        Booking booking = inspection.getBooking();

        InspectionResponse response = new InspectionResponse(
                inspection.getInspectionId(),
                booking.getBookingId(),
                booking.getCustomerProfile().getProfileId(),
                booking.getWorkerProfile().getWorkerProfileId(),
                inspection.getInspectionStatus(),
                inspection.getInspectionFindings(),
                inspection.getDiagnosis(),
                inspection.getRecommendedWork(),
                inspection.getAdditionalNotes(),
                inspection.getStartedAt(),
                inspection.getCompletedAt(),
                inspection.getCreatedAt(),
                inspection.getUpdatedAt());
        response.setBookedServiceName(
                booking.getSpecialisationNameSnapshot());
        return response;
    }
}