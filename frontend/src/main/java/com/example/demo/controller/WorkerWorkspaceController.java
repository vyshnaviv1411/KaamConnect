package com.example.demo.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.service.WorkerWorkspaceApiService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpSession;

@Controller
public class WorkerWorkspaceController {

    private static final long MAX_UPLOAD_BYTES = 5L * 1024 * 1024;
    private static final String DASHBOARD = "redirect:/worker/dashboard?tab=";

    private final WorkerWorkspaceApiService api;
    private final ObjectMapper objectMapper;

    public WorkerWorkspaceController(
            WorkerWorkspaceApiService api,
            ObjectMapper objectMapper) {
        this.api = api;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/worker/bookings/{bookingId}/accept")
    public String acceptBooking(
            @PathVariable Long bookingId,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("requests", redirect, "Booking accepted.",
                () -> api.acceptWorkerBooking(jwt(session), bookingId));
    }

    @PostMapping("/worker/bookings/{bookingId}/reject")
    public String rejectBooking(
            @PathVariable Long bookingId,
            @RequestParam String rejectionReason,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("requests", redirect, "Booking declined.",
                () -> api.rejectWorkerBooking(
                        jwt(session), bookingId, rejectionReason.trim()));
    }

    @PostMapping("/worker/bookings/{bookingId}/cancel")
    public String cancelBooking(
            @PathVariable Long bookingId,
            @RequestParam String cancellationReason,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("requests", redirect, "Booking cancelled.",
                () -> api.cancelWorkerBooking(
                        jwt(session), bookingId, cancellationReason.trim()));
    }

    @PostMapping("/worker/bookings/{bookingId}/reschedule")
    public String requestBookingReschedule(
            @PathVariable Long bookingId,
            @RequestParam String proposedStartDateTime,
            @RequestParam String proposedEndDateTime,
            @RequestParam String reason,
            HttpSession session,
            RedirectAttributes redirect) {
        Map<String, Object> request = Map.of(
                "proposedStartDateTime", proposedStartDateTime,
                "proposedEndDateTime", proposedEndDateTime,
                "reason", reason.trim());
        return perform("requests", redirect, "Rescheduling proposal sent.",
                () -> api.requestWorkerBookingReschedule(
                        jwt(session), bookingId, request));
    }

    @PostMapping("/worker/bookings/{bookingId}/reschedule/respond")
    public String respondToBookingReschedule(
            @PathVariable Long bookingId,
            @RequestParam boolean approved,
            @RequestParam(required = false) String responseReason,
            HttpSession session,
            RedirectAttributes redirect) {
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("approved", approved);
        request.put("responseReason", blankToNull(responseReason));
        return perform("requests", redirect,
                approved ? "Rescheduling proposal approved."
                        : "Rescheduling proposal declined.",
                () -> api.respondToCustomerBookingReschedule(
                        jwt(session), bookingId, request));
    }

    @PostMapping("/worker/bookings/{bookingId}/contact-sharing-consent")
    public String updateContactSharingConsent(
            @PathVariable Long bookingId,
            @RequestParam(defaultValue = "false") boolean consent,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("requests", redirect,
                consent ? "Your contact-sharing consent is enabled."
                        : "Your contact-sharing consent is revoked.",
                () -> api.updateWorkerContactSharingConsent(
                        jwt(session), bookingId, consent));
    }

    @PostMapping("/worker/inspections/bookings/{bookingId}")
    public String createInspection(
            @PathVariable Long bookingId,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("inspections", redirect, "Inspection created.",
                () -> api.createWorkerInspection(jwt(session), bookingId));
    }

    @PostMapping("/worker/inspections/{inspectionId}/start")
    public String startInspection(
            @PathVariable Long inspectionId,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("inspections", redirect, "Inspection started.",
                () -> api.startWorkerInspection(jwt(session), inspectionId));
    }

    @PostMapping("/worker/inspections/{inspectionId}/complete")
    public String completeInspection(
            @PathVariable Long inspectionId,
            @RequestParam String inspectionFindings,
            @RequestParam String diagnosis,
            @RequestParam String recommendedWork,
            @RequestParam(required = false) String additionalNotes,
            HttpSession session,
            RedirectAttributes redirect) {
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("inspectionFindings", inspectionFindings.trim());
        request.put("diagnosis", diagnosis.trim());
        request.put("recommendedWork", recommendedWork.trim());
        request.put("additionalNotes", blankToNull(additionalNotes));
        return perform("inspections", redirect, "Inspection completed.",
                () -> api.completeWorkerInspection(
                        jwt(session), inspectionId, request));
    }

    @PostMapping("/worker/quotations/inspections/{inspectionId}")
    public String createQuotationDraft(
            @PathVariable Long inspectionId,
            @RequestParam String labourCharges,
            @RequestParam String materialCharges,
            @RequestParam(required = false) String additionalCharges,
            @RequestParam String workDescription,
            @RequestParam(required = false) String termsAndConditions,
            @RequestParam(required = false) List<String> chargeItemDescription,
            @RequestParam(required = false) List<String> chargeItemAmount,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("quotations", redirect, "Quotation draft saved.",
                () -> api.createWorkerQuotationDraft(
                        jwt(session), inspectionId,
                        quotationRequest(
                                labourCharges, materialCharges,
                                additionalCharges, workDescription,
                                termsAndConditions, chargeItemDescription,
                                chargeItemAmount)));
    }

    @PostMapping("/worker/quotations/{quotationId}/draft")
    public String updateQuotationDraft(
            @PathVariable Long quotationId,
            @RequestParam String labourCharges,
            @RequestParam String materialCharges,
            @RequestParam(required = false) String additionalCharges,
            @RequestParam String workDescription,
            @RequestParam(required = false) String termsAndConditions,
            @RequestParam(required = false) List<String> chargeItemDescription,
            @RequestParam(required = false) List<String> chargeItemAmount,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("quotations", redirect, "Quotation draft updated.",
                () -> api.updateWorkerQuotationDraft(
                        jwt(session), quotationId,
                        quotationRequest(
                                labourCharges, materialCharges,
                                additionalCharges, workDescription,
                                termsAndConditions, chargeItemDescription,
                                chargeItemAmount)));
    }

    @PostMapping("/worker/quotations/{quotationId}/submit")
    public String submitQuotation(
            @PathVariable Long quotationId,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("quotations", redirect, "Quotation submitted.",
                () -> api.submitWorkerQuotation(jwt(session), quotationId));
    }

    @PostMapping("/worker/quotations/{quotationId}/revisions")
    public String createQuotationRevision(
            @PathVariable Long quotationId,
            @RequestParam String labourCharges,
            @RequestParam String materialCharges,
            @RequestParam(required = false) String additionalCharges,
            @RequestParam String workDescription,
            @RequestParam(required = false) String termsAndConditions,
            @RequestParam(required = false) List<String> chargeItemDescription,
            @RequestParam(required = false) List<String> chargeItemAmount,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("quotations", redirect,
                "Quotation revision draft created.",
                () -> api.createWorkerQuotationRevision(
                        jwt(session), quotationId,
                        quotationRequest(
                                labourCharges, materialCharges,
                                additionalCharges, workDescription,
                                termsAndConditions, chargeItemDescription,
                                chargeItemAmount)));
    }

    @PostMapping("/worker/jobs/quotations/{quotationId}")
    public String createJob(
            @PathVariable Long quotationId,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("active-jobs", redirect, "Job created.",
                () -> api.createWorkerJob(jwt(session), quotationId));
    }

    @PostMapping("/worker/jobs/{jobId}/start")
    public String startJob(
            @PathVariable Long jobId,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("active-jobs", redirect, "Job started.",
                () -> api.startWorkerJob(jwt(session), jobId));
    }

    @PostMapping("/worker/jobs/{jobId}/request-completion")
    public String requestJobCompletion(
            @PathVariable Long jobId,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("active-jobs", redirect,
                "Completion request submitted for customer review.",
                () -> api.requestWorkerJobCompletion(jwt(session), jobId));
    }

    @PostMapping("/worker/jobs/{jobId}/verify-otp")
    public String verifyJobOtp(
            @PathVariable Long jobId,
            @RequestParam String otp,
            HttpSession session,
            RedirectAttributes redirect) {
        if (otp == null || !otp.matches("[0-9]{6}")) {
            redirect.addFlashAttribute(
                    "workerError", "Enter the six-digit OTP shared by the customer.");
            return DASHBOARD + "active-jobs";
        }
        return perform("active-jobs", redirect,
                "Customer-provided completion OTP verified.",
                () -> api.verifyWorkerJobOtp(jwt(session), jobId, otp));
    }

    @PostMapping("/worker/jobs/{jobId}/payment-confirmation")
    public String confirmJobPayment(
            @PathVariable Long jobId,
            @RequestParam String paymentMethod,
            @RequestParam String amount,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("active-jobs", redirect,
                "Your offline payment confirmation was recorded. This is not gateway settlement.",
                () -> api.confirmWorkerJobPayment(
                        jwt(session), jobId,
                        paymentRequest(paymentMethod, amount)));
    }

    @PostMapping("/worker/jobs/bookings/{bookingId}/inspection-fee-payment")
    public String confirmInspectionFeePayment(
            @PathVariable Long bookingId,
            @RequestParam String paymentMethod,
            @RequestParam String amount,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("quotations", redirect,
                "Your offline inspection-fee confirmation was recorded. This is not gateway settlement.",
                () -> api.confirmWorkerInspectionFeePayment(
                        jwt(session), bookingId,
                        paymentRequest(paymentMethod, amount)));
    }

    @PostMapping("/worker/opportunities/{opportunityId}/interest")
    public String expressOpportunityInterest(
            @PathVariable Long opportunityId,
            @RequestParam(required = false) String message,
            HttpSession session,
            RedirectAttributes redirect) {
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("message", blankToNull(message));
        return perform("opportunities", redirect,
                "Interest submitted. The customer will review it.",
                () -> api.expressWorkerOpportunityInterest(
                        jwt(session), opportunityId, request));
    }

    @PostMapping("/worker/complaints/jobs/{jobId}")
    public String createComplaint(
            @PathVariable Long jobId,
            @RequestParam String subject,
            @RequestParam String description,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("reviews", redirect, "Complaint submitted.",
                () -> api.createWorkerComplaint(
                        jwt(session), jobId, Map.of(
                                "subject", subject.trim(),
                                "description", description.trim())));
    }

    @PostMapping("/worker/profile/account")
    public String updateAccount(
            @RequestParam String fullName,
            @RequestParam String phone,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("profile", redirect, "Personal details updated.",
                () -> {
                    api.updateUserProfile(jwt(session), Map.of(
                            "fullName", fullName.trim(),
                            "phone", phone.trim()));
                    session.setAttribute("KC_FULL_NAME", fullName.trim());
                });
    }

    @PostMapping("/worker/profile/professional")
    public String updateProfessionalProfile(
            @RequestParam String profession,
            @RequestParam String specialization,
            @RequestParam Integer experienceYears,
            @RequestParam String professionalDescription,
            @RequestParam String residentialAddress,
            @RequestParam String city,
            @RequestParam String locality,
            HttpSession session,
            RedirectAttributes redirect) {
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("profession", profession);
        request.put("specialization", specialization);
        request.put("experienceYears", experienceYears);
        request.put("professionalDescription", professionalDescription);
        request.put("residentialAddress", residentialAddress);
        request.put("city", city);
        request.put("locality", locality);
        return perform("profile", redirect, "Professional profile updated.",
                () -> api.updateWorkerProfile(jwt(session), request));
    }

    @PostMapping("/worker/profile/photo")
    public String uploadProfilePhoto(
            @RequestParam("file") MultipartFile file,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("profile", redirect, "Profile photo uploaded.", () -> {
            validateUpload(file, MAX_UPLOAD_BYTES,
                    "image/jpeg", "image/png");
            api.uploadProfilePhoto(
                    jwt(session),
                    file.getBytes(),
                    safeFilename(file),
                    file.getContentType());
        });
    }

    @PostMapping("/worker/profile/photo/delete")
    public String deleteProfilePhoto(
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("profile", redirect, "Profile photo removed.",
                () -> api.deleteProfilePhoto(jwt(session)));
    }

    @GetMapping("/worker/profile/photo")
    public ResponseEntity<byte[]> profilePhoto(HttpSession session) {
        try {
            ResponseEntity<byte[]> response =
                    api.getProfilePhoto(jwt(session));
            MediaType contentType = response.getHeaders().getContentType();
            return ResponseEntity.ok()
                    .contentType(contentType == null
                            ? MediaType.APPLICATION_OCTET_STREAM
                            : contentType)
                    .header(HttpHeaders.CACHE_CONTROL, "private, max-age=300")
                    .body(response.getBody());
        } catch (RestClientResponseException exception) {
            return ResponseEntity.status(exception.getStatusCode()).build();
        } catch (RestClientException exception) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).build();
        } catch (IllegalStateException exception) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @PostMapping("/worker/skills")
    public String addSkill(
            @RequestParam String skillName,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) Integer experienceYears,
            HttpSession session,
            RedirectAttributes redirect) {
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("skillName", skillName);
        request.put("description", blankToNull(description));
        request.put("experienceYears", experienceYears);
        return perform("services", redirect, "Skill added.",
                () -> api.addSkill(jwt(session), request));
    }

    @PostMapping("/worker/skills/{skillId}/delete")
    public String deleteSkill(
            @PathVariable Long skillId,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("services", redirect, "Skill removed.",
                () -> api.deleteSkill(jwt(session), skillId));
    }

    @PostMapping("/worker/qualifications")
    public String addQualification(
            @RequestParam String qualificationName,
            @RequestParam(required = false) String issuingOrganization,
            @RequestParam(required = false) Integer yearObtained,
            @RequestParam(required = false) String certificateReference,
            HttpSession session,
            RedirectAttributes redirect) {
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("qualificationName", qualificationName);
        request.put("issuingOrganization", blankToNull(issuingOrganization));
        request.put("yearObtained", yearObtained);
        request.put("certificateReference",
                blankToNull(certificateReference));
        return perform("services", redirect, "Qualification added.",
                () -> api.addQualification(jwt(session), request));
    }

    @PostMapping("/worker/qualifications/{qualificationId}/delete")
    public String deleteQualification(
            @PathVariable Long qualificationId,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("services", redirect, "Qualification removed.",
                () -> api.deleteQualification(jwt(session), qualificationId));
    }

    @PostMapping("/worker/services")
    public String addService(
            @RequestParam Long specialisationId,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("services", redirect, "Service added.",
                () -> api.addService(jwt(session), specialisationId));
    }

    @PostMapping("/worker/services/{mappingId}/deactivate")
    public String deactivateService(
            @PathVariable Long mappingId,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("services", redirect, "Service deactivated.",
                () -> api.deactivateService(jwt(session), mappingId));
    }

    @PostMapping("/worker/services/{mappingId}/reactivate")
    public String reactivateService(
            @PathVariable Long mappingId,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("services", redirect, "Service reactivated.",
                () -> api.reactivateService(jwt(session), mappingId));
    }

    @PostMapping("/worker/documents")
    public String uploadDocument(
            @RequestParam String documentType,
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String description,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("verification", redirect, "Document uploaded.", () -> {
            validateUpload(file, MAX_UPLOAD_BYTES,
                    "image/jpeg", "image/png", "application/pdf");
            api.uploadDocument(
                    jwt(session),
                    documentType,
                    file.getBytes(),
                    safeFilename(file),
                    file.getContentType(),
                    blankToNull(description));
        });
    }

    @PostMapping("/worker/documents/{documentId}/delete")
    public String deleteDocument(
            @PathVariable Long documentId,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("verification", redirect, "Document deleted.",
                () -> api.deleteDocument(jwt(session), documentId));
    }

    @GetMapping("/worker/documents/{documentId}/download")
    public ResponseEntity<byte[]> downloadDocument(
            @PathVariable Long documentId,
            HttpSession session) {
        try {
            ResponseEntity<byte[]> response =
                    api.downloadDocument(jwt(session), documentId);
            MediaType contentType = response.getHeaders().getContentType();
            String extension = extensionFor(contentType);
            return ResponseEntity.ok()
                    .contentType(contentType == null
                            ? MediaType.APPLICATION_OCTET_STREAM
                            : contentType)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            ContentDisposition.attachment()
                                    .filename("worker-document-" + documentId
                                            + extension)
                                    .build()
                                    .toString())
                    .body(response.getBody());
        } catch (RestClientResponseException exception) {
            return ResponseEntity.status(exception.getStatusCode()).build();
        } catch (RestClientException exception) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).build();
        } catch (IllegalStateException exception) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @PostMapping("/worker/service-areas")
    public String addServiceArea(
            @RequestParam String locality,
            @RequestParam String city,
            @RequestParam String state,
            @RequestParam String pincode,
            @RequestParam(required = false) String latitude,
            @RequestParam(required = false) String longitude,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("service-areas", redirect, "Service area added.",
                () -> api.addServiceArea(
                        jwt(session),
                        serviceAreaRequest(locality, city, state, pincode,
                                latitude, longitude)));
    }

    @PostMapping("/worker/service-areas/{serviceAreaId}")
    public String updateServiceArea(
            @PathVariable Long serviceAreaId,
            @RequestParam String locality,
            @RequestParam String city,
            @RequestParam String state,
            @RequestParam String pincode,
            @RequestParam(required = false) String latitude,
            @RequestParam(required = false) String longitude,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("service-areas", redirect, "Service area updated.",
                () -> api.updateServiceArea(
                        jwt(session),
                        serviceAreaId,
                        serviceAreaRequest(locality, city, state, pincode,
                                latitude, longitude)));
    }

    @PostMapping("/worker/service-areas/{serviceAreaId}/deactivate")
    public String deactivateServiceArea(
            @PathVariable Long serviceAreaId,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("service-areas", redirect, "Service area deactivated.",
                () -> api.deactivateServiceArea(jwt(session), serviceAreaId));
    }

    @PostMapping("/worker/service-areas/{serviceAreaId}/reactivate")
    public String reactivateServiceArea(
            @PathVariable Long serviceAreaId,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("service-areas", redirect, "Service area reactivated.",
                () -> api.reactivateServiceArea(jwt(session), serviceAreaId));
    }

    @PostMapping("/worker/travel-origin")
    public String saveTravelOrigin(
            @RequestParam String addressLine,
            @RequestParam(required = false) String landmark,
            @RequestParam String locality,
            @RequestParam String city,
            @RequestParam String state,
            @RequestParam String pincode,
            @RequestParam String latitude,
            @RequestParam String longitude,
            @RequestParam(required = false) String explanation,
            @RequestParam("proofFile") MultipartFile proofFile,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("travel", redirect,
                "Travel-origin change submitted for Admin review.",
                () -> {
                    Double parsedLatitude =
                            requiredDouble(latitude, "Latitude");
                    Double parsedLongitude =
                            requiredDouble(longitude, "Longitude");
                    if (!Double.isFinite(parsedLatitude)
                            || parsedLatitude < -90
                            || parsedLatitude > 90) {
                        throw new IllegalArgumentException(
                                "Latitude must be between -90 and 90.");
                    }
                    if (!Double.isFinite(parsedLongitude)
                            || parsedLongitude < -180
                            || parsedLongitude > 180) {
                        throw new IllegalArgumentException(
                                "Longitude must be between -180 and 180.");
                    }
                    validateUpload(proofFile, MAX_UPLOAD_BYTES,
                            "image/jpeg", "image/png", "application/pdf");
                    String token = jwt(session);
                    JsonNode proof = api.uploadDocument(
                            token,
                            "ADDRESS_PROOF",
                            proofFile.getBytes(),
                            safeFilename(proofFile),
                            proofFile.getContentType(),
                            blankToNull(explanation));
                    long proofDocumentId =
                            proof.path("documentId").asLong(0);
                    if (proofDocumentId <= 0) {
                        throw new IllegalStateException(
                                "The document service did not return the uploaded proof identifier.");
                    }
                    Map<String, Object> request = new LinkedHashMap<>();
                    request.put("addressLine", addressLine);
                    request.put("landmark", blankToNull(landmark));
                    request.put("locality", locality);
                    request.put("city", city);
                    request.put("state", state);
                    request.put("pincode", pincode);
                    request.put("latitude", parsedLatitude);
                    request.put("longitude", parsedLongitude);
                    request.put("proofDocumentId", proofDocumentId);
                    request.put("explanation", blankToNull(explanation));
                    api.submitTravelOriginRequest(token, request);
                });
    }

    @PostMapping("/worker/availability/status")
    public String updateAvailabilityStatus(
            @RequestParam boolean availableForWork,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("availability", redirect, "Availability updated.",
                () -> api.updateAvailabilityStatus(
                        jwt(session), availableForWork));
    }

    @PostMapping("/worker/availability/slot-settings")
    public String updateSlotSettings(
            @RequestParam int appointmentDurationMinutes,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("availability", redirect,
                "Appointment duration updated.",
                () -> api.updateSlotSettings(
                        jwt(session), appointmentDurationMinutes));
    }

    @PostMapping("/worker/availability/weekly-schedules")
    public String addWeeklySchedule(
            @RequestParam String dayOfWeek,
            @RequestParam String startTime,
            @RequestParam String endTime,
            HttpSession session,
            RedirectAttributes redirect) {
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("dayOfWeek", dayOfWeek);
        request.put("startTime", startTime);
        request.put("endTime", endTime);
        return perform("availability", redirect, "Working schedule added.",
                () -> api.addWeeklySchedule(jwt(session), request));
    }

    @PostMapping("/worker/availability/weekly-schedules/{scheduleId}")
    public String updateWeeklySchedule(
            @PathVariable Long scheduleId,
            @RequestParam String dayOfWeek,
            @RequestParam String startTime,
            @RequestParam String endTime,
            HttpSession session,
            RedirectAttributes redirect) {
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("dayOfWeek", dayOfWeek);
        request.put("startTime", startTime);
        request.put("endTime", endTime);
        return perform("availability", redirect, "Working schedule updated.",
                () -> api.updateWeeklySchedule(
                        jwt(session), scheduleId, request));
    }

    @PostMapping("/worker/availability/weekly-schedules/{scheduleId}/deactivate")
    public String deactivateWeeklySchedule(
            @PathVariable Long scheduleId,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("availability", redirect,
                "Working schedule deactivated.",
                () -> api.deactivateWeeklySchedule(jwt(session), scheduleId));
    }

    @PostMapping("/worker/availability/weekly-schedules/{scheduleId}/reactivate")
    public String reactivateWeeklySchedule(
            @PathVariable Long scheduleId,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("availability", redirect,
                "Working schedule reactivated.",
                () -> api.reactivateWeeklySchedule(jwt(session), scheduleId));
    }

    @PostMapping("/worker/availability/blocked-periods")
    public String addBlockedPeriod(
            @RequestParam String startDateTime,
            @RequestParam String endDateTime,
            @RequestParam(required = false) String reason,
            HttpSession session,
            RedirectAttributes redirect) {
        Map<String, Object> request = blockedPeriodRequest(
                startDateTime, endDateTime, reason);
        return perform("availability", redirect, "Blocked period added.",
                () -> api.addBlockedPeriod(jwt(session), request));
    }

    @PostMapping("/worker/availability/blocked-periods/{blockedPeriodId}")
    public String updateBlockedPeriod(
            @PathVariable Long blockedPeriodId,
            @RequestParam String startDateTime,
            @RequestParam String endDateTime,
            @RequestParam(required = false) String reason,
            HttpSession session,
            RedirectAttributes redirect) {
        Map<String, Object> request = blockedPeriodRequest(
                startDateTime, endDateTime, reason);
        return perform("availability", redirect, "Blocked period updated.",
                () -> api.updateBlockedPeriod(
                        jwt(session), blockedPeriodId, request));
    }

    @PostMapping("/worker/availability/blocked-periods/{blockedPeriodId}/deactivate")
    public String deactivateBlockedPeriod(
            @PathVariable Long blockedPeriodId,
            HttpSession session,
            RedirectAttributes redirect) {
        return perform("availability", redirect,
                "Blocked period deactivated.",
                () -> api.deactivateBlockedPeriod(
                        jwt(session), blockedPeriodId));
    }

    private String perform(
            String tab,
            RedirectAttributes redirect,
            String successMessage,
            WorkerAction action) {
        try {
            action.run();
            redirect.addFlashAttribute("workerSuccess", successMessage);
        } catch (RestClientResponseException exception) {
            redirect.addFlashAttribute(
                    "workerError", backendMessage(exception));
        } catch (RestClientException exception) {
            redirect.addFlashAttribute(
                    "workerError",
                    "Unable to reach KaamConnect. Please try again.");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            redirect.addFlashAttribute(
                    "workerError", exception.getMessage());
        } catch (IOException exception) {
            redirect.addFlashAttribute(
                    "workerError", "Unable to read the selected file.");
        }
        return DASHBOARD + tab;
    }

    private String backendMessage(RestClientResponseException exception) {
        String body = exception.getResponseBodyAsString();
        if (body != null && !body.isBlank()) {
            try {
                JsonNode error = objectMapper.readTree(body);
                for (String field : new String[] {
                        "message", "detail", "error" }) {
                    JsonNode value = error.get(field);
                    if (value != null && value.isTextual()
                            && !value.asText().isBlank()) {
                        return value.asText();
                    }
                }
            } catch (IOException ignored) {
                return body;
            }
        }
        return "The request failed (HTTP "
                + exception.getStatusCode().value() + ").";
    }

    private String jwt(HttpSession session) {
        Object token = session.getAttribute("KC_JWT");
        if (token == null || token.toString().isBlank()) {
            throw new IllegalStateException(
                    "Your session has expired. Please log in again.");
        }
        return token.toString();
    }

    private void validateUpload(
            MultipartFile file,
            long maximumSize,
            String... allowedTypes) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please choose a file first.");
        }
        if (file.getSize() > maximumSize) {
            throw new IllegalArgumentException(
                    "The selected file must be 5 MB or smaller.");
        }
        String contentType = file.getContentType();
        for (String allowedType : allowedTypes) {
            if (allowedType.equalsIgnoreCase(contentType)) {
                return;
            }
        }
        throw new IllegalArgumentException(
                "Choose a supported JPEG, PNG, or PDF file.");
    }

    private String safeFilename(MultipartFile file) {
        String filename = file.getOriginalFilename();
        if (filename == null || filename.isBlank()) {
            return "worker-upload";
        }
        String basename = filename.replace('\\', '/');
        basename = basename.substring(basename.lastIndexOf('/') + 1);
        return basename.replaceAll("[\\r\\n]", "_");
    }

    private String extensionFor(MediaType contentType) {
        if (MediaType.APPLICATION_PDF.equals(contentType)) {
            return ".pdf";
        }
        if (MediaType.IMAGE_PNG.equals(contentType)) {
            return ".png";
        }
        if (MediaType.IMAGE_JPEG.equals(contentType)) {
            return ".jpg";
        }
        return "";
    }

    private Map<String, Object> serviceAreaRequest(
            String locality,
            String city,
            String state,
            String pincode,
            String latitude,
            String longitude) {
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("locality", locality);
        request.put("city", city);
        request.put("state", state);
        request.put("pincode", pincode);
        request.put("latitude", optionalDouble(latitude, "Latitude"));
        request.put("longitude", optionalDouble(longitude, "Longitude"));
        return request;
    }

    private Map<String, Object> blockedPeriodRequest(
            String startDateTime,
            String endDateTime,
            String reason) {
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("startDateTime", startDateTime);
        request.put("endDateTime", endDateTime);
        request.put("reason", blankToNull(reason));
        return request;
    }

    private Double requiredDouble(String value, String label) {
        Double parsed = optionalDouble(value, label);
        if (parsed == null) {
            throw new IllegalArgumentException(label + " is required.");
        }
        return parsed;
    }

    private Double optionalDouble(String value, String label) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Double.valueOf(value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    label + " must be a valid number.");
        }
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private Map<String, Object> quotationRequest(
            String labourCharges,
            String materialCharges,
            String additionalCharges,
            String workDescription,
            String termsAndConditions,
            List<String> itemDescriptions,
            List<String> itemAmounts) {
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("labourCharges", requiredAmount(
                labourCharges, "Labour charges"));
        request.put("materialCharges", requiredAmount(
                materialCharges, "Material charges"));
        request.put("additionalCharges",
                additionalCharges == null || additionalCharges.isBlank()
                        ? BigDecimal.ZERO
                        : requiredAmount(additionalCharges, "Additional charges"));
        request.put("workDescription", workDescription.trim());
        String terms = blankToNull(termsAndConditions);
        if (terms != null) {
            request.put("termsAndConditions", terms);
        }

        List<String> descriptions =
                itemDescriptions == null ? List.of() : itemDescriptions;
        List<String> amounts = itemAmounts == null ? List.of() : itemAmounts;
        if (descriptions.size() != amounts.size()) {
            throw new IllegalArgumentException(
                    "Each charge item needs both a description and an amount.");
        }

        List<Map<String, Object>> chargeItems = new ArrayList<>();
        for (int index = 0; index < descriptions.size(); index++) {
            String description = descriptions.get(index);
            String amount = amounts.get(index);
            boolean blankDescription =
                    description == null || description.isBlank();
            boolean blankAmount = amount == null || amount.isBlank();
            if (blankDescription && blankAmount) {
                continue;
            }
            if (blankDescription || blankAmount) {
                throw new IllegalArgumentException(
                        "Complete both fields for each charge item.");
            }
            chargeItems.add(Map.of(
                    "description", description.trim(),
                    "amount", requiredAmount(amount, "Charge item amount")));
        }
        if (!chargeItems.isEmpty()) {
            request.put("chargeItems", chargeItems);
        }
        return request;
    }

    private Map<String, Object> paymentRequest(
            String paymentMethod,
            String amount) {
        return Map.of(
                "paymentMethod", paymentMethod,
                "amount", requiredAmount(amount, "Payment amount"));
    }

    private BigDecimal requiredAmount(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    label + " must be a valid amount.");
        }
    }

    @FunctionalInterface
    private interface WorkerAction {
        void run() throws IOException;
    }
}
