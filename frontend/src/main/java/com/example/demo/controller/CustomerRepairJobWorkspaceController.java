package com.example.demo.controller;

import java.util.List;
import java.util.Map;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import com.example.demo.service.CustomerWorkspaceApiService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpSession;

@Controller
public class CustomerRepairJobWorkspaceController {

    private static final DateTimeFormatter DISPLAY_DATE_TIME =
            DateTimeFormatter.ofPattern(
                    "EEEE, d MMMM uuuu, h:mm a", Locale.ENGLISH);

    private final CustomerWorkspaceApiService apiService;
    private final ObjectMapper objectMapper;

    public CustomerRepairJobWorkspaceController(
            CustomerWorkspaceApiService apiService,
            ObjectMapper objectMapper) {

        this.apiService = apiService;
        this.objectMapper = objectMapper;
    }

    // =====================================================
    // CUSTOMER REPAIR JOB LIST
    // =====================================================

    @GetMapping("/customer/repair-jobs")
    public String repairJobs(
            HttpSession session,
            Model model) {

        String jwt = getJwt(session);

        if (jwt == null) {
            return "redirect:/login";
        }

        addPageDetails(session, model, "My Repair Jobs");

        try {
            List<Map<String, Object>> jobs =
                    objectMapper.convertValue(
                            apiService.getCustomerRepairJobs(jwt),
                            new TypeReference<List<Map<String, Object>>>() {}
                    );

            jobs.forEach(job -> addDateDisplays(
                    job, List.of("createdAt", "startedAt",
                            "completionSubmittedAt", "completedAt",
                            "updatedAt")));
            model.addAttribute("repairJobs", jobs);
            model.addAttribute("repairJobsError", null);

        } catch (RestClientResponseException exception) {

            model.addAttribute("repairJobs", List.of());
            model.addAttribute(
                    "repairJobsError",
                    "Unable to retrieve your repair jobs right now."
            );

        } catch (Exception exception) {

            model.addAttribute("repairJobs", List.of());
            model.addAttribute(
                    "repairJobsError",
                    "Something went wrong while loading your repair jobs."
            );
        }

        return "customer/my-repair-jobs";
    }

    // =====================================================
    // CUSTOMER REPAIR JOB DETAILS
    // =====================================================

