package com.example.demo.controller;

import java.util.List;
import java.util.Map;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import com.example.demo.service.CustomerWorkspaceApiService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpSession;

@Controller
public class CustomerQuotationWorkspaceController {

    private static final DateTimeFormatter DISPLAY_DATE_TIME =
            DateTimeFormatter.ofPattern(
                    "EEEE, d MMMM uuuu, h:mm a", Locale.ENGLISH);

    private final CustomerWorkspaceApiService apiService;
    private final ObjectMapper objectMapper;

    public CustomerQuotationWorkspaceController(
            CustomerWorkspaceApiService apiService,
            ObjectMapper objectMapper) {

        this.apiService = apiService;
        this.objectMapper = objectMapper;
    }

    // ---------------------------------------------------------
    // CUSTOMER QUOTATION DETAILS
    // ---------------------------------------------------------

    @GetMapping("/customer/quotations/{quotationId}")
    public String quotationDetails(
            @PathVariable Long quotationId,
            HttpSession session,
            Model model) {

        String jwt = (String) session.getAttribute("KC_JWT");

        if (jwt == null || jwt.isBlank()) {
            return "redirect:/login";
        }

        model.addAttribute("role", "CUSTOMER");
        model.addAttribute("activeNav", "quotations");
        model.addAttribute("pageTitle", "Quotation Details");

        String userName =
                (String) session.getAttribute("KC_FULL_NAME");

        String userEmail =
                (String) session.getAttribute("KC_EMAIL");

        model.addAttribute(
                "userName",
                userName == null || userName.isBlank()
                        ? "KaamConnect User" : userName
        );

        model.addAttribute(
                "userEmail",
                userEmail == null ? "" : userEmail
        );

        model.addAttribute("quotation", null);
        model.addAttribute("quotationHistory", List.of());
        model.addAttribute("booking", null);
        model.addAttribute("inspectionFeePaymentEligible", false);
        model.addAttribute("inspectionFeePayment", null);
        model.addAttribute("inspectionFeePaymentError", null);

        if (quotationId == null || quotationId <= 0) {
            model.addAttribute(
                    "quotationLoadError",
                    "The quotation ID is invalid."
            );

            return "customer/quotation-details";
        }

        try {
            var response =
                    apiService.getCustomerQuotationById(
                            jwt,
                            quotationId
                    );

            Map<String, Object> quotation =
                    objectMapper.convertValue(
                            response,
                            objectMapper.getTypeFactory()
                                    .constructMapType(
                                            java.util.LinkedHashMap.class,
                                            String.class,
                                            Object.class
                                    )
                    );

            if (quotation == null
                    || quotation.get("quotationId") == null) {

                throw new IllegalStateException(
                        "Quotation details were not returned."
                );
            }

            for (String field : List.of(
                    "submittedAt", "updatedAt", "createdAt",
                    "customerDecisionAt")) {
                quotation.put(field + "Display",
                        displayDateTime(quotation.get(field)));
            }
            model.addAttribute("quotation", quotation);
            
         // Load the original booking to display its inspection fee separately.
            Object bookingIdValue = quotation.get("bookingId");

            if (bookingIdValue instanceof Number) {
                Long bookingId = ((Number) bookingIdValue).longValue();

                var bookingResponse =
                        apiService.getCustomerBookingById(jwt, bookingId);

                Map<String, Object> booking =
                        objectMapper.convertValue(
                                bookingResponse,
                                objectMapper.getTypeFactory()
                                        .constructMapType(
                                                java.util.LinkedHashMap.class,
                                                String.class,
                                                Object.class
                                        )
                        );

                booking.put("appointmentDateDisplay",
                        displayDateTime(booking.get("appointmentStartDateTime")));
                booking.put("appointmentEndDisplay",
                        displayDateTime(booking.get("appointmentEndDateTime")));
                model.addAttribute("booking", booking);
            }

            Object inspectionIdValue = quotation.get("inspectionId");

            if (inspectionIdValue instanceof Number) {

                Long inspectionId =
                        ((Number) inspectionIdValue).longValue();

                var historyResponse =
                        apiService.getCustomerQuotationHistory(
                                jwt,
                                inspectionId
                        );

                List<Map<String, Object>> history =
                        objectMapper.convertValue(
                                historyResponse,
                                objectMapper.getTypeFactory()
                                        .constructCollectionType(
                                                List.class,
                                                Map.class
                                        )
                        );
                history.forEach(revision -> revision.put(
                        "updatedAtDisplay",
                        displayDateTime(revision.get("updatedAt"))));

                model.addAttribute("quotationHistory", history);

                int latestRevision = history.stream()
                                        .mapToInt(revision -> revision.get("revisionNumber") instanceof Number number
                                                ? number.intValue() : 0)
                                        .max()
                                        .orElse(0);
                boolean latestRejected =
                                        "REJECTED".equals(quotation.get("quotationStatus"))
                                                && latestRevision > 0
                                                && quotation.get("revisionNumber") instanceof Number revision
                                                && revision.intValue() == latestRevision;

                if (latestRejected && bookingIdValue instanceof Number) {
                    try {
                                        List<Map<String, Object>> repairJobs =
                                                objectMapper.convertValue(
                                                        apiService.getCustomerRepairJobs(jwt),
                                                        objectMapper.getTypeFactory()
                                                                .constructCollectionType(List.class, Map.class));
                                        boolean repairJobExists = repairJobs.stream()
                                                .anyMatch(job -> job.get("quotationId") instanceof Number jobQuotationId
                                                        && jobQuotationId.longValue() == quotationId);
                                        if (!repairJobExists) {
                                            model.addAttribute("inspectionFeePaymentEligible", true);
                                        }

                                        if (!repairJobExists) {
                                            try {
                                            var payment = apiService.getCustomerInspectionFeePayment(
                                                    jwt, ((Number) bookingIdValue).longValue());
                                            model.addAttribute("inspectionFeePayment",
                                                    objectMapper.convertValue(
                                                            payment,
                                                            new TypeReference<Map<String, Object>>() {}));
                                            } catch (RestClientResponseException paymentException) {
                                                if (paymentException.getStatusCode().value() != 404) {
                                                    model.addAttribute("inspectionFeePaymentEligible", false);
                                                    model.addAttribute("inspectionFeePaymentError",
                                                            "Inspection-fee payment status is temporarily unavailable.");
                                                }
                                            }
                                        }
                    } catch (Exception paymentException) {
                                        model.addAttribute("inspectionFeePaymentEligible", false);
                                        model.addAttribute("inspectionFeePaymentError",
                                                "Inspection-fee payment eligibility is temporarily unavailable.");
                    }
                }
            }

            model.addAttribute("quotationLoadError", null);

        } catch (RestClientResponseException exception) {

            model.addAttribute(
                    "quotationLoadError",
                    exception.getStatusCode().value() == 404
                            ? "This quotation could not be found or is not available to your account."
                            : "Unable to load this quotation right now."
            );

        } catch (RestClientException exception) {

            model.addAttribute(
                    "quotationLoadError",
                    "The quotation service is currently unavailable."
            );

        } catch (Exception exception) {

            model.addAttribute(
                    "quotationLoadError",
                    "Something went wrong while loading quotation details."
            );
        }

        return "customer/quotation-details";
    }

    // ---------------------------------------------------------
    // APPROVE QUOTATION
    // ---------------------------------------------------------

    @PostMapping("/customer/api/quotations/{quotationId}/approve")
    @ResponseBody
    public ResponseEntity<?> approveQuotation(
            @PathVariable Long quotationId,
            HttpSession session) {

        String jwt = getJwt(session);

        if (jwt == null) {
            return unauthorized();
        }

        if (!validId(quotationId)) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Invalid quotation ID.")
            );
        }

        try {
            var response =
                    apiService.approveCustomerQuotation(
                            jwt,
                            quotationId
                    );

            return ResponseEntity.ok(
                    objectMapper.convertValue(response, Object.class)
            );

        } catch (RestClientResponseException exception) {
            return backendError(exception);
        } catch (RestClientException exception) {
            return gatewayError();
        }
    }

    // ---------------------------------------------------------
    // REJECT QUOTATION
    // ---------------------------------------------------------

    @PostMapping("/customer/api/quotations/{quotationId}/reject")
    @ResponseBody
    public ResponseEntity<?> rejectQuotation(
            @PathVariable Long quotationId,
            @RequestBody Map<String, String> request,
            HttpSession session) {

        String jwt = getJwt(session);

        if (jwt == null) {
            return unauthorized();
        }

        if (!validId(quotationId)) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Invalid quotation ID.")
            );
        }

        String reason = request == null ? null : request.get("reason");

        if (reason == null || reason.isBlank()) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Please provide a rejection reason.")
            );
        }

        if (reason.trim().length() > 1000) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "The reason cannot exceed 1000 characters.")
            );
        }

        try {
            var response =
                    apiService.rejectCustomerQuotation(
                            jwt,
                            quotationId,
                            reason.trim()
                    );

            return ResponseEntity.ok(
                    objectMapper.convertValue(response, Object.class)
            );

        } catch (RestClientResponseException exception) {
            return backendError(exception);
        } catch (RestClientException exception) {
            return gatewayError();
        }
    }

    // ---------------------------------------------------------
    // REQUEST REVISION
    // ---------------------------------------------------------

    @PostMapping("/customer/api/quotations/{quotationId}/request-revision")
    @ResponseBody
    public ResponseEntity<?> requestRevision(
            @PathVariable Long quotationId,
            @RequestBody Map<String, String> request,
            HttpSession session) {

        String jwt = getJwt(session);

        if (jwt == null) {
            return unauthorized();
        }

        if (!validId(quotationId)) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Invalid quotation ID.")
            );
        }

        String reason = request == null ? null : request.get("reason");

        if (reason == null || reason.isBlank()) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "Please explain what needs to be revised.")
            );
        }

        if (reason.trim().length() > 1000) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", "The reason cannot exceed 1000 characters.")
            );
        }

        try {
            var response =
                    apiService.requestCustomerQuotationRevision(
                            jwt,
                            quotationId,
                            reason.trim()
                    );

            return ResponseEntity.ok(
                    objectMapper.convertValue(response, Object.class)
            );

        } catch (RestClientResponseException exception) {
            return backendError(exception);
        } catch (RestClientException exception) {
            return gatewayError();
        }
    }

    // ---------------------------------------------------------
    // HELPERS
    // ---------------------------------------------------------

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

    private boolean validId(Long id) {
        return id != null && id > 0;
    }

    private ResponseEntity<?> unauthorized() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                Map.of("message", "Your session has expired. Please log in again.")
        );
    }

    private ResponseEntity<?> gatewayError() {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(
                Map.of("message", "Unable to contact the quotation service. Please try again.")
        );
    }

    private ResponseEntity<?> backendError(
            RestClientResponseException exception) {

        try {
            Object body = objectMapper.readTree(
                    exception.getResponseBodyAsString()
            );

            return ResponseEntity
                    .status(exception.getStatusCode())
                    .body(body);

        } catch (Exception ignored) {

            return ResponseEntity
                    .status(exception.getStatusCode())
                    .body(
                            Map.of(
                                    "message",
                                    "The quotation request could not be completed."
                            )
                    );
        }
    }
}