package com.example.demo.serviceimpl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.QuotationRequest;
import com.example.demo.dto.QuotationResponse;
import com.example.demo.dto.QuotationChargeItemRequest;
import com.example.demo.dto.QuotationChargeItemResponse;
import com.example.demo.dto.QuotationMaterialBillResponse;

import com.example.demo.entity.AccountStatus;
import com.example.demo.entity.CustomerProfile;
import com.example.demo.entity.Inspection;
import com.example.demo.entity.InspectionStatus;
import com.example.demo.entity.Quotation;
import com.example.demo.entity.QuotationStatus;
import com.example.demo.entity.QuotationChargeItem;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.entity.WorkerProfile;
import com.example.demo.entity.IdentityVerificationStatus;
import com.example.demo.entity.SkillVerificationStatus;

import com.example.demo.repository.InspectionRepository;
import com.example.demo.repository.QuotationRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WorkerProfileRepository;
import com.example.demo.repository.CustomerProfileRepository;
import com.example.demo.repository.QuotationChargeItemRepository;
import com.example.demo.repository.QuotationMaterialBillRepository;

import com.example.demo.service.QuotationService;
import com.example.demo.service.NotificationEventPublisher;
import com.example.demo.entity.NotificationType;

@Service
@Transactional
public class QuotationServiceImpl implements QuotationService {

    private final QuotationRepository quotationRepository;
    private final InspectionRepository inspectionRepository;
    private final UserRepository userRepository;
    private final WorkerProfileRepository workerProfileRepository;
    private final CustomerProfileRepository customerProfileRepository;
    private final QuotationChargeItemRepository chargeItemRepository;
    private final QuotationMaterialBillRepository materialBillRepository;
    private final NotificationEventPublisher notificationEvents;

    public QuotationServiceImpl(
            QuotationRepository quotationRepository,
            InspectionRepository inspectionRepository,
            UserRepository userRepository,
            WorkerProfileRepository workerProfileRepository,
            CustomerProfileRepository customerProfileRepository,
            QuotationChargeItemRepository chargeItemRepository,
            QuotationMaterialBillRepository materialBillRepository,
            NotificationEventPublisher notificationEvents) {

        this.quotationRepository = quotationRepository;
        this.inspectionRepository = inspectionRepository;
        this.userRepository = userRepository;
        this.workerProfileRepository = workerProfileRepository;
        this.customerProfileRepository = customerProfileRepository;
        this.chargeItemRepository = chargeItemRepository;
        this.materialBillRepository = materialBillRepository;
        this.notificationEvents = notificationEvents;
    }

    // =========================================================
    // 1. CREATE INITIAL DRAFT QUOTATION
    // =========================================================

    @Override
    public QuotationResponse createDraftQuotation(
            Long userId,
            Long inspectionId,
            QuotationRequest request) {

        validateId(inspectionId, "inspection");

        WorkerProfile worker = getActiveWorkerProfile(userId);

        Inspection inspection = validateInspection(
                inspectionId, worker);
        ensureInspectionHasNoRejectedQuotation(inspection);

        List<Quotation> history =
        		quotationRepository
        	    .findByInspection_InspectionIdOrderByRevisionNumberDesc(inspectionId);

        if (!history.isEmpty()) {

            Quotation previous = history.get(0);

            QuotationStatus status =
                    previous.getQuotationStatus();

            if (status == QuotationStatus.DRAFT
                    || status == QuotationStatus.SUBMITTED
                    || status == QuotationStatus.REVISION_REQUESTED
                    || status == QuotationStatus.APPROVED) {

                throw conflict(
                        "A quotation already exists. Use the revision workflow where applicable");
            }
        }

        int revision = history.isEmpty()
                ? 1
                : history.get(0).getRevisionNumber() + 1;

        Quotation quotation = createDraft(
                inspection,
                revision,
                request);

        return convertToResponse(quotation);
    }