    @GetMapping("/customer/repair-jobs/{jobId}")
    public String repairJobDetails(
            @PathVariable Long jobId,
            HttpSession session,
            Model model) {

        String jwt = getJwt(session);

        if (jwt == null) {
            return "redirect:/login";
        }

        addPageDetails(session, model, "Repair Job Details");

        if (jobId == null || jobId <= 0) {
            model.addAttribute("repairJobError", "Invalid repair job ID.");
            model.addAttribute("repairJobProgress", List.of());
            model.addAttribute("materialBills", List.of());
            model.addAttribute("jobComplaint", null);
            model.addAttribute("reviewAlreadySubmitted", false);
            model.addAttribute("reviewHistoryUnavailable", false);
            return "customer/repair-job-details";
        }
        model.addAttribute("reviewAlreadySubmitted", false);
        model.addAttribute("reviewHistoryUnavailable", false);
        model.addAttribute("complaintHistoryUnavailable", false);
        model.addAttribute("jobComplaint", null);
        model.addAttribute("materialBills", List.of());
        try {
            Map<String, Object> job =
                    objectMapper.convertValue(
                            apiService.getCustomerRepairJob(jwt, jobId),
                            new TypeReference<Map<String, Object>>() {}
                    );

            List<Map<String, Object>> progress =
                    objectMapper.convertValue(
                            apiService.getCustomerRepairJobProgress(jwt, jobId),
                            new TypeReference<List<Map<String, Object>>>() {}
                    );
            addDateDisplays(job, List.of("createdAt", "startedAt",
                    "completionSubmittedAt", "completedAt", "updatedAt"));
            progress.forEach(item -> addDateDisplays(item, List.of("createdAt")));

            model.addAttribute("repairJob", job);
            model.addAttribute("repairJobProgress", progress);
            model.addAttribute("repairJobError", null);

            try {
                List<Map<String, Object>> customerReviews =
                        objectMapper.convertValue(
                                apiService.getCustomerReviews(jwt),
                                new TypeReference<List<Map<String, Object>>>() {});
                boolean reviewAlreadySubmitted = customerReviews.stream()
                        .anyMatch(review -> {
                            Object reviewedJobId = review.get("jobId");
                            return reviewedJobId instanceof Number
                                    && ((Number) reviewedJobId).longValue() == jobId;
                        });
                model.addAttribute("reviewAlreadySubmitted", reviewAlreadySubmitted);
            } catch (Exception exception) {
                model.addAttribute("reviewHistoryUnavailable", true);
            }

            try {
                List<Map<String, Object>> complaints =
                        objectMapper.convertValue(
                                apiService.getCustomerComplaints(jwt),
                                new TypeReference<List<Map<String, Object>>>() {});
                Map<String, Object> existingComplaint = complaints.stream()
                        .filter(complaint -> {
                            Object complaintJobId = complaint.get("jobId");
                            return complaintJobId instanceof Number
                                    && ((Number) complaintJobId).longValue() == jobId;
                        })
                        .findFirst()
                        .orElse(null);
                model.addAttribute("jobComplaint", existingComplaint);
            } catch (Exception exception) {
                model.addAttribute("complaintHistoryUnavailable", true);
            }

            try {
                model.addAttribute("materialBills",
                        objectMapper.convertValue(
                                apiService.getCustomerMaterialBills(jwt, jobId),
                                new TypeReference<List<Map<String, Object>>>() {}));
                model.addAttribute("materialBillsError", null);
            } catch (Exception exception) {
                model.addAttribute("materialBills", List.of());
                model.addAttribute("materialBillsError",
                        "Material bills are temporarily unavailable.");
            }

        } catch (RestClientResponseException exception) {

            model.addAttribute("repairJob", null);
            model.addAttribute("repairJobProgress", List.of());
            model.addAttribute(
                    "repairJobError",
                    exception.getStatusCode().value() == 404
                            ? "This repair job was not found or is not available to your account."
                            : "Unable to load repair job details."
            );

        } catch (Exception exception) {

            model.addAttribute("repairJob", null);
            model.addAttribute("repairJobProgress", List.of());
            model.addAttribute(
                    "repairJobError",
                    "Something went wrong while loading repair job details."
            );
        }
      
        return "customer/repair-job-details";
    }

    // =====================================================
    // CUSTOMER WORK DECISION
    // =====================================================

    @PostMapping("/customer/repair-jobs/{jobId}/work-decision")
    @ResponseBody
    public ResponseEntity<?> decideWork(
            @PathVariable Long jobId,
            @RequestBody Map<String, Object> request,
            HttpSession session) {

        String jwt = getJwt(session);

        if (jwt == null) {
            return unauthorized();
        }

        try {
            return ResponseEntity.ok(
                    apiService.decideCustomerRepairWork(
                            jwt, jobId, request));
        } catch (RestClientResponseException exception) {
            return backendError(exception);
        } catch (RestClientException exception) {
            return gatewayError();
        }
    }

    // =====================================================
    // CUSTOMER PAYMENT CONFIRMATION
    // =====================================================

    @PostMapping("/customer/repair-jobs/{jobId}/payment-confirmation")
    @ResponseBody
    public ResponseEntity<?> confirmPayment(
            @PathVariable Long jobId,
            @RequestBody Map<String, Object> request,
            HttpSession session) {

        String jwt = getJwt(session);

        if (jwt == null) {
            return unauthorized();
        }

        try {
            return ResponseEntity.ok(
                    apiService.confirmCustomerRepairPayment(
                            jwt, jobId, request));
        } catch (RestClientResponseException exception) {
            return backendError(exception);
        } catch (RestClientException exception) {
            return gatewayError();
        }
    }

    // =====================================================
    // GENERATE COMPLETION OTP
    // =====================================================

    @PostMapping("/customer/repair-jobs/{jobId}/generate-otp")
    @ResponseBody
    public ResponseEntity<?> generateOtp(
            @PathVariable Long jobId,
            HttpSession session) {

        String jwt = getJwt(session);

        if (jwt == null) {
            return unauthorized();
        }

        try {
            Map<String, Object> response =
                    apiService.generateCustomerRepairOtp(jwt, jobId);
            return ResponseEntity.ok(response);
        } catch (RestClientResponseException exception) {
            return backendError(exception);
        } catch (RestClientException exception) {
            return gatewayError();
        }
    }

    // =====================================================
    // CUSTOMER FINAL COMPLETION
    // =====================================================

    @PostMapping("/customer/repair-jobs/{jobId}/confirm-completion")
    @ResponseBody
    public ResponseEntity<?> confirmCompletion(
            @PathVariable Long jobId,
            HttpSession session) {

        String jwt = getJwt(session);

        if (jwt == null) {
            return unauthorized();
        }

        try {
            return ResponseEntity.ok(
                    apiService.confirmCustomerRepairCompletion(
                            jwt, jobId));
        } catch (RestClientResponseException exception) {
            return backendError(exception);
        } catch (RestClientException exception) {
            return gatewayError();
        }
    }

    // =====================================================
    // CUSTOMER REVIEW
    // =====================================================

    @PostMapping("/customer/repair-jobs/{jobId}/review")
    @ResponseBody
    public ResponseEntity<?> submitReview(
            @PathVariable Long jobId,
            @RequestBody Map<String, Object> request,
            HttpSession session) {

        String jwt = getJwt(session);

        if (jwt == null) {
            return unauthorized();
        }

        try {
            return ResponseEntity.status(201).body(
                    apiService.submitCustomerJobReview(
                            jwt, jobId, request));
        } catch (RestClientResponseException exception) {
            return backendError(exception);
        } catch (RestClientException exception) {
            return gatewayError();
        }
    }

    // =====================================================
    // SHARED HELPERS
    // =====================================================

    private void addDateDisplays(
            Map<String, Object> values,
            List<String> dateFields) {
        dateFields.forEach(field -> {
            Object value = values.get(field);
            if (value != null) {
                values.put(field + "Display", displayDateTime(value));
            }
        });
    }

    private String displayDateTime(Object value) {
        if (value == null || value.toString().isBlank()) {
            return "Not available";
        }
        try {
            return LocalDateTime.parse(value.toString())
                    .format(DISPLAY_DATE_TIME);
        } catch (DateTimeParseException exception) {
            return value.toString();
        }
    }

    private String getJwt(HttpSession session) {
        return (String) session.getAttribute("KC_JWT");
    }

    private void addPageDetails(
            HttpSession session,
            Model model,
            String title) {

        model.addAttribute("role", "CUSTOMER");
        model.addAttribute("activeNav", "repair-jobs");
        model.addAttribute("pageTitle", title);

        String name = (String) session.getAttribute("KC_FULL_NAME");
        String email = (String) session.getAttribute("KC_EMAIL");

        model.addAttribute(
                "userName",
                name == null || name.isBlank()
                        ? "KaamConnect User" : name
        );

        model.addAttribute("userEmail", email == null ? "" : email);
    }

    private ResponseEntity<?> unauthorized() {
        return ResponseEntity.status(401).body(
                Map.of("message", "Your session has expired. Please sign in again."));
    }

    private ResponseEntity<?> gatewayError() {
        return ResponseEntity.status(502).body(
                Map.of("message", "The KaamConnect service is temporarily unavailable."));
    }

    private ResponseEntity<?> backendError(
            RestClientResponseException exception) {

        return ResponseEntity.status(exception.getStatusCode()).body(
                Map.of(
                        "message",
                        exception.getResponseBodyAsString() == null
                                || exception.getResponseBodyAsString().isBlank()
                                ? "The requested operation could not be completed."
                                : exception.getResponseBodyAsString()
                )
        );
    }
}