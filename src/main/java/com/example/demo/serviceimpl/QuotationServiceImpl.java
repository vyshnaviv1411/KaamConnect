package com.example.demo.serviceimpl;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.QuotationRequest;
import com.example.demo.dto.QuotationResponse;
import com.example.demo.entity.AccountStatus;
import com.example.demo.entity.Inspection;
import com.example.demo.entity.InspectionStatus;
import com.example.demo.entity.Quotation;
import com.example.demo.entity.QuotationStatus;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.entity.WorkerProfile;
import com.example.demo.entity.IdentityVerificationStatus;
import com.example.demo.entity.SkillVerificationStatus;
import com.example.demo.repository.InspectionRepository;
import com.example.demo.repository.QuotationRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WorkerProfileRepository;
import com.example.demo.service.QuotationService;

@Service
@Transactional
public class QuotationServiceImpl implements QuotationService {

    private final QuotationRepository quotationRepository;
    private final InspectionRepository inspectionRepository;
    private final UserRepository userRepository;
    private final WorkerProfileRepository workerProfileRepository;

    public QuotationServiceImpl(
            QuotationRepository quotationRepository,
            InspectionRepository inspectionRepository,
            UserRepository userRepository,
            WorkerProfileRepository workerProfileRepository) {

        this.quotationRepository = quotationRepository;
        this.inspectionRepository = inspectionRepository;
        this.userRepository = userRepository;
        this.workerProfileRepository = workerProfileRepository;
    }

    // 1. CREATE DRAFT QUOTATION

    @Override
    public QuotationResponse createDraftQuotation(
            Long userId,
            Long inspectionId,
            QuotationRequest request) {

        validateId(inspectionId, "inspection");

        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quotation details are required");
        }

        WorkerProfile worker = getActiveWorkerProfile(userId);

        Inspection inspection = inspectionRepository
                .findByInspectionIdAndBooking_WorkerProfile_WorkerProfileId(
                        inspectionId,
                        worker.getWorkerProfileId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Inspection not found"));

        if (inspection.getInspectionStatus() != InspectionStatus.COMPLETED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quotation can only be created for completed inspections");
        }

        validateAmount(request.getLabourCharges(), "Labour charges");
        validateAmount(request.getMaterialCharges(), "Material charges");
        validateAmount(request.getAdditionalCharges(), "Additional charges");

        validateRequiredText(
                request.getWorkDescription(),
                3000,
                "Work description");

        validateOptionalText(
                request.getTermsAndConditions(),
                2000,
                "Terms and conditions");

        Quotation previousQuotation = quotationRepository
                .findTopByInspection_InspectionIdOrderByRevisionNumberDesc(
                        inspectionId)
                .orElse(null);

        int revisionNumber = 1;

        if (previousQuotation != null) {

            QuotationStatus previousStatus =
                    previousQuotation.getQuotationStatus();

            if (previousStatus == QuotationStatus.DRAFT
                    || previousStatus == QuotationStatus.SUBMITTED
                    || previousStatus == QuotationStatus.APPROVED) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "A draft, submitted or approved quotation already exists. "
                        + "A new revision is not currently allowed");
            }

            revisionNumber = previousQuotation.getRevisionNumber() + 1;
        }

        BigDecimal labour = request.getLabourCharges()
                .setScale(2, RoundingMode.UNNECESSARY);

        BigDecimal materials = request.getMaterialCharges()
                .setScale(2, RoundingMode.UNNECESSARY);

        BigDecimal additional = request.getAdditionalCharges()
                .setScale(2, RoundingMode.UNNECESSARY);

        BigDecimal total = labour
                .add(materials)
                .add(additional)
                .setScale(2, RoundingMode.UNNECESSARY);

        Quotation quotation = new Quotation();

        quotation.setInspection(inspection);
        quotation.setRevisionNumber(revisionNumber);

        quotation.setLabourCharges(labour);
        quotation.setMaterialCharges(materials);
        quotation.setAdditionalCharges(additional);
        quotation.setTotalAmount(total);

        quotation.setCurrencyCode("INR");

        quotation.setWorkDescription(
                request.getWorkDescription().trim());

        quotation.setTermsAndConditions(
                request.getTermsAndConditions() == null
                        ? null
                        : request.getTermsAndConditions().trim());

        quotation.setQuotationStatus(QuotationStatus.DRAFT);

        Quotation savedQuotation =
                quotationRepository.saveAndFlush(quotation);

        return convertToResponse(savedQuotation);
    }

    // 2. GET WORKER QUOTATION

    @Override
    @Transactional(readOnly = true)
    public QuotationResponse getWorkerQuotation(
            Long userId,
            Long quotationId) {

        validateId(quotationId, "quotation");

        WorkerProfile worker = getActiveWorkerProfile(userId);

        Quotation quotation = quotationRepository
                .findByQuotationIdAndInspection_Booking_WorkerProfile_WorkerProfileId(
                        quotationId,
                        worker.getWorkerProfileId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Quotation not found"));

        return convertToResponse(quotation);
    }

    // WORKER VALIDATION

    private WorkerProfile getActiveWorkerProfile(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Worker account not found"));

        if (user.getRole() != Role.WORKER
                || user.getAccountStatus() != AccountStatus.ACTIVE) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only active workers can manage quotations");
        }

        WorkerProfile worker = workerProfileRepository
                .findByUserUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Worker profile not found"));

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

    // VALIDATION HELPERS

    private void validateId(Long id, String fieldName) {

        if (id == null || id <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid " + fieldName + " ID");
        }
    }

    private void validateAmount(BigDecimal amount, String fieldName) {

        if (amount == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " is required");
        }

        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " cannot be negative");
        }

        if (amount.scale() > 2) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " cannot have more than 2 decimal places");
        }

        if (amount.precision() - amount.scale() > 10) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " is too large");
        }
    }

    private void validateRequiredText(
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
                    fieldName + " cannot exceed " + maxLength + " characters");
        }
    }

    private void validateOptionalText(
            String value,
            int maxLength,
            String fieldName) {

        if (value != null && value.trim().length() > maxLength) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " cannot exceed " + maxLength + " characters");
        }
    }

    // RESPONSE MAPPING

    private QuotationResponse convertToResponse(Quotation quotation) {

        Inspection inspection = quotation.getInspection();

        return new QuotationResponse(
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
    }
}