    // =========================================================
    // 2. GET WORKER QUOTATION
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public QuotationResponse getWorkerQuotation(
            Long userId,
            Long quotationId) {

        validateId(quotationId, "quotation");

        WorkerProfile worker = getWorkerProfileForRead(userId);

        Quotation quotation = getWorkerOwnedQuotation(
                worker, quotationId);

        return convertToResponse(quotation);
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuotationResponse> getWorkerQuotations(Long userId) {

        WorkerProfile worker = getWorkerProfileForRead(userId);

        return quotationRepository
                .findByInspection_Booking_WorkerProfile_WorkerProfileIdOrderByCreatedAtDesc(
                        worker.getWorkerProfileId())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // =========================================================
    // 3. UPDATE DRAFT QUOTATION
    // =========================================================

    @Override
    public QuotationResponse updateDraftQuotation(
            Long userId,
            Long quotationId,
            QuotationRequest request) {

        validateId(quotationId, "quotation");

        WorkerProfile worker =
                getActiveWorkerProfile(userId);

        Quotation quotation = getWorkerOwnedQuotation(
                worker, quotationId);
        ensureInspectionHasNoRejectedQuotation(
                quotation.getInspection());

        if (quotation.getQuotationStatus()
                != QuotationStatus.DRAFT) {

            throw conflict(
                    "Only draft quotations can be edited");
        }

        applyQuotationDetails(quotation, request);

        return convertToResponse(quotation);
    }

    // =========================================================
    // 4. SUBMIT QUOTATION
    // =========================================================

    @Override
    public QuotationResponse submitQuotation(
            Long userId,
            Long quotationId) {

        validateId(quotationId, "quotation");

        WorkerProfile worker =
                getActiveWorkerProfile(userId);

        Quotation quotation = getWorkerOwnedQuotation(
                worker, quotationId);
        ensureInspectionHasNoRejectedQuotation(
                quotation.getInspection());

        if (quotation.getQuotationStatus()
                != QuotationStatus.DRAFT) {

            throw conflict(
                    "Only draft quotations can be submitted");
        }

        if (quotation.getTotalAmount() == null
                || quotation.getTotalAmount()
                        .compareTo(BigDecimal.ZERO) < 0) {

            throw badRequest(
                    "Invalid quotation total");
        }

        quotation.setQuotationStatus(
                QuotationStatus.SUBMITTED);

        quotation.setSubmittedAt(
                LocalDateTime.now());

        quotationRepository.save(quotation);
        notifyCounterparty(quotation,
                quotation.getInspection().getBooking()
                        .getCustomerProfile().getUser().getUserId(),
                "Quotation submitted",
                "The Worker submitted a quotation for your inspection.",
                "submitted");

        return convertToResponse(quotation);
    }

    // =========================================================
    // 5. CUSTOMER VIEW QUOTATION
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public QuotationResponse getCustomerQuotation(
            Long userId,
            Long quotationId) {

        validateId(quotationId, "quotation");

        CustomerProfile customer =
                getActiveCustomerProfile(userId);

        Quotation quotation = getCustomerOwnedQuotation(
                customer, quotationId);
        
        if (quotation.getQuotationStatus() == QuotationStatus.DRAFT) {
            throw notFound("Quotation not found");
        }

        return convertToResponse(quotation);
    }

    // =========================================================
    // 6. CUSTOMER QUOTATION HISTORY
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public List<QuotationResponse> getCustomerQuotationHistory(
            Long userId,
            Long inspectionId) {

        validateId(inspectionId, "inspection");

        CustomerProfile customer =
                getActiveCustomerProfile(userId);

        Inspection inspection = inspectionRepository
                .findByInspectionIdAndBooking_CustomerProfile_ProfileId(
                        inspectionId,
                        customer.getProfileId())
                .orElseThrow(() ->
                        notFound("Inspection not found"));

        List<Quotation> quotations =
                quotationRepository
                        .findByInspection_InspectionIdOrderByRevisionNumberDesc(
                                inspection.getInspectionId());

        return quotations.stream()
                .filter(quotation ->
                        quotation.getQuotationStatus() != QuotationStatus.DRAFT)
                .map(this::convertToResponse)
                .toList();
    }

    // =========================================================
    // 7. CUSTOMER APPROVES QUOTATION
    // =========================================================

    @Override
    public QuotationResponse approveQuotation(
            Long userId,
            Long quotationId) {

        CustomerProfile customer =
                getActiveCustomerProfile(userId);

        Quotation quotation = getCustomerOwnedQuotation(
                customer, quotationId);

        if (quotation.getQuotationStatus()
                != QuotationStatus.SUBMITTED) {

            throw conflict(
                    "Only submitted quotations can be approved");
        }

        quotation.setQuotationStatus(
                QuotationStatus.APPROVED);

        quotation.setCustomerDecisionAt(
                LocalDateTime.now());

        quotation.setCustomerDecisionUserId(userId);

        quotation.setCustomerDecisionNote(
                "Quotation approved by customer");

        quotationRepository.save(quotation);
        notifyCounterparty(quotation,
                quotation.getInspection().getBooking()
                        .getWorkerProfile().getUser().getUserId(),
                "Quotation approved",
                "The customer approved your quotation.",
                "approved");

        return convertToResponse(quotation);
    }

    // =========================================================
    // 8. CUSTOMER REJECTS QUOTATION
    // =========================================================

    @Override
    public QuotationResponse rejectQuotation(
            Long userId,
            Long quotationId,
            String reason) {

        CustomerProfile customer =
                getActiveCustomerProfile(userId);

        Quotation quotation = getCustomerOwnedQuotation(
                customer, quotationId);

        if (quotation.getQuotationStatus()
                != QuotationStatus.SUBMITTED) {

            throw conflict(
                    "Only submitted quotations can be rejected");
        }

        validateOptionalText(
                reason, 1000, "Rejection reason");

        quotation.setQuotationStatus(
                QuotationStatus.REJECTED);

        quotation.setCustomerDecisionAt(
                LocalDateTime.now());

        quotation.setCustomerDecisionUserId(userId);

        quotation.setCustomerDecisionNote(
                reason == null || reason.isBlank()
                        ? "Quotation rejected by customer"
                        : reason.trim());

        quotationRepository.save(quotation);
        notifyCounterparty(quotation,
                quotation.getInspection().getBooking()
                        .getWorkerProfile().getUser().getUserId(),
                "Quotation rejected",
                "The customer rejected your quotation.",
                "rejected");

        return convertToResponse(quotation);
    }

    // =========================================================
    // 9. CUSTOMER REQUESTS REVISION
    // =========================================================

    @Override
    public QuotationResponse requestQuotationRevision(
            Long userId,
            Long quotationId,
            String reason) {

        CustomerProfile customer =
                getActiveCustomerProfile(userId);

        Quotation quotation = getCustomerOwnedQuotation(
                customer, quotationId);

        if (quotation.getQuotationStatus()
                != QuotationStatus.SUBMITTED) {

            throw conflict(
                    "Only submitted quotations can be revised");
        }

        validateRequiredText(
                reason, 1000, "Revision reason");

        quotation.setQuotationStatus(
                QuotationStatus.REVISION_REQUESTED);

        quotation.setRevisionRequestedAt(
                LocalDateTime.now());

        quotation.setRevisionRequestReason(
                reason.trim());

        quotation.setCustomerDecisionAt(
                LocalDateTime.now());

        quotation.setCustomerDecisionUserId(userId);

        quotation.setCustomerDecisionNote(
                reason.trim());

        quotationRepository.save(quotation);
        notifyCounterparty(quotation,
                quotation.getInspection().getBooking()
                        .getWorkerProfile().getUser().getUserId(),
                "Quotation revision requested",
                "The customer asked you to revise your quotation.",
                "revision-requested");

        return convertToResponse(quotation);
    }

    private void notifyCounterparty(
            Quotation quotation,
            Long recipientUserId,
            String title,
            String message,
            String transition) {
        notificationEvents.publish(
                recipientUserId,
                title,
                message,
                NotificationType.QUOTATION,
                "QUOTATION",
                quotation.getQuotationId(),
                "quotation:" + quotation.getQuotationId() + ":" + transition);
    }

    // =========================================================
    // 10. WORKER CREATES NEXT REVISION
    // =========================================================

    @Override
    public QuotationResponse createNextRevision(
            Long userId,
            Long quotationId,
            QuotationRequest request) {

        validateId(quotationId, "quotation");

        WorkerProfile worker =
                getActiveWorkerProfile(userId);

        Quotation previous = getWorkerOwnedQuotation(
                worker, quotationId);
        ensureInspectionHasNoRejectedQuotation(
                previous.getInspection());

        if (previous.getQuotationStatus()
                != QuotationStatus.REVISION_REQUESTED) {

            throw conflict(
                    "A new revision can only be created after the customer requests revision");
        }

        Long inspectionId =
                previous.getInspection().getInspectionId();

        List<Quotation> history =
        		quotationRepository
        	    .findByInspection_InspectionIdOrderByRevisionNumberDesc(inspectionId);
        Quotation latest =
                history.isEmpty() ? null : history.get(0);

        if (latest == null
                || !latest.getQuotationId().equals(quotationId)) {

            throw conflict(
                    "Only the latest quotation can be revised");
        }

        int nextRevision =
                previous.getRevisionNumber() + 1;

        // IMPORTANT:
        // createDraft now returns a Quotation entity.
        Quotation newQuotation = createDraft(
                previous.getInspection(),
                nextRevision,
                request);

        previous.setQuotationStatus(
                QuotationStatus.SUPERSEDED);

        quotationRepository.save(previous);

        return convertToResponse(newQuotation);
    }

    // =========================================================
    // 11. COMMON DRAFT CREATION
    // =========================================================

    private Quotation createDraft(
            Inspection inspection,
            int revision,
            QuotationRequest request) {

        Quotation quotation = new Quotation();

        quotation.setInspection(inspection);
        quotation.setRevisionNumber(revision);
        quotation.setCurrencyCode("INR");
        quotation.setQuotationStatus(
                QuotationStatus.DRAFT);

        applyQuotationDetails(quotation, request);

        return quotation;
    }

    // =========================================================
    // 12. APPLY QUOTATION DETAILS
    // =========================================================

    private void applyQuotationDetails(
            Quotation quotation,
            QuotationRequest request) {

        if (request == null) {
            throw badRequest(
                    "Quotation details are required");
        }

        validateAmount(
                request.getLabourCharges(),
                "Labour charges");

        validateAmount(
                request.getMaterialCharges(),
                "Material charges");

        validateAmount(
                request.getAdditionalCharges(),
                "Additional charges");

        validateRequiredText(
                request.getWorkDescription(),
                3000,
                "Work description");

        validateOptionalText(
                request.getTermsAndConditions(),
                2000,
                "Terms and conditions");

        BigDecimal labour =
                request.getLabourCharges()
                        .setScale(2, RoundingMode.UNNECESSARY);

        BigDecimal materials =
                request.getMaterialCharges()
                        .setScale(2, RoundingMode.UNNECESSARY);

        BigDecimal additional = BigDecimal.ZERO;

        if (request.getChargeItems() != null
                && !request.getChargeItems().isEmpty()) {

            for (QuotationChargeItemRequest item
                    : request.getChargeItems()) {

                if (item == null) {
                    throw badRequest(
                            "Invalid additional charge item");
                }

                validateRequiredText(
                        item.getDescription(),
                        150,
                        "Charge description");

                validateAmount(
                        item.getAmount(),
                        "Charge amount");

                additional = additional.add(
                        item.getAmount());
            }

            additional = additional.setScale(
                    2, RoundingMode.UNNECESSARY);

        } else {

            additional = request.getAdditionalCharges()
                    .setScale(2, RoundingMode.UNNECESSARY);
        }

        BigDecimal total = labour
                .add(materials)
                .add(additional)
                .setScale(2, RoundingMode.UNNECESSARY);

        quotation.setLabourCharges(labour);
        quotation.setMaterialCharges(materials);
        quotation.setAdditionalCharges(additional);
        quotation.setTotalAmount(total);

        quotation.setWorkDescription(
                request.getWorkDescription().trim());

        quotation.setTermsAndConditions(
                request.getTermsAndConditions() == null
                        ? null
                        : request.getTermsAndConditions().trim());

        /*
         * Persist the quotation first.
         * This ensures it has an ID before charge items
         * reference it through their ManyToOne relationship.
         */
        quotationRepository.saveAndFlush(quotation);

        // Replace previous draft charge items.
        chargeItemRepository.deleteByQuotation_QuotationId(
                quotation.getQuotationId());

        if (request.getChargeItems() != null) {

            for (QuotationChargeItemRequest item
                    : request.getChargeItems()) {

                QuotationChargeItem charge =
                        new QuotationChargeItem();

                charge.setQuotation(quotation);

                charge.setDescription(
                        item.getDescription().trim());

                charge.setAmount(
                        item.getAmount().setScale(
                                2, RoundingMode.UNNECESSARY));

                chargeItemRepository.save(charge);
            }
        }
    }

    // =========================================================
    // 13. GET WORKER-OWNED QUOTATION
    // =========================================================

    private Quotation getWorkerOwnedQuotation(
            WorkerProfile worker,
            Long quotationId) {

        return quotationRepository
                .findByQuotationIdAndInspection_Booking_WorkerProfile_WorkerProfileId(
                        quotationId,
                        worker.getWorkerProfileId())
                .orElseThrow(() ->
                        notFound("Quotation not found"));
    }

    // =========================================================
    // 14. GET CUSTOMER-OWNED QUOTATION
    // =========================================================

    private Quotation getCustomerOwnedQuotation(
            CustomerProfile customer,
            Long quotationId) {

        validateId(quotationId, "quotation");

        return quotationRepository
                .findByQuotationIdAndInspection_Booking_CustomerProfile_ProfileId(
                        quotationId,
                        customer.getProfileId())
                .orElseThrow(() ->
                        notFound("Quotation not found"));
    }

    // =========================================================
    // 15. WORKER VALIDATION
    // =========================================================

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

        validateId(userId, "user");

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        notFound("Worker account not found"));

        if (user.getRole() != Role.WORKER
                || user.getAccountStatus()
                        != AccountStatus.ACTIVE) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only active workers can manage quotations");
        }

        WorkerProfile worker = workerProfileRepository
                .findByUserUserId(userId)
                .orElseThrow(() ->
                        notFound("Worker profile not found"));

        return worker;
    }

    // =========================================================
    // 16. CUSTOMER VALIDATION
    // =========================================================

    private CustomerProfile getActiveCustomerProfile(Long userId) {

        validateId(userId, "user");

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        notFound("Customer account not found"));

        if (user.getRole() != Role.CUSTOMER
                || user.getAccountStatus()
                        != AccountStatus.ACTIVE) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only active customers can manage quotations");
        }

        return customerProfileRepository
                .findByUserUserId(userId)
                .orElseThrow(() ->
                        notFound("Customer profile not found"));
    }

    // =========================================================
    // 17. INSPECTION VALIDATION
    // =========================================================

    private Inspection validateInspection(
            Long inspectionId,
            WorkerProfile worker) {

        return inspectionRepository
                .findByInspectionIdAndBooking_WorkerProfile_WorkerProfileId(
                        inspectionId,
                        worker.getWorkerProfileId())
                .filter(inspection ->
                        inspection.getInspectionStatus()
                                == InspectionStatus.COMPLETED)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Completed worker-owned inspection not found"));
    }

    private void ensureInspectionHasNoRejectedQuotation(
            Inspection inspection) {
        boolean hasRejectedQuotation = quotationRepository
                .findByInspection_InspectionIdOrderByRevisionNumberDesc(
                        inspection.getInspectionId())
                .stream()
                .anyMatch(quotation ->
                        quotation.getQuotationStatus()
                                == QuotationStatus.REJECTED);
        if (hasRejectedQuotation) {
            throw conflict(
                    "Quotation creation is closed after customer rejection");
        }
    }

    // =========================================================
    // 18. RESPONSE MAPPING
    // =========================================================

    private QuotationResponse convertToResponse(
            Quotation quotation) {

        Inspection inspection = quotation.getInspection();

        QuotationResponse response =
                new QuotationResponse(
                        quotation.getQuotationId(),
                        inspection.getInspectionId(),
                        inspection.getBooking().getBookingId(),
                        quotation.getRevisionNumber(),
                        quotation.getLabourCharges(),
                        quotation.getMaterialCharges(),
                        quotation.getAdditionalCharges(),
                        quotation.getTotalAmount(),
                        quotation.getCurrencyCode(),
                        quotation.getWorkDescription(),
                        quotation.getTermsAndConditions(),
                        quotation.getQuotationStatus(),
                        quotation.getCreatedAt(),
                        quotation.getUpdatedAt());
        response.setBookedServiceName(
                inspection.getBooking().getSpecialisationNameSnapshot());

        response.setSubmittedAt(
                quotation.getSubmittedAt());

        response.setCustomerDecisionAt(
                quotation.getCustomerDecisionAt());

        response.setCustomerDecisionUserId(
                quotation.getCustomerDecisionUserId());

        response.setCustomerDecisionNote(
                quotation.getCustomerDecisionNote());

        response.setRevisionRequestedAt(
                quotation.getRevisionRequestedAt());

        response.setRevisionRequestReason(
                quotation.getRevisionRequestReason());

        List<QuotationChargeItemResponse> chargeResponses =
                chargeItemRepository
                        .findByQuotation_QuotationIdOrderByChargeItemIdAsc(
                                quotation.getQuotationId())
                        .stream()
                        .map(item ->
                                new QuotationChargeItemResponse(
                                        item.getChargeItemId(),
                                        item.getDescription(),
                                        item.getAmount()))
                        .toList();

        response.setChargeItems(chargeResponses);

        List<QuotationMaterialBillResponse> billResponses =
                materialBillRepository
                        .findByQuotation_QuotationIdOrderByUploadedAtAsc(
                                quotation.getQuotationId())
                        .stream()
                        .map(bill ->
                                new QuotationMaterialBillResponse(
                                        bill.getBillId(),
                                        bill.getDescription(),
                                        bill.getAmount(),
                                        bill.getOriginalFileName(),
                                        bill.getContentType(),
                                        bill.getUploadedAt()))
                        .toList();

        response.setMaterialBills(billResponses);

        return response;
    }

    // =========================================================
    // 19. VALIDATION HELPERS
    // =========================================================

    private void validateId(Long id, String fieldName) {

        if (id == null || id <= 0) {
            throw badRequest(
                    "Invalid " + fieldName + " ID");
        }
    }

    private void validateAmount(
            BigDecimal amount,
            String fieldName) {

        if (amount == null) {
            throw badRequest(
                    fieldName + " is required");
        }

        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw badRequest(
                    fieldName + " cannot be negative");
        }

        if (amount.scale() > 2) {
            throw badRequest(
                    fieldName
                    + " cannot have more than 2 decimal places");
        }

        if (amount.precision() - amount.scale() > 10) {
            throw badRequest(
                    fieldName + " is too large");
        }
    }

    private void validateRequiredText(
            String value,
            int maxLength,
            String fieldName) {

        if (value == null || value.isBlank()) {
            throw badRequest(
                    fieldName + " is required");
        }

        if (value.trim().length() > maxLength) {
            throw badRequest(
                    fieldName
                    + " cannot exceed "
                    + maxLength
                    + " characters");
        }
    }

    private void validateOptionalText(
            String value,
            int maxLength,
            String fieldName) {

        if (value != null
                && value.trim().length() > maxLength) {

            throw badRequest(
                    fieldName
                    + " cannot exceed "
                    + maxLength
                    + " characters");
        }
    }

    private ResponseStatusException badRequest(
            String message) {

        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                message);
    }

    private ResponseStatusException notFound(
            String message) {

        return new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                message);
    }

    private ResponseStatusException conflict(
            String message) {

        return new ResponseStatusException(
                HttpStatus.CONFLICT,
                message);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<QuotationResponse> getCustomerQuotations(Long userId) {

        CustomerProfile customer = getActiveCustomerProfile(userId);

        List<Quotation> quotations =
                quotationRepository
                        .findByInspection_Booking_CustomerProfile_ProfileIdOrderByCreatedAtDesc(
                                customer.getProfileId());

        return quotations.stream()
                .filter(quotation -> {
                    QuotationStatus status = quotation.getQuotationStatus();

                    return status != QuotationStatus.DRAFT
                            && status != QuotationStatus.SUPERSEDED;
                })
                .map(this::convertToResponse)
                .toList();
    }
}