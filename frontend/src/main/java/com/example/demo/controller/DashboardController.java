
package com.example.demo.controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.io.IOException;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.example.demo.dto.AdminDashboardStats;
import com.example.demo.service.AdminDashboardService;
import com.example.demo.service.AdminWorkspaceApiService;
import com.example.demo.service.CustomerWorkspaceApiService;
import com.example.demo.service.WorkerWorkspaceApiService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ResponseBody;
import java.time.ZoneId;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.ArrayList;
@Controller
public class DashboardController {

    private static final Logger logger =
            LoggerFactory.getLogger(DashboardController.class);
    private static final DateTimeFormatter BOOKING_DATE_FORMAT =
            DateTimeFormatter.ofPattern("EEEE, d MMMM uuuu", Locale.ENGLISH);
    private static final DateTimeFormatter BOOKING_TIME_FORMAT =
            DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);

    private final AdminDashboardService adminDashboardService;
    private final AdminWorkspaceApiService adminWorkspaceApiService;
    private final CustomerWorkspaceApiService customerWorkspaceApiService;
    private final WorkerWorkspaceApiService workerWorkspaceApiService;
    private final ObjectMapper objectMapper;

    public DashboardController(
            AdminDashboardService adminDashboardService,
            AdminWorkspaceApiService adminWorkspaceApiService,
            CustomerWorkspaceApiService customerWorkspaceApiService,
            WorkerWorkspaceApiService workerWorkspaceApiService,
            ObjectMapper objectMapper) {

        this.adminDashboardService = adminDashboardService;
        this.adminWorkspaceApiService = adminWorkspaceApiService;
        this.customerWorkspaceApiService = customerWorkspaceApiService;
        this.workerWorkspaceApiService = workerWorkspaceApiService;
        this.objectMapper = objectMapper;
    }

    private void addWorkflowDateDisplays(
            Map<String, Object> data,
            List<String> dateFields) {
        for (String field : dateFields) {
            data.put(field + "Display", formatBookingDateTime(data.get(field)));
        }
    }

    @GetMapping("/customer/dashboard")
    public String customerDashboard(
            @RequestParam(defaultValue = "overview") String tab,
            @RequestParam(defaultValue = "0") int page,
            HttpSession session,
            Model model) {

        return renderDashboard(
                "CUSTOMER",
                tab,
                Math.max(0, page),
                session,
                model
        );
    }
    
    /*
     * CUSTOMER INDIVIDUAL SERVICE DETAILS PAGE
     *
     * Loads one active specialisation using its ID
     * from the KaamConnect REST API.
     */

    @GetMapping("/customer/service/{specialisationId}")
    public String customerServiceDetails(
            @PathVariable Long specialisationId,
            HttpSession session,
            Model model) {

        String jwt = (String) session.getAttribute("KC_JWT");

        if (jwt == null || jwt.isBlank()) {
            return "redirect:/login";
        }

        if (specialisationId == null || specialisationId <= 0) {
            return "redirect:/customer/dashboard?tab=discover";
        }

        String userName =
                (String) session.getAttribute("KC_FULL_NAME");

        String userEmail =
                (String) session.getAttribute("KC_EMAIL");

        if (userName == null || userName.isBlank()) {
            userName = "KaamConnect User";
        }

        if (userEmail == null) {
            userEmail = "";
        }

        model.addAttribute("role", "CUSTOMER");
        model.addAttribute("activeNav", "discover");
        model.addAttribute("userName", userName);
        model.addAttribute("userEmail", userEmail);

        try {

            Map<String, Object> service = toMap(
                    customerWorkspaceApiService
                            .getServiceSpecialisationById(
                                    jwt,
                                    specialisationId
                            )
            );

            if (service == null
                    || service.get("specialisationId") == null) {

                model.addAttribute(
                        "serviceLoadError",
                        "This service could not be found."
                );

                model.addAttribute("service", null);
                model.addAttribute("pageTitle", "Service Details");

                return "customer/service-details";
            }

            model.addAttribute("service", service);

            model.addAttribute(
                    "pageTitle",
                    service.get("specialisationName")
            );

            model.addAttribute("serviceLoadError", null);

            return "customer/service-details";

        } catch (Exception exception) {

            model.addAttribute("service", null);
            model.addAttribute("pageTitle", "Service Details");

            model.addAttribute(
                    "serviceLoadError",
                    "We couldn't load this service. Please try again."
            );

            return "customer/service-details";
        }
    }
/*
 * CUSTOMER CATEGORY DETAILS PAGE
 *
 * Opens a separate page for the selected category.
 * Loads category and specialisation data from
 * the actual KaamConnect REST API.
 */

@GetMapping("/customer/category/{categoryId}")
public String customerCategoryDetails(
        @PathVariable Long categoryId,
        HttpSession session,
        Model model) {

    String jwt = (String) session.getAttribute("KC_JWT");

    if (jwt == null || jwt.isBlank()) {
        return "redirect:/login";
    }

    if (categoryId <= 0) {
        return "redirect:/customer/dashboard?tab=discover";
    }

    try {

        // Load all active categories from backend
        List<Map<String, Object>> categories =
                toMapList(
                        customerWorkspaceApiService
                                .getServiceCategories(jwt)
                );

        // Find the category selected by customer
        Map<String, Object> selectedCategory =
                categories.stream()
                        .filter(category ->
                                String.valueOf(category.get("categoryId"))
                                        .equals(String.valueOf(categoryId)))
                        .findFirst()
                        .orElse(null);

        if (selectedCategory == null) {
            return "redirect:/customer/dashboard?tab=discover";
        }

        // Load actual specialisations for selected category
        List<Map<String, Object>> specialisations =
                toMapList(
                        customerWorkspaceApiService
                                .getServiceSpecialisations(
                                        jwt,
                                        categoryId
                                )
                );

        // Customer information
        String userName =
                (String) session.getAttribute("KC_FULL_NAME");

        String userEmail =
                (String) session.getAttribute("KC_EMAIL");

        if (userName == null || userName.isBlank()) {
            userName = "KaamConnect User";
        }

        if (userEmail == null) {
            userEmail = "";
        }

        // Page information
        model.addAttribute("role", "CUSTOMER");
        model.addAttribute("activeNav", "discover");
        model.addAttribute("pageTitle",
                selectedCategory.get("categoryName"));

        model.addAttribute("userName", userName);
        model.addAttribute("userEmail", userEmail);

        model.addAttribute("category", selectedCategory);
        model.addAttribute("specialisations", specialisations);

        // Selected service location
        try {

            model.addAttribute(
                    "serviceLocation",
                    toMap(
                            customerWorkspaceApiService
                                    .getServiceLocation(jwt)
                    )
            );

        } catch (Exception locationException) {

            model.addAttribute("serviceLocation", null);

        }

        model.addAttribute("categoryLoadError", null);

        return "customer/category-details";

    }  catch (Exception exception) {

        String userName =
                (String) session.getAttribute("KC_FULL_NAME");

        String userEmail =
                (String) session.getAttribute("KC_EMAIL");

        if (userName == null || userName.isBlank()) {
            userName = "KaamConnect User";
        }

        if (userEmail == null) {
            userEmail = "";
        }

        model.addAttribute("role", "CUSTOMER");
        model.addAttribute("activeNav", "discover");
        model.addAttribute("pageTitle", "Service Details");

        model.addAttribute("userName", userName);
        model.addAttribute("userEmail", userEmail);

        model.addAttribute("category", null);
        model.addAttribute("specialisations", List.of());
        model.addAttribute("serviceLocation", null);

        model.addAttribute(
                "categoryLoadError",
                "We couldn't load this category. Please try again."
        );

        return "customer/category-details";
    }
}


//---------------------------------------------------------
//CUSTOMER PROFESSIONAL DISCOVERY
//Browser -> Frontend Controller -> REST API
//JWT remains inside the server-side session.
//---------------------------------------------------------

@GetMapping("/customer/discover/workers")
@ResponseBody
public ResponseEntity<?> discoverCustomerProfessionals(

     @RequestParam Long specialisationId,

     @RequestParam
     @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
     LocalDate date,

     @RequestParam(required = false)
     Integer minExperience,

     @RequestParam(required = false)
     Integer maxExperience,

     @RequestParam(defaultValue = "false")
     Boolean availableOnly,

     @RequestParam(defaultValue = "LOCATION_RELEVANCE")
     String sortBy,

     @RequestParam(defaultValue = "0")
     Integer page,

     @RequestParam(defaultValue = "6")
     Integer size,

     HttpSession session) {

 String jwt = (String) session.getAttribute("KC_JWT");

 if (jwt == null || jwt.isBlank()) {
     return ResponseEntity
             .status(HttpStatus.UNAUTHORIZED)
             .body(Map.of(
                     "message",
                     "Your session has expired. Please log in again."
             ));
 }

 if (specialisationId == null
         || specialisationId <= 0
         || date == null
         || page == null
         || page < 0
         || size == null
         || size < 1
         || size > 50) {

     return ResponseEntity
             .badRequest()
             .body(Map.of(
                     "message",
                     "Please provide valid discovery details."
             ));
 }

 if (minExperience != null && minExperience < 0
         || maxExperience != null && maxExperience < 0
         || minExperience != null && maxExperience != null
         && minExperience > maxExperience) {

     return ResponseEntity
             .badRequest()
             .body(Map.of(
                     "message",
                     "Please check your experience filters."
             ));
 }

 try {


var response = customerWorkspaceApiService
        .discoverProfessionals(
                jwt,
                specialisationId,
                date,
                minExperience,
                maxExperience,
                availableOnly,
                sortBy,
                page,
                size
        );

// Convert JsonNode into normal Java objects
Map<String, Object> responseData = objectMapper.convertValue(
        response,
        new TypeReference<Map<String, Object>>() {}
);

return ResponseEntity.ok(responseData);

 } catch (RestClientResponseException exception) {
     return backendErrorResponse(exception);

 } catch (RestClientException exception) {

     return ResponseEntity
             .status(HttpStatus.BAD_GATEWAY)
             .body(Map.of(
                     "message",
                     "Unable to discover professionals right now. Please try again."
             ));

 } catch (Exception exception) {

     return ResponseEntity
             .internalServerError()
             .body(Map.of(
                     "message",
                     "Something went wrong while discovering professionals."
             ));
 }
}

@GetMapping("/customer/discover/workers/{workerProfileId}/reviews")
@ResponseBody
public ResponseEntity<?> getCustomerWorkerReviews(
        @PathVariable Long workerProfileId,
        HttpSession session) {

    String jwt = (String) session.getAttribute("KC_JWT");

    if (jwt == null || jwt.isBlank()) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Your session has expired. Please log in again."));
    }

    if (workerProfileId == null || workerProfileId <= 0) {
        return ResponseEntity.badRequest()
                .body(Map.of("message", "Invalid professional profile."));
    }

    try {
        JsonNode response = customerWorkspaceApiService
                .getWorkerReviewSummary(jwt, workerProfileId);
        return ResponseEntity.ok(objectMapper.convertValue(
                response, new TypeReference<Map<String, Object>>() {}));
    } catch (RestClientResponseException exception) {
        return ResponseEntity.status(exception.getStatusCode())
                .body(Map.of("message", "Unable to load this professional's reviews."));
    } catch (RestClientException exception) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(Map.of("message", "The review service is temporarily unavailable."));
    }
}


/*
 * CUSTOMER BOOKING DETAILS PAGE
 *
 * Loads one booking through the existing backend service.
 * The backend validates that the booking belongs to the logged-in customer.
 */
@GetMapping("/customer/bookings/{bookingId}")
public String customerBookingDetails(
        @PathVariable Long bookingId,
        HttpSession session,
        Model model) {

    String jwt = (String) session.getAttribute("KC_JWT");

    if (jwt == null || jwt.isBlank()) {
        return "redirect:/login";
    }

    String userName = (String) session.getAttribute("KC_FULL_NAME");
    String userEmail = (String) session.getAttribute("KC_EMAIL");

    if (userName == null || userName.isBlank()) {
        userName = "KaamConnect User";
    }

    if (userEmail == null) {
        userEmail = "";
    }

    model.addAttribute("role", "CUSTOMER");
    model.addAttribute("activeNav", "bookings");
    model.addAttribute("pageTitle", "Booking Details");
    model.addAttribute("userName", userName);
    model.addAttribute("userEmail", userEmail);

    if (bookingId <= 0) {
        model.addAttribute("booking", null);
        model.addAttribute(
                "bookingLoadError",
                "The booking ID is invalid."
        );
        return "customer/booking-details";
    }

    try {
        var response = customerWorkspaceApiService
                .getCustomerBookingById(jwt, bookingId);

        Map<String, Object> booking = objectMapper.convertValue(
                response,
                new TypeReference<Map<String, Object>>() {}
        );

        if (booking == null || booking.get("bookingId") == null) {
            model.addAttribute("booking", null);
            model.addAttribute(
                    "bookingLoadError",
                    "This booking could not be found."
            );
        } else {
            addBookingDisplayValues(booking);
            model.addAttribute("booking", booking);
            model.addAttribute("bookingLoadError", null);

            model.addAttribute("workerReviewSummary", null);
            Object workerProfileId = booking.get("workerProfileId");
            if (workerProfileId instanceof Number workerId) {
                try {
                    JsonNode reviewSummary = customerWorkspaceApiService
                            .getWorkerReviewSummary(jwt, workerId.longValue());
                    model.addAttribute(
                            "workerReviewSummary",
                            objectMapper.convertValue(
                                    reviewSummary,
                                    new TypeReference<Map<String, Object>>() {}));
                } catch (RestClientException exception) {
                    // The booking remains available when public review data is unavailable.
                    logger.warn("Unable to load public reviews for worker profile {}",
                            workerId, exception);
                }
            }
        }

    } catch (RestClientException exception) {
        model.addAttribute("booking", null);
        model.addAttribute(
                "bookingLoadError",
                "We couldn't load this booking. It may not exist or may not be accessible."
        );
    } catch (Exception exception) {
        model.addAttribute("booking", null);
        model.addAttribute(
                "bookingLoadError",
                "Something went wrong while loading this booking."
        );
    }

    return "customer/booking-details";
}

@GetMapping("/customer/bookings/{bookingId}/professional")
public String bookedProfessionalProfile(
        @PathVariable Long bookingId,
        HttpSession session,
        Model model) {
    String jwt = (String) session.getAttribute("KC_JWT");
    if (jwt == null || jwt.isBlank()) {
        return "redirect:/login";
    }

    String userName = (String) session.getAttribute("KC_FULL_NAME");
    String userEmail = (String) session.getAttribute("KC_EMAIL");
    model.addAttribute("role", "CUSTOMER");
    model.addAttribute("activeNav", "bookings");
    model.addAttribute("pageTitle", "Professional Profile");
    model.addAttribute("userName",
            userName == null || userName.isBlank()
                    ? "KaamConnect User" : userName);
    model.addAttribute("userEmail", userEmail == null ? "" : userEmail);

    try {
        Map<String, Object> booking = objectMapper.convertValue(
                customerWorkspaceApiService.getCustomerBookingById(
                        jwt, bookingId),
                new TypeReference<Map<String, Object>>() {});
        addBookingDisplayValues(booking);
        model.addAttribute("booking", booking);
        model.addAttribute("workerReviewSummary", null);

        Object workerProfileId = booking.get("workerProfileId");
        if (workerProfileId instanceof Number workerId) {
            try {
                JsonNode summary = customerWorkspaceApiService
                        .getWorkerReviewSummary(jwt, workerId.longValue());
                model.addAttribute("workerReviewSummary",
                        objectMapper.convertValue(
                                summary,
                                new TypeReference<Map<String, Object>>() {}));
            } catch (RestClientException exception) {
                logger.warn("Unable to load public review summary for worker profile {}",
                        workerId, exception);
            }
        }
        model.addAttribute("profileLoadError", null);
    } catch (RestClientResponseException exception) {
        model.addAttribute("booking", null);
        model.addAttribute("profileLoadError",
                exception.getStatusCode().value() == 404
                        ? "This professional profile is not available for your booking."
                        : "Unable to load professional details right now.");
    } catch (RestClientException exception) {
        model.addAttribute("booking", null);
        model.addAttribute("profileLoadError",
                "The professional profile service is temporarily unavailable.");
    }
    return "customer/booked-professional-profile";
}

@GetMapping("/customer/bookings/{bookingId}/professional/photo")
@ResponseBody
public ResponseEntity<byte[]> bookedProfessionalPhoto(
        @PathVariable Long bookingId,
        HttpSession session) {
    String jwt = (String) session.getAttribute("KC_JWT");
    if (jwt == null || jwt.isBlank()) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
    try {
        ResponseEntity<byte[]> response =
                customerWorkspaceApiService.getBookedProfessionalPhoto(
                        jwt, bookingId);
        org.springframework.http.MediaType contentType =
                response.getHeaders().getContentType();
        return ResponseEntity.ok()
                .contentType(contentType == null
                        ? org.springframework.http.MediaType.IMAGE_JPEG
                        : contentType)
                .header("Cache-Control", "private, max-age=300")
                .body(response.getBody());
    } catch (RestClientResponseException exception) {
        return ResponseEntity.status(exception.getStatusCode()).build();
    } catch (RestClientException exception) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).build();
    }
}

@PostMapping("/customer/bookings/{bookingId}/contact-sharing-consent")
public String updateCustomerContactSharingConsent(
        @PathVariable Long bookingId,
        @RequestParam(defaultValue = "false") boolean consent,
        HttpSession session) {
    String jwt = (String) session.getAttribute("KC_JWT");
    if (jwt == null || jwt.isBlank()) {
        return "redirect:/login";
    }
    try {
        customerWorkspaceApiService.updateCustomerContactSharingConsent(
                jwt, bookingId, consent);
    } catch (RestClientException exception) {
        logger.warn("Unable to update contact-sharing consent for booking {}",
                bookingId, exception);
        return "redirect:/customer/bookings/" + bookingId
                + "?contactSharingUpdateFailed";
    }
    return "redirect:/customer/bookings/" + bookingId
            + "?contactSharingUpdated";
}

//---------------------------------------------------------
//CUSTOMER INSPECTION DETAILS PAGE
//---------------------------------------------------------

@GetMapping("/customer/inspections/{inspectionId}")
public String customerInspectionDetails(
     @PathVariable Long inspectionId,
     HttpSession session,
     Model model) {

 String jwt = (String) session.getAttribute("KC_JWT");

 if (jwt == null || jwt.isBlank()) {
     return "redirect:/login";
 }

 String userName =
         (String) session.getAttribute("KC_FULL_NAME");

 String userEmail =
         (String) session.getAttribute("KC_EMAIL");

 if (userName == null || userName.isBlank()) {
     userName = "KaamConnect User";
 }

 if (userEmail == null) {
     userEmail = "";
 }

 model.addAttribute("role", "CUSTOMER");
 model.addAttribute("activeNav", "inspections");
 model.addAttribute("pageTitle", "Inspection Details");
 model.addAttribute("userName", userName);
 model.addAttribute("userEmail", userEmail);

 if (inspectionId <= 0) {

     model.addAttribute("inspection", null);
     model.addAttribute("booking", null);

     model.addAttribute(
             "inspectionLoadError",
             "The inspection ID is invalid."
     );

     return "customer/inspection-details";
 }

 try {

     var response =
             customerWorkspaceApiService
                     .getCustomerInspectionById(
                             jwt,
                             inspectionId
                     );

     Map<String, Object> inspection = toMap(response);

     if (inspection == null
             || inspection.get("inspectionId") == null) {

         throw new IllegalStateException(
                 "Inspection details were not returned");
     }

     addWorkflowDateDisplays(
             inspection, List.of("createdAt", "startedAt",
                     "completedAt", "updatedAt"));
     model.addAttribute("inspection", inspection);
     model.addAttribute("inspectionLoadError", null);

     // Retrieve the associated booking using the existing
     // customer booking-details API and its ownership checks.

     Object bookingIdValue = inspection.get("bookingId");

     if (bookingIdValue instanceof Number) {

         Long bookingId =
                 ((Number) bookingIdValue).longValue();

         try {

             var bookingResponse =
                     customerWorkspaceApiService
                             .getCustomerBookingById(
                                     jwt,
                                     bookingId
                             );

             Map<String, Object> booking = toMap(bookingResponse);
             addBookingDisplayValues(booking);
             model.addAttribute("booking", booking);

         } catch (RestClientException exception) {

             // Inspection remains available even if
             // associated booking details cannot be loaded.

             model.addAttribute("booking", null);
         }

     } else {

         model.addAttribute("booking", null);
     }

 } catch (RestClientException exception) {

     model.addAttribute("inspection", null);
     model.addAttribute("booking", null);

     model.addAttribute(
             "inspectionLoadError",
             "This inspection could not be found or accessed."
     );

 } catch (Exception exception) {

     model.addAttribute("inspection", null);
     model.addAttribute("booking", null);

     model.addAttribute(
             "inspectionLoadError",
             "Something went wrong while loading inspection details."
     );
 }

 return "customer/inspection-details";
}
// ---------------------------------------------------------
// CUSTOMER BOOKING API PROXY
//
// Browser -> Frontend Controller -> REST API
// JWT remains inside the server-side session.
// ---------------------------------------------------------

/**
 * 1. Get inspection fee quotation.
 *
 * Frontend:
 * POST /customer/api/bookings/inspection-fee
 *
 * Backend:
 * POST /api/customer/bookings/inspection-fee
 */
@PostMapping("/customer/api/bookings/inspection-fee")
@ResponseBody
public ResponseEntity<?> getCustomerInspectionFeeQuote(
        @RequestBody Map<String, Object> request,
        HttpSession session) {

    String jwt = (String) session.getAttribute("KC_JWT");

    if (jwt == null || jwt.isBlank()) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of(
                        "message",
                        "Your session has expired. Please log in again."
                ));
    }

    try {
        Long workerProfileId = Long.valueOf(
                request.get("workerProfileId").toString()
        );

        Long specialisationId = Long.valueOf(
                request.get("specialisationId").toString()
        );

        if (workerProfileId <= 0 || specialisationId <= 0) {
            return ResponseEntity
                    .badRequest()
                    .body(Map.of(
                            "message",
                            "Please select a valid professional and service."
                    ));
        }

        var response = customerWorkspaceApiService
                .getInspectionFeeQuote(
                        jwt,
                        workerProfileId,
                        specialisationId
                );

        Map<String, Object> responseData = objectMapper.convertValue(
                response,
                new TypeReference<Map<String, Object>>() {}
        );

        return ResponseEntity.ok(responseData);

    } catch (RestClientResponseException exception) {
        return backendErrorResponse(exception);

    } catch (RestClientException exception) {

        return ResponseEntity
                .status(HttpStatus.BAD_GATEWAY)
                .body(Map.of(
                        "message",
                        "Unable to calculate the inspection fee right now."
                ));

    } catch (Exception exception) {

        return ResponseEntity
                .badRequest()
                .body(Map.of(
                        "message",
                        "Please provide valid inspection fee details."
                ));
    }
}



/**
 * Submit a customer rescheduling proposal.
 *
 * Frontend:
 * POST /customer/api/bookings/{bookingId}/reschedule
 *
 * Backend:
 * POST /api/customer/bookings/{bookingId}/reschedule
 */
@PostMapping("/customer/api/bookings/{bookingId}/reschedule")
@ResponseBody
public ResponseEntity<?> requestCustomerBookingReschedule(
        @PathVariable Long bookingId,
        @RequestBody Map<String, Object> request,
        HttpSession session) {

    String jwt = (String) session.getAttribute("KC_JWT");

    if (jwt == null || jwt.isBlank()) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of(
                        "message",
                        "Your session has expired. Please log in again."
                ));
    }

    if (bookingId == null || bookingId <= 0
            || request == null
            || request.get("proposedStartDateTime") == null
            || request.get("proposedEndDateTime") == null
            || request.get("reason") == null
            || request.get("reason").toString().isBlank()) {

        return ResponseEntity.badRequest()
                .body(Map.of(
                        "message",
                        "Please provide the proposed date, time and reason."
                ));
    }

    try {
        var response = customerWorkspaceApiService
                .requestCustomerBookingReschedule(
                        jwt,
                        bookingId,
                        request
                );

        Object responseData = objectMapper.convertValue(
                response,
                Object.class
        );

        return ResponseEntity.ok(responseData);

    } catch (org.springframework.web.client.RestClientResponseException exception) {

        Object errorResponse;

        try {
            errorResponse = objectMapper.readTree(
                    exception.getResponseBodyAsString()
            );

            if (errorResponse == null) {
                errorResponse = Map.of(
                        "message",
                        "The rescheduling request could not be completed."
                );
            }

        } catch (Exception parseException) {
            errorResponse = Map.of(
                    "message",
                    "The rescheduling request could not be completed."
            );
        }

        return ResponseEntity
                .status(exception.getStatusCode())
                .body(errorResponse);

    } catch (RestClientException exception) {

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(Map.of(
                        "message",
                        "Unable to contact the booking service. Please try again."
                ));
    }
}


/**
 * Customer responds to a worker's rescheduling proposal.
 *
 * Frontend:
 * PATCH /customer/api/bookings/{bookingId}/reschedule/respond
 *
 * Backend:
 * PATCH /api/customer/bookings/{bookingId}/reschedule/respond
 */
@PatchMapping("/customer/api/bookings/{bookingId}/reschedule/respond")
@ResponseBody
public ResponseEntity<?> respondToWorkerBookingReschedule(
        @PathVariable Long bookingId,
        @RequestBody Map<String, Object> request,
        HttpSession session) {

    String jwt = (String) session.getAttribute("KC_JWT");

    if (jwt == null || jwt.isBlank()) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of(
                        "message",
                        "Your session has expired. Please log in again."
                ));
    }

    if (bookingId == null || bookingId <= 0
            || request == null
            || !(request.get("approved") instanceof Boolean)) {

        return ResponseEntity.badRequest()
                .body(Map.of(
                        "message",
                        "Please provide a valid approval decision."
                ));
    }

    try {
        var response = customerWorkspaceApiService
                .respondToWorkerBookingReschedule(
                        jwt,
                        bookingId,
                        request
                );

        Object responseData = objectMapper.convertValue(
                response,
                Object.class
        );

        return ResponseEntity.ok(responseData);

    } catch (org.springframework.web.client.RestClientResponseException exception) {

        Object errorResponse;

        try {
            errorResponse = objectMapper.readTree(
                    exception.getResponseBodyAsString()
            );

            if (errorResponse == null) {
                errorResponse = Map.of(
                        "message",
                        "Your response could not be submitted."
                );
            }

        } catch (Exception parseException) {
            errorResponse = Map.of(
                    "message",
                    "Your response could not be submitted."
            );
        }

        return ResponseEntity
                .status(exception.getStatusCode())
                .body(errorResponse);

    } catch (RestClientException exception) {

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(Map.of(
                        "message",
                        "Unable to contact the booking service. Please try again."
                ));
    }
}


/**
 * 2. Create customer booking.
 *
 * Frontend:
 * POST /customer/api/bookings
 *
 * Backend:
 * POST /api/customer/bookings
 */
@PostMapping("/customer/api/bookings")
@ResponseBody
public ResponseEntity<?> createCustomerBooking(
        @RequestBody Map<String, Object> bookingRequest,
        HttpSession session) {

    String jwt = (String) session.getAttribute("KC_JWT");

    if (jwt == null || jwt.isBlank()) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of(
                        "message",
                        "Your session has expired. Please log in again."
                ));
    }

    try {
        var response = customerWorkspaceApiService
                .createCustomerBooking(jwt, bookingRequest);

        Map<String, Object> responseData = objectMapper.convertValue(
                response,
                new TypeReference<Map<String, Object>>() {}
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(responseData);

    } catch (RestClientResponseException exception) {
        return backendErrorResponse(exception);

    } catch (RestClientException exception) {

        return ResponseEntity
                .status(HttpStatus.BAD_GATEWAY)
                .body(Map.of(
                        "message",
                        "We couldn't create your booking. Please check your details and try again."
                ));

    } catch (Exception exception) {

        return ResponseEntity
                .badRequest()
                .body(Map.of(
                        "message",
                        "Please provide valid booking details."
                ));
    }
}

private ResponseEntity<?> backendErrorResponse(
        RestClientResponseException exception) {
    try {
        JsonNode backendError = objectMapper.readTree(
                exception.getResponseBodyAsString());
        if (backendError != null && backendError.isObject()) {
            return ResponseEntity.status(exception.getStatusCode())
                    .body(objectMapper.convertValue(
                            backendError,
                            new TypeReference<Map<String, Object>>() {}));
        }
    } catch (IOException ignored) {
        // Do not expose an unstructured backend error body to the browser.
    }

    return ResponseEntity.status(exception.getStatusCode())
            .body(Map.of(
                    "message",
                    "The booking request was rejected (HTTP "
                            + exception.getStatusCode().value() + ")."));
}


/**
 * 3. Get customer booking history.
 *
 * Frontend:
 * GET /customer/api/bookings
 */
@GetMapping("/customer/api/bookings")
@ResponseBody
public ResponseEntity<?> getCustomerBookings(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        HttpSession session) {

    String jwt = (String) session.getAttribute("KC_JWT");

    if (jwt == null || jwt.isBlank()) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of(
                        "message",
                        "Your session has expired. Please log in again."
                ));
    }

    if (page < 0 || size < 1 || size > 50) {
        return ResponseEntity
                .badRequest()
                .body(Map.of(
                        "message",
                        "Invalid booking history pagination details."
                ));
    }

    try {
    	var response = customerWorkspaceApiService
    	        .getCustomerBookings(jwt, page, size);

    	// Convert Jackson JsonNode into ordinary Java Map/List objects
    	Object responseData = objectMapper.convertValue(
    	        response,
    	        Object.class
    	);

    	return ResponseEntity.ok(responseData);

    } catch (RestClientException exception) {

        return ResponseEntity
                .status(HttpStatus.BAD_GATEWAY)
                .body(Map.of(
                        "message",
                        "Unable to load your bookings right now."
                ));
    }
}


/**
 * 4. Get booking details.
 *
 * Frontend:
 * GET /customer/api/bookings/{bookingId}
 */
@GetMapping("/customer/api/bookings/{bookingId}")
@ResponseBody
public ResponseEntity<?> getCustomerBookingDetails(
        @PathVariable Long bookingId,
        HttpSession session) {

    String jwt = (String) session.getAttribute("KC_JWT");

    if (jwt == null || jwt.isBlank()) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of(
                        "message",
                        "Your session has expired. Please log in again."
                ));
    }

    if (bookingId == null || bookingId <= 0) {
        return ResponseEntity
                .badRequest()
                .body(Map.of(
                        "message",
                        "Invalid booking ID."
                ));
    }

    try {
    	var response = customerWorkspaceApiService
    	        .getCustomerBookingById(jwt, bookingId);

    	// Convert Jackson JsonNode into ordinary Java Map/List objects
    	Object responseData = objectMapper.convertValue(
    	        response,
    	        Object.class
    	);

    	return ResponseEntity.ok(responseData);

    } catch (RestClientException exception) {

        return ResponseEntity
                .status(HttpStatus.BAD_GATEWAY)
                .body(Map.of(
                        "message",
                        "Unable to load this booking right now."
                ));
    }
}


/**
 * 5. Cancel a customer booking.
 *
 * Frontend:
 * PATCH /customer/api/bookings/{bookingId}/cancel
 */

@PatchMapping("/customer/api/bookings/{bookingId}/cancel")
@ResponseBody
public ResponseEntity<?> cancelCustomerBooking(
        @PathVariable Long bookingId,
        @RequestBody Map<String, String> request,
        HttpSession session) {

    String jwt = (String) session.getAttribute("KC_JWT");

    if (jwt == null || jwt.isBlank()) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of(
                        "message",
                        "Your session has expired. Please log in again."
                ));
    }

    String cancellationReason = request.get("cancellationReason");

    if (bookingId == null || bookingId <= 0
            || cancellationReason == null
            || cancellationReason.isBlank()) {

        return ResponseEntity
                .badRequest()
                .body(Map.of(
                        "message",
                        "Please provide a valid booking ID and cancellation reason."
                ));
    }

    try {

        var response = customerWorkspaceApiService
                .cancelCustomerBooking(
                        jwt,
                        bookingId,
                        cancellationReason
                );

        Object responseData = objectMapper.convertValue(
                response,
                Object.class
        );

        return ResponseEntity.ok(responseData);

    } catch (org.springframework.web.client.RestClientResponseException exception) {

        Object errorResponse;

        try {
            errorResponse = objectMapper.readTree(
                    exception.getResponseBodyAsString()
            );

            if (errorResponse == null) {
                errorResponse = Map.of(
                        "message",
                        "Cancellation could not be completed."
                );
            }

        } catch (Exception parseException) {

            errorResponse = Map.of(
                    "message",
                    "Cancellation could not be completed."
            );
        }

        return ResponseEntity
                .status(exception.getStatusCode())
                .body(errorResponse);

    } catch (RestClientException exception) {

        return ResponseEntity
                .status(HttpStatus.BAD_GATEWAY)
                .body(Map.of(
                        "message",
                        "Unable to reach the booking service. Please try again."
                ));
    }
}


    @GetMapping("/worker/dashboard")
    public String workerDashboard(
            @RequestParam(defaultValue = "overview") String tab,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate availabilityDate,
            @RequestParam(defaultValue = "0") int requestPage,
            @RequestParam(defaultValue = "0") int bookingPage,
            @RequestParam(defaultValue = "0") int inspectionPage,
            HttpSession session,
            Model model) {

        String view = renderDashboard(
    	        "WORKER",
    	        tab,
    	        0,
    	        session,
    	        model
    	);

        String activeTab = String.valueOf(model.asMap().get("activeTab"));
        loadWorkerTab(
                activeTab,
                availabilityDate,
                Math.max(0, requestPage),
                Math.max(0, bookingPage),
                Math.max(0, inspectionPage),
                session,
                model);
        return view;
    }

    private void loadWorkerTab(
            String tab,
            LocalDate requestedDate,
            int requestPage,
            int bookingPage,
            int inspectionPage,
            HttpSession session,
            Model model) {

        Object token = session.getAttribute("KC_JWT");
        if (token == null || token.toString().isBlank()) {
            model.addAttribute(
                    "workerLoadError",
                    "Your session has expired. Please log in again.");
            return;
        }

        String jwt = token.toString();
        switch (tab) {
            case "overview" -> loadWorkerOverview(jwt, model);
            case "profile" -> {
                loadWorkerValue(model, "user profile", () -> model.addAttribute(
                        "workerUserProfile",
                        asMap(workerWorkspaceApiService
                                .getUserProfile(jwt))));
                loadWorkerValue(model, "worker profile", () -> model.addAttribute(
                        "workerProfile",
                        asMap(workerWorkspaceApiService
                                .getWorkerProfile(jwt))));
            }
            case "services" -> loadWorkerServices(jwt, model);
            case "verification" -> {
                loadWorkerValue(model, "worker profile", () -> model.addAttribute(
                        "workerProfile",
                        asMap(workerWorkspaceApiService
                                .getWorkerProfile(jwt))));
                loadWorkerValue(model, "verification documents", () -> model.addAttribute(
                        "workerDocuments",
                        asMaps(workerWorkspaceApiService.getDocuments(jwt))));
            }
            case "service-areas" -> loadWorkerValue(model, "service areas", () ->
                    model.addAttribute("workerServiceAreas",
                            asMaps(workerWorkspaceApiService
                                    .getServiceAreas(jwt))));
            case "travel" -> loadWorkerTravelOrigin(jwt, model);
            case "availability" -> loadWorkerAvailability(
                    jwt,
                    requestedDate == null
                            ? LocalDate.now(ZoneId.of("Asia/Kolkata"))
                            : requestedDate,
                    model);
            case "requests" -> loadWorkerBookings(
                    jwt, requestPage, bookingPage, model);
            case "inspections" -> loadWorkerInspections(
                    jwt, inspectionPage, model);
            case "quotations" -> loadWorkerQuotations(jwt, model);
            case "active-jobs" -> loadWorkerJobs(jwt, model);
            case "opportunities" -> loadWorkerOpportunities(jwt, model);
            case "interests" -> loadWorkerInterests(jwt, model);
            case "reviews" -> loadWorkerReviewsAndComplaints(jwt, model);
            default -> {
            }
        }
    }

    private void loadWorkerBookings(
            String jwt,
            int requestPage,
            int bookingPage,
            Model model) {
        model.addAttribute("workerBookingRequests", List.of());
        model.addAttribute("workerBookingHistory", List.of());
        model.addAttribute("workerBookingRequestsLoaded", false);
        model.addAttribute("workerBookingHistoryLoaded", false);
        model.addAttribute("workerRequestPage",
                Map.of("number", requestPage, "totalPages", 0));
        model.addAttribute("workerHistoryPage",
                Map.of("number", bookingPage, "totalPages", 0));

        loadWorkerValue(model, "booking requests", () -> {
            JsonNode response = workerWorkspaceApiService
                    .getWorkerBookingRequests(jwt, requestPage, 10);
            List<Map<String, Object>> bookings =
                    asMaps(response.path("content"));
            bookings.forEach(this::addBookingDisplayValues);
            model.addAttribute(
                    "workerBookingRequests",
                    bookings);
            model.addAttribute("workerRequestPage", asMap(response));
            model.addAttribute("workerBookingRequestsLoaded", true);
        });
        loadWorkerValue(model, "booking history", () -> {
            JsonNode response = workerWorkspaceApiService
                    .getWorkerBookings(jwt, bookingPage, 10);
            List<Map<String, Object>> bookings =
                    asMaps(response.path("content"));
            bookings.forEach(this::addBookingDisplayValues);
            model.addAttribute(
                    "workerBookingHistory",
                    bookings);
            model.addAttribute("workerHistoryPage", asMap(response));
            model.addAttribute("workerBookingHistoryLoaded", true);
        });
    }

    private void addBookingDisplayValues(Map<String, Object> booking) {
        LocalDateTime start = parseBookingDateTime(
                booking.get("appointmentStartDateTime"));
        LocalDateTime end = parseBookingDateTime(
                booking.get("appointmentEndDateTime"));
        booking.put(
                "appointmentDateDisplay",
                start == null ? "Not available" : start.format(BOOKING_DATE_FORMAT));
        booking.put("appointmentTimeRangeDisplay",
                start == null || end == null
                        ? "Not available"
                        : start.format(BOOKING_TIME_FORMAT)
                                + " – "
                                + (start.toLocalDate().equals(end.toLocalDate())
                                        ? end.format(BOOKING_TIME_FORMAT)
                                        : end.format(BOOKING_DATE_FORMAT) + ", "
                                                + end.format(BOOKING_TIME_FORMAT)));

        LocalDateTime proposedStart = parseBookingDateTime(
                booking.get("proposedAppointmentStartDateTime"));
        LocalDateTime proposedEnd = parseBookingDateTime(
                booking.get("proposedAppointmentEndDateTime"));
        booking.put("proposedAppointmentDisplay",
                proposedStart == null || proposedEnd == null
                        ? null
                        : proposedStart.format(BOOKING_DATE_FORMAT) + ", "
                                + proposedStart.format(BOOKING_TIME_FORMAT)
                                + " – "
                                + (proposedStart.toLocalDate()
                                        .equals(proposedEnd.toLocalDate())
                                        ? proposedEnd.format(BOOKING_TIME_FORMAT)
                                        : proposedEnd.format(BOOKING_DATE_FORMAT)
                                                + ", "
                                                + proposedEnd.format(
                                                        BOOKING_TIME_FORMAT)));

        for (String field : List.of(
                "baseInspectionFee",
                "travelChargePerKm",
                "travelCharge",
                "rawInspectionFee",
                "minimumInspectionFee",
                "maximumInspectionFee",
                "inspectionFee")) {
            booking.put(field + "Display",
                    formatBookingMoney(booking.get(field)));
        }

        booking.put("createdAtDisplay",
                formatBookingDateTime(booking.get("createdAt")));
        booking.put("inspectionFeeAcceptedAtDisplay",
                formatBookingDateTime(booking.get("inspectionFeeAcceptedAt")));

        if (Boolean.TRUE.equals(booking.get("activeServiceAppointment"))) {
            String destination = null;
            Object latitude = booking.get("latitudeSnapshot");
            Object longitude = booking.get("longitudeSnapshot");
            if (latitude instanceof Number && longitude instanceof Number) {
                destination = latitude + "," + longitude;
            } else {
                destination = String.join(", ",
                        nonBlank(booking.get("addressLine")),
                        nonBlank(booking.get("landmark")),
                        nonBlank(booking.get("locality")),
                        nonBlank(booking.get("city")),
                        nonBlank(booking.get("state")),
                        nonBlank(booking.get("pincode")))
                        .replaceAll("(,\\s*)+", ", ")
                        .replaceAll("^, |, $", "");
            }
            if (destination != null && !destination.isBlank()) {
                booking.put("directionsUrl",
                        "https://www.google.com/maps/dir/?api=1&destination="
                                + URLEncoder.encode(
                                        destination, StandardCharsets.UTF_8));
            }
        }
    }

    private LocalDateTime parseBookingDateTime(Object value) {
        if (value == null || value.toString().isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(value.toString());
        } catch (DateTimeParseException exception) {
            return null;
        }
    }

    private String formatBookingMoney(Object value) {
        if (value == null || value.toString().isBlank()) {
            return "Not available";
        }
        try {
            return new BigDecimal(value.toString())
                    .setScale(2, RoundingMode.HALF_UP)
                    .toPlainString();
        } catch (NumberFormatException exception) {
            return "Not available";
        }
    }

    private String formatBookingDateTime(Object value) {
        LocalDateTime dateTime = parseBookingDateTime(value);
        return dateTime == null
                ? (value == null ? "Not available" : value.toString())
                : dateTime.format(BOOKING_DATE_FORMAT) + ", "
                        + dateTime.format(BOOKING_TIME_FORMAT);
    }

    private String nonBlank(Object value) {
        return value == null ? "" : value.toString().trim();
    }

    private void loadWorkerInspections(
            String jwt,
            int page,
            Model model) {
        model.addAttribute("workerInspections", List.of());
        model.addAttribute("workerEligibleBookings", List.of());
        model.addAttribute("workerInspectionPage",
                Map.of("number", page, "totalPages", 0));
        model.addAttribute("workerInspectionHistoryLoaded", false);
        model.addAttribute("workerEligibleBookingsLoaded", false);

        loadWorkerValue(model, "inspection history", () -> {
            JsonNode response = workerWorkspaceApiService
                    .getWorkerInspections(jwt, page, 10);
            List<Map<String, Object>> inspections =
                    asMaps(response.path("content"));
            for (Map<String, Object> inspection : inspections) {
                addWorkflowDateDisplays(
                        inspection, List.of("createdAt", "startedAt",
                                "completedAt", "updatedAt"));
                Long bookingId = longValue(inspection.get("bookingId"));
                Map<String, Object> booking = asMap(
                        workerWorkspaceApiService
                                .getWorkerBookingDetails(jwt, bookingId));
                addBookingDisplayValues(booking);
                inspection.put("booking", booking);
            }
            model.addAttribute("workerInspections", inspections);
            model.addAttribute("workerInspectionPage", asMap(response));
            model.addAttribute("workerInspectionHistoryLoaded", true);
        });

        loadWorkerValue(model, "accepted bookings awaiting inspection", () -> {
            JsonNode inspectionsResponse = workerWorkspaceApiService
                    .getWorkerInspections(jwt, 0, 50);
            java.util.Set<String> inspectedBookingIds =
                    new java.util.HashSet<>();
            for (Map<String, Object> inspection
                    : asMaps(inspectionsResponse.path("content"))) {
                inspectedBookingIds.add(
                        String.valueOf(inspection.get("bookingId")));
            }

            JsonNode bookingsResponse = workerWorkspaceApiService
                    .getWorkerBookings(jwt, 0, 50);
            List<Map<String, Object>> eligibleBookings = asMaps(
                    bookingsResponse.path("content")).stream()
                    .filter(booking ->
                            "ACCEPTED".equals(
                                    String.valueOf(booking.get("bookingStatus"))))
                    .filter(booking -> !inspectedBookingIds.contains(
                            String.valueOf(booking.get("bookingId"))))
                    .toList();
            eligibleBookings.forEach(this::addBookingDisplayValues);
            model.addAttribute(
                    "workerEligibleBookings", eligibleBookings);
            model.addAttribute("workerEligibleBookingsLoaded", true);
        });
    }

    private void loadWorkerQuotations(String jwt, Model model) {
        model.addAttribute("workerQuotationHistory", List.of());
        model.addAttribute("workerQuotationInspections", List.of());
        model.addAttribute("workerRejectedQuotationInspections", List.of());
        model.addAttribute("workerQuotationHistoryLoaded", false);
        model.addAttribute("workerQuotationInspectionsLoaded", false);
        model.addAttribute("workerRejectedQuotationInspectionsLoaded", false);

        loadWorkerValue(model, "quotation history", () -> {
            List<Map<String, Object>> quotations =
                    asMaps(workerWorkspaceApiService
                            .getWorkerQuotations(jwt));
            quotations.forEach(quotation -> addWorkflowDateDisplays(
                    quotation, List.of("submittedAt", "updatedAt",
                            "createdAt", "customerDecisionAt")));
            List<Map<String, Object>> jobs =
                    asMaps(workerWorkspaceApiService.getWorkerJobs(jwt));
            jobs.forEach(job -> addWorkflowDateDisplays(
                    job, List.of("createdAt", "startedAt",
                            "completionSubmittedAt", "completedAt",
                            "updatedAt")));
            Map<String, String> jobIdsByQuotation = new LinkedHashMap<>();
            for (Map<String, Object> job : jobs) {
                jobIdsByQuotation.put(
                        String.valueOf(job.get("quotationId")),
                        String.valueOf(job.get("jobId")));
            }

            Map<String, Map<String, Object>> latestByInspection =
                    new LinkedHashMap<>();
            for (Map<String, Object> quotation : quotations) {
                String inspectionId =
                        String.valueOf(quotation.get("inspectionId"));
                Map<String, Object> current =
                        latestByInspection.get(inspectionId);
                if (current == null
                        || intValue(quotation.get("revisionNumber"))
                                > intValue(current.get("revisionNumber"))) {
                    latestByInspection.put(inspectionId, quotation);
                }
                String jobId = jobIdsByQuotation.get(
                        String.valueOf(quotation.get("quotationId")));
                quotation.put("hasJob", jobId != null);
                quotation.put("jobId", jobId);
            }
            model.addAttribute("workerQuotationHistory", quotations);
            model.addAttribute("workerQuotationHistoryLoaded", true);

            JsonNode inspectionsResponse = workerWorkspaceApiService
                    .getWorkerInspections(jwt, 0, 50);
            List<Map<String, Object>> eligibleInspections =
                    new ArrayList<>();
            List<Map<String, Object>> rejectedQuotationInspections =
                    new ArrayList<>();
            for (Map<String, Object> inspection
                    : asMaps(inspectionsResponse.path("content"))) {
                if (!"COMPLETED".equals(String.valueOf(
                        inspection.get("inspectionStatus")))) {
                    continue;
                }
                String inspectionId =
                        String.valueOf(inspection.get("inspectionId"));
                Map<String, Object> latest =
                        latestByInspection.get(inspectionId);
                String status = latest == null
                        ? null
                        : String.valueOf(latest.get("quotationStatus"));
                if (latest != null && !"REJECTED".equals(status)) {
                    continue;
                }

                inspection.put("latestQuotationStatus", status);
                if ("REJECTED".equals(status)) {
                    Long bookingId = longValue(inspection.get("bookingId"));
                    inspection.put("booking",
                            asMap(workerWorkspaceApiService
                                    .getWorkerBookingDetails(jwt, bookingId)));
                    try {
                        inspection.put("inspectionFeePayment",
                                asMap(workerWorkspaceApiService
                                        .getWorkerInspectionFeePayment(
                                                jwt, bookingId)));
                    } catch (org.springframework.web.client
                            .RestClientResponseException exception) {
                        if (exception.getStatusCode().value() != 404) {
                            throw exception;
                        }
                        inspection.put("inspectionFeePayment", null);
                    }
                    rejectedQuotationInspections.add(inspection);
                    continue;
                }
                eligibleInspections.add(inspection);
            }
            model.addAttribute(
                    "workerQuotationInspections", eligibleInspections);
            model.addAttribute("workerQuotationInspectionsLoaded", true);
            model.addAttribute(
                    "workerRejectedQuotationInspections",
                    rejectedQuotationInspections);
            model.addAttribute(
                    "workerRejectedQuotationInspectionsLoaded", true);
        });
    }

    private void loadWorkerJobs(String jwt, Model model) {
        model.addAttribute("workerJobs", List.of());
        model.addAttribute("workerJobsLoaded", false);
        loadWorkerValue(model, "active jobs", () -> {
            List<Map<String, Object>> jobs =
                    asMaps(workerWorkspaceApiService.getWorkerJobs(jwt));
            for (Map<String, Object> job : jobs) {
                addWorkflowDateDisplays(
                        job, List.of("createdAt", "startedAt",
                                "completionSubmittedAt", "completedAt",
                                "updatedAt"));
                Long jobId = longValue(job.get("jobId"));
                List<Map<String, Object>> progressHistory = asMaps(
                        workerWorkspaceApiService
                                .getWorkerJobProgress(jwt, jobId));
                progressHistory.forEach(progress -> addWorkflowDateDisplays(
                        progress, List.of("createdAt")));
                job.put("progressHistory", progressHistory);
            }
            model.addAttribute("workerJobs", jobs);
            model.addAttribute("workerJobsLoaded", true);
        });
    }

    private void loadWorkerOpportunities(String jwt, Model model) {
        model.addAttribute("workerOpportunities", List.of());
        model.addAttribute("workerOpportunitiesLoaded", false);
        loadWorkerValue(model, "job opportunities", () -> {
            List<Map<String, Object>> opportunities =
                    asMaps(workerWorkspaceApiService
                            .getWorkerOpportunities(jwt));
            java.util.Set<String> interestedOpportunityIds =
                    new java.util.HashSet<>();
            for (Map<String, Object> interest
                    : asMaps(workerWorkspaceApiService
                            .getWorkerInterests(jwt))) {
                interestedOpportunityIds.add(
                        String.valueOf(interest.get("opportunityId")));
            }
            for (Map<String, Object> opportunity : opportunities) {
                opportunity.put("alreadyInterested",
                        interestedOpportunityIds.contains(
                                String.valueOf(
                                        opportunity.get("opportunityId"))));
            }
            model.addAttribute("workerOpportunities", opportunities);
            model.addAttribute("workerOpportunitiesLoaded", true);
        });
    }

    private void loadWorkerInterests(String jwt, Model model) {
        model.addAttribute("workerInterests", List.of());
        model.addAttribute("workerInterestsLoaded", false);
        loadWorkerValue(model, "worker interests", () -> {
            model.addAttribute(
                    "workerInterests",
                    asMaps(workerWorkspaceApiService.getWorkerInterests(jwt)));
            model.addAttribute("workerInterestsLoaded", true);
        });
    }

    private void loadWorkerReviewsAndComplaints(
            String jwt,
            Model model) {
        model.addAttribute("workerReviews", List.of());
        model.addAttribute("workerComplaints", List.of());
        model.addAttribute("workerJobs", List.of());
        model.addAttribute("workerReviewsLoaded", false);
        model.addAttribute("workerComplaintsLoaded", false);
        model.addAttribute("workerJobsLoaded", false);

        loadWorkerValue(model, "worker reviews", () -> {
            model.addAttribute(
                    "workerReviews",
                    asMaps(workerWorkspaceApiService.getWorkerReviews(jwt)));
            model.addAttribute("workerReviewsLoaded", true);
        });
        loadWorkerValue(model, "worker complaints", () -> {
            model.addAttribute(
                    "workerComplaints",
                    asMaps(workerWorkspaceApiService.getWorkerComplaints(jwt)));
            model.addAttribute("workerComplaintsLoaded", true);
        });
        loadWorkerValue(model, "active jobs", () -> {
            model.addAttribute(
                    "workerJobs",
                    asMaps(workerWorkspaceApiService.getWorkerJobs(jwt)));
            model.addAttribute("workerJobsLoaded", true);
        });
    }

    private void loadWorkerOverview(String jwt, Model model) {
        model.addAttribute("workerDashboardStats", null);
        model.addAttribute("workerTravelOrigin", null);
        model.addAttribute("workerTravelOriginActive", false);
        model.addAttribute("workerTravelOriginRequestsLoaded", false);
        model.addAttribute("workerLatestTravelOriginRequest", null);
        loadWorkerValue(model, "work summary", () -> model.addAttribute(
                "workerDashboardStats",
                workerWorkspaceApiService.getDashboardStatistics(jwt)));
        try {
            model.addAttribute("workerTravelOrigin",
                    asMap(workerWorkspaceApiService.getTravelOrigin(jwt)));
            model.addAttribute("workerTravelOriginActive", true);
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() != 404) {
                setWorkerLoadError(model, "travel origin", exception);
            }
        } catch (RestClientException | IllegalStateException exception) {
            setWorkerLoadError(model, "travel origin", exception);
        }
        loadWorkerValue(model, "travel-origin request status", () -> {
            List<Map<String, Object>> requests =
                    workerWorkspaceApiService.getTravelOriginRequests(jwt)
                            .stream()
                            .map(this::asMap)
                            .toList();
            model.addAttribute("workerLatestTravelOriginRequest",
                    requests.isEmpty() ? null : requests.get(0));
            model.addAttribute("workerTravelOriginRequestsLoaded", true);
        });
        loadWorkerValue(model, "worker profile", () -> model.addAttribute(
                "workerProfile",
                asMap(workerWorkspaceApiService.getWorkerProfile(jwt))));
        loadWorkerValue(model, "availability status", () -> model.addAttribute(
                "workerAvailabilityStatus",
                asMap(workerWorkspaceApiService.getAvailabilityStatus(jwt))));
        loadWorkerValue(model, "active services", () -> model.addAttribute(
                "workerActiveServices",
                asMaps(workerWorkspaceApiService.getActiveServices(jwt))));
        loadWorkerValue(model, "service areas", () -> model.addAttribute(
                "workerActiveServiceAreas",
                asMaps(workerWorkspaceApiService.getServiceAreas(jwt))
                        .stream()
                        .filter(area -> Boolean.TRUE.equals(area.get("active")))
                        .toList()));
    }

    private void loadWorkerServices(String jwt, Model model) {
        loadWorkerValue(model, "worker profile", () -> model.addAttribute(
                "workerProfile",
                asMap(workerWorkspaceApiService.getWorkerProfile(jwt))));
        loadWorkerValue(model, "worker services", () -> model.addAttribute(
                "workerServices",
                asMaps(workerWorkspaceApiService.getServices(jwt))));
        loadWorkerValue(model, "service categories and specialisations", () -> {
            List<JsonNode> categories =
                    workerWorkspaceApiService.getServiceCategories(jwt);
            model.addAttribute("workerCategories", asMaps(categories));

            List<Map<String, Object>> specialisations = new ArrayList<>();
            for (JsonNode category : categories) {
                JsonNode categoryIdNode = category.get("categoryId");
                if (categoryIdNode == null || !categoryIdNode.canConvertToLong()) {
                    continue;
                }
                List<JsonNode> items =
                        workerWorkspaceApiService.getServiceSpecialisations(
                                jwt, categoryIdNode.asLong());
                for (JsonNode item : items) {
                    Map<String, Object> mapped = asMap(item);
                    mapped.put("categoryName",
                            category.path("categoryName").asText());
                    specialisations.add(mapped);
                }
            }
            model.addAttribute("workerSpecialisations", specialisations);
        });
    }

    private void loadWorkerTravelOrigin(String jwt, Model model) {
        model.addAttribute("workerTravelOriginRequestsLoaded", false);
        try {
            model.addAttribute("workerTravelOrigin",
                    asMap(workerWorkspaceApiService.getTravelOrigin(jwt)));
            model.addAttribute("workerTravelOriginActive", true);
        } catch (org.springframework.web.client.RestClientResponseException e) {
            if (e.getStatusCode().value() == 404) {
                model.addAttribute("workerTravelOrigin", Map.of());
                model.addAttribute("workerTravelOriginActive", false);
            } else {
                setWorkerLoadError(model, "travel origin", e);
            }
        } catch (RestClientException | IllegalStateException e) {
            setWorkerLoadError(model, "travel origin", e);
        }
        loadWorkerValue(model, "travel-origin request history", () -> {
                List<Map<String, Object>> requests =
                        workerWorkspaceApiService
                                .getTravelOriginRequests(jwt).stream()
                                .map(this::asMap)
                                .toList();
                model.addAttribute(
                        "workerTravelOriginRequests",
                        requests);
                model.addAttribute("workerTravelOriginRequestsLoaded", true);
        });
    }

    private void loadWorkerAvailability(
            String jwt,
            LocalDate date,
            Model model) {
        model.addAttribute("availabilityDate", date);
        loadWorkerValue(model, "weekly availability", () -> model.addAttribute(
                "workerWeeklySchedules",
                asMaps(workerWorkspaceApiService
                        .getWeeklySchedules(jwt))));
        loadWorkerValue(model, "blocked periods", () -> model.addAttribute(
                "workerBlockedPeriods",
                asMaps(workerWorkspaceApiService
                        .getBlockedPeriods(jwt))));
        loadWorkerValue(model, "availability status", () -> model.addAttribute(
                "workerAvailabilityStatus",
                asMap(workerWorkspaceApiService.getAvailabilityStatus(jwt))));
        loadWorkerValue(model, "appointment slot settings", () -> model.addAttribute(
                "workerSlotSettings",
                asMap(workerWorkspaceApiService.getSlotSettings(jwt))));
        loadWorkerValue(model, "daily availability slots", () -> model.addAttribute(
                "workerDailySlots",
                asMap(workerWorkspaceApiService.getDailySlots(jwt, date))));
    }

    private void loadWorkerValue(Model model, WorkerModelAction action) {
        loadWorkerValue(model, "workspace data", action);
    }

    private void loadWorkerValue(
            Model model,
            String operation,
            WorkerModelAction action) {
        try {
            action.run();
        } catch (RestClientException | IllegalStateException exception) {
            setWorkerLoadError(model, operation, exception);
        }
    }

    private void setWorkerLoadError(
            Model model,
            String operation,
            RuntimeException exception) {
        if (exception instanceof org.springframework.web.client
                .RestClientResponseException response) {
            String detail = backendErrorDetail(response);
            model.addAttribute(
                    "workerLoadError",
                    "Could not load " + operation + " (HTTP "
                            + response.getStatusCode().value()
                            + ")"
                            + (detail == null ? "" : ": " + detail)
                            + ". Please retry; your access and records were not changed.");
            return;
        }
        model.addAttribute(
                "workerLoadError",
                "Could not load " + operation + ". "
                        + "Check the backend connection and try again.");
    }

    private String backendErrorDetail(
            RestClientResponseException exception) {
        byte[] responseBody = exception.getResponseBodyAsByteArray();
        if (responseBody.length == 0) {
            return null;
        }

        try {
            JsonNode error = objectMapper.readTree(responseBody);
            String message = error.path("message").asText();
            if (message.isBlank()) {
                message = error.path("detail").asText();
            }
            return message.isBlank() ? null : message;
        } catch (IOException ignored) {
            return null;
        }
    }

    private Map<String, Object> asMap(JsonNode value) {
        return objectMapper.convertValue(
                value,
                new TypeReference<LinkedHashMap<String, Object>>() {});
    }

    private Long longValue(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value == null) {
            throw new IllegalStateException(
                    "The Worker API omitted a required record identifier.");
        }
        try {
            return Long.valueOf(value.toString());
        } catch (NumberFormatException exception) {
            throw new IllegalStateException(
                    "The Worker API returned an invalid record identifier.",
                    exception);
        }
    }

    private int intValue(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value == null) {
            throw new IllegalStateException(
                    "The Worker API omitted a quotation revision number.");
        }
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException exception) {
            throw new IllegalStateException(
                    "The Worker API returned an invalid quotation revision number.",
                    exception);
        }
    }

    private List<Map<String, Object>> asMaps(List<JsonNode> values) {
        return values.stream().map(this::asMap).toList();
    }

    private List<Map<String, Object>> asMaps(JsonNode values) {
        if (values == null || !values.isArray()) {
            throw new IllegalStateException(
                    "The Worker API returned an invalid booking page.");
        }
        List<Map<String, Object>> mapped = new ArrayList<>();
        values.forEach(value -> mapped.add(asMap(value)));
        return mapped;
    }

    @FunctionalInterface
    private interface WorkerModelAction {
        void run();
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(
            @RequestParam(defaultValue = "overview") String tab,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String identityStatus,
            @RequestParam(required = false) String skillStatus,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Long workerId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long complaintId,
            HttpSession session,
            Model model) {

        String view = renderDashboard(
    	        "ADMIN",
    	        tab,
    	        0,
    	        session,
    	        model
    	);

        String activeTab = (String) model.getAttribute("activeTab");
        if (activeTab != null && !"overview".equals(activeTab)) {
            loadAdminWorkspace(activeTab, page, keyword, status,
                    identityStatus, skillStatus, customerId, workerId,
                    categoryId, complaintId, session, model);
        }
        return view;
    }

    private void loadAdminWorkspace(
            String tab,
            int requestedPage,
            String keyword,
            String status,
            String identityStatus,
            String skillStatus,
            Long customerId,
            Long workerId,
            Long categoryId,
            Long complaintId,
            HttpSession session,
            Model model) {
        String jwt = (String) session.getAttribute("KC_JWT");
        model.addAttribute("adminKeyword", keyword == null ? "" : keyword);
        model.addAttribute("adminStatus", status == null ? "" : status);
        model.addAttribute("adminIdentityStatus",
                identityStatus == null ? "" : identityStatus);
        model.addAttribute("adminSkillStatus",
                skillStatus == null ? "" : skillStatus);
        model.addAttribute("adminSelectedCategoryId", categoryId);
        model.addAttribute("adminSelectedComplaintId", complaintId);
        model.addAttribute("adminUsers", List.of());
        model.addAttribute("adminPage", Map.of(
                "page", 0,
                "totalPages", 0,
                "totalElements", 0L,
                "first", true,
                "last", true));
        model.addAttribute("adminVerificationDocuments", List.of());
        model.addAttribute("adminSelectedUser", null);
        model.addAttribute("adminAccountHistory", List.of());
        model.addAttribute("adminIdentityHistory", List.of());
        model.addAttribute("adminSkillHistory", List.of());
        model.addAttribute("adminCategories", List.of());
        model.addAttribute("adminCategoriesWithoutFees", List.of());
        model.addAttribute("adminSelectedCategory", null);
        model.addAttribute("adminSpecialisations", List.of());
        model.addAttribute("adminGlobalFeeConfiguration", null);
        model.addAttribute("adminCategoryFees", List.of());
        model.addAttribute("adminComplaints", List.of());
        model.addAttribute("adminTravelOriginRequests", List.of());
        model.addAttribute("adminSelectedComplaint", null);
        model.addAttribute("adminProfile", null);
        model.addAttribute("adminAccountActions",
                List.of("activate", "deactivate", "block", "unblock"));
        model.addAttribute("adminWorkspaceError", null);

        try {
            switch (tab) {
                case "customers" -> loadAdminUsers(
                        jwt, false, requestedPage, keyword, status,
                        null, null, customerId, model);
                case "workers" -> loadAdminUsers(
                        jwt, true, requestedPage, keyword, status,
                        identityStatus, skillStatus, workerId, model);
                case "identity" -> model.addAttribute("adminVerificationDocuments",
                        asMaps(adminWorkspaceApiService.get(jwt,
                                "/api/admin/worker-verification/identity/pending")));
                case "skills" -> model.addAttribute("adminVerificationDocuments",
                        asMaps(adminWorkspaceApiService.get(jwt,
                                "/api/admin/worker-verification/skills/pending")));
                case "categories" -> loadAdminCategories(
                        jwt, categoryId, model);
                case "fees" -> loadAdminFees(jwt, model);
                case "complaints" -> loadAdminComplaints(
                        jwt, status, complaintId, model);
                case "travel-origin" -> loadAdminTravelOriginRequests(
                        jwt, status, model);
                case "account" -> model.addAttribute("adminProfile",
                        asMap(adminWorkspaceApiService.get(jwt,
                                "/api/admin/profile")));
                default -> {
                }
            }

        } catch (RestClientResponseException exception) {
            model.addAttribute("adminWorkspaceError",
                    "The Admin API returned HTTP "
                            + exception.getStatusCode().value()
                            + ". Please check the request and try again.");
        } catch (RestClientException | IllegalStateException exception) {
            model.addAttribute("adminWorkspaceError",
                    "We couldn't load this Admin workspace. "
                            + "Check the backend connection and try again.");
        }
    }

    private void loadAdminTravelOriginRequests(
            String jwt,
            String status,
            Model model) {
        String endpoint = "/api/admin/travel-origin-requests";
        if (status != null && !status.isBlank()) {
            endpoint += "?status="
                    + java.net.URLEncoder.encode(
                            status, java.nio.charset.StandardCharsets.UTF_8);
        }
        model.addAttribute("adminTravelOriginRequests",
                asMaps(adminWorkspaceApiService.get(jwt, endpoint)));
    }

    private void loadAdminUsers(
            String jwt,
            boolean workers,
            int requestedPage,
            String keyword,
            String status,
            String identityStatus,
            String skillStatus,
            Long selectedUserId,
            Model model) {
        MultiValueMap<String, String> parameters =
                new LinkedMultiValueMap<>();
        parameters.add("page", Integer.toString(Math.max(0, requestedPage)));
        parameters.add("size", "10");
        parameters.add("sortBy", "createdAt");
        parameters.add("direction", "DESC");
        addQueryParameter(parameters, "keyword", keyword);
        addQueryParameter(parameters, "status", status);
        if (workers) {
            addQueryParameter(parameters, "identityStatus", identityStatus);
            addQueryParameter(parameters, "skillStatus", skillStatus);
        }
        String endpoint = workers
                ? "/api/admin/workers"
                : "/api/admin/customers";
        JsonNode response = adminWorkspaceApiService.get(
                jwt, adminWorkspaceApiService.buildPageUri(
                        endpoint, parameters));
        JsonNode rows = response.get(workers ? "workers" : "content");
        List<Map<String, Object>> mappedRows = asMaps(rows);
        model.addAttribute("adminUsers", mappedRows);
        model.addAttribute("adminIsWorkerList", workers);
        model.addAttribute("adminPage", pageModel(response, workers));

        if (selectedUserId != null && selectedUserId > 0) {
            String itemPath = endpoint + "/" + selectedUserId;
            model.addAttribute("adminSelectedUser",
                    asMap(adminWorkspaceApiService.get(jwt, itemPath)));
            model.addAttribute("adminAccountHistory",
                    asMaps(adminWorkspaceApiService.get(
                            jwt, itemPath + "/account-history")));
            if (workers) {
                model.addAttribute("adminIdentityHistory",
                        asMaps(adminWorkspaceApiService.get(jwt,
                                "/api/admin/worker-verification/identity/"
                                        + "workers/" + selectedUserId
                                        + "/history")));
                model.addAttribute("adminSkillHistory",
                        asMaps(adminWorkspaceApiService.get(jwt,
                                "/api/admin/worker-verification/skills/"
                                        + "workers/" + selectedUserId
                                        + "/history")));
            }
        }
    }

    private Map<String, Object> pageModel(
            JsonNode response,
            boolean workers) {
        Map<String, Object> page = new LinkedHashMap<>();
        page.put("page", response.path(
                workers ? "currentPage" : "page").asInt());
        page.put("totalPages", response.path("totalPages").asInt());
        page.put("totalElements", response.path("totalElements").asLong());
        page.put("first", workers
                ? response.path("currentPage").asInt() == 0
                : response.path("first").asBoolean());
        page.put("last", workers
                ? response.path("lastPage").asBoolean()
                : response.path("last").asBoolean());
        return page;
    }

    private void loadAdminCategories(
            String jwt,
            Long categoryId,
            Model model) {
        model.addAttribute("adminCategories",
                asMaps(adminWorkspaceApiService.get(jwt,
                        "/api/admin/service-categories")));
        if (categoryId != null && categoryId > 0) {
            model.addAttribute("adminSelectedCategory",
                    asMap(adminWorkspaceApiService.get(jwt,
                            "/api/admin/service-categories/" + categoryId)));
            model.addAttribute("adminSpecialisations",
                    asMaps(adminWorkspaceApiService.get(jwt,
                            "/api/admin/service-categories/"
                                    + categoryId + "/specialisations")));
        } else {
            model.addAttribute("adminSelectedCategory", null);
            model.addAttribute("adminSpecialisations", List.of());
        }
    }

    private void loadAdminFees(String jwt, Model model) {
        try {
            model.addAttribute("adminGlobalFeeConfiguration",
                    asMap(adminWorkspaceApiService.get(
                            jwt, "/api/admin/inspection-fees")));
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() != 404) {
                throw exception;
            }
            model.addAttribute("adminGlobalFeeConfiguration", null);
        }
        List<Map<String, Object>> categoryFees = asMaps(
                adminWorkspaceApiService.get(
                        jwt, "/api/admin/inspection-fee/categories"));
        List<Map<String, Object>> categories = asMaps(
                adminWorkspaceApiService.get(
                        jwt, "/api/admin/service-categories"));
        model.addAttribute("adminCategoryFees", categoryFees);
        model.addAttribute("adminCategoriesWithoutFees",
                categories.stream()
                        .filter(category -> categoryFees.stream().noneMatch(
                                fee -> java.util.Objects.equals(
                                        category.get("categoryId"),
                                        fee.get("categoryId"))))
                        .toList());
    }

    private void loadAdminComplaints(
            String jwt,
            String status,
            Long complaintId,
            Model model) {
        List<Map<String, Object>> complaints = asMaps(
                adminWorkspaceApiService.get(jwt, "/api/admin/complaints"));
        if (status != null && !status.isBlank()) {
            complaints = complaints.stream()
                    .filter(item -> status.equals(item.get("status")))
                    .toList();
        }
        model.addAttribute("adminComplaints", complaints);
        if (complaintId != null && complaintId > 0) {
            model.addAttribute("adminSelectedComplaint",
                    asMap(adminWorkspaceApiService.get(
                            jwt, "/api/admin/complaints/" + complaintId)));
        }
    }

    private void addQueryParameter(
            MultiValueMap<String, String> parameters,
            String key,
            String value) {
        if (value != null && !value.isBlank()) {
            parameters.add(key, value);
        }
    }

    private String renderDashboard(
            String role,
            String requestedTab,
            int requestedPage,
            HttpSession session,
            Model model) {

        Map<String, String> tabs = getTabsForRole(role);

        String activeTab = tabs.containsKey(requestedTab)
                ? requestedTab
                : "overview";

        String userName =
                (String) session.getAttribute("KC_FULL_NAME");

        String userEmail =
                (String) session.getAttribute("KC_EMAIL");

        if (userName == null || userName.isBlank()) {
            userName = "KaamConnect User";
        }

        if (userEmail == null) {
            userEmail = "";
        }

        model.addAttribute("tabs", tabs);
        model.addAttribute("role", role);
        model.addAttribute("activeNav", activeTab);
        model.addAttribute("activeTab", activeTab);
        model.addAttribute("pageTitle", tabs.get(activeTab));
        model.addAttribute("userName", userName);
        model.addAttribute("userEmail", userEmail);
        model.addAttribute(
                "isOverview",
                "overview".equals(activeTab)
        );

        if ("CUSTOMER".equals(role)
                && "overview".equals(activeTab)) {

            loadCustomerOverview(session, model);
        }

        /*
         * Customer account information is fetched only
         * when the customer selects My Account.
         */
        if ("CUSTOMER".equals(role)
                && "account".equals(activeTab)) {

            loadCustomerAccount(session, model);
        }
        
        /*
         * Customer Discover Services data.
         */
        if ("CUSTOMER".equals(role)
                && "discover".equals(activeTab)) {

            loadCustomerDiscovery(session, model);
        }

        /*
         * Customer My Jobs data.
         */

        if ("CUSTOMER".equals(role)
                && ("jobs".equals(activeTab)
                || "responses".equals(activeTab))) {

            loadCustomerJobs(session, model);
            if ("responses".equals(activeTab)) {
                loadCustomerResponseDetails(session, model);
            }
        }

        if ("CUSTOMER".equals(role)
                && "reviews".equals(activeTab)) {

            loadCustomerReviews(session, model);
        }

        if ("CUSTOMER".equals(role)
                && "complaints".equals(activeTab)) {

            loadCustomerComplaints(session, model);
        }
        
        /*
         * CUSTOMER INSPECTION HISTORY
         *
         * Load inspection records only when the customer
         * opens the Inspections workspace.
         */

        if ("CUSTOMER".equals(role)
                && "inspections".equals(activeTab)) {

            loadCustomerInspections(
                    session,
                    model,
                    requestedPage
            );
        }
        
        /*
         * CUSTOMER QUOTATION WORKSPACE
         */
        if ("CUSTOMER".equals(role)
                && "quotations".equals(activeTab)) {

            loadCustomerQuotations(session, model);
        }
        /*
         * Admin statistics are fetched only on Admin Overview.
         */
        if ("ADMIN".equals(role)
                && "overview".equals(activeTab)) {

            String jwt =
                    (String) session.getAttribute("KC_JWT");

            try {
                AdminDashboardStats stats =
                        adminDashboardService
                                .getDashboardStatistics(jwt);

                model.addAttribute("adminStats", stats);
                model.addAttribute("dashboardError", null);

            } catch (RestClientException
                    | IllegalStateException exception) {

                model.addAttribute("adminStats", null);

                model.addAttribute(
                        "dashboardError",
                        "We couldn't load platform statistics right now. "
                        + "Please check the backend connection and try again."
                );
            }
        }

        switch (role) {

            case "CUSTOMER":
                return "customer/dashboard";

            case "WORKER":
                return "worker/dashboard";

            case "ADMIN":
                return "admin/dashboard";

            default:
                return "redirect:/login";
        }
    }

 private void loadCustomerOverview(
         HttpSession session,
         Model model) {

     String jwt = (String) session.getAttribute("KC_JWT");
     model.addAttribute("overviewCategories", List.of());
     model.addAttribute("overviewBookings", List.of());
     model.addAttribute("customerDashboardStats", null);
     model.addAttribute("overviewStatisticsError", null);
     model.addAttribute("overviewBookingCount", null);
     model.addAttribute("overviewBookingError", null);
     model.addAttribute("overviewQuotationCount", null);
     model.addAttribute("overviewPendingQuotationCount", null);
     model.addAttribute("overviewQuotationError", null);
     model.addAttribute("overviewRepairJobCount", null);
     model.addAttribute("overviewRepairJobError", null);
     model.addAttribute("overviewOpenOpportunityCount", null);
     model.addAttribute("overviewOpportunityError", null);
     model.addAttribute("overviewLoadError", null);

     if (jwt == null || jwt.isBlank()) {
         model.addAttribute("overviewLoadError",
                 "Your session has expired. Please sign in again.");
         return;
     }

     try {
         model.addAttribute("customerDashboardStats",
                 customerWorkspaceApiService.getDashboardStatistics(jwt));
     } catch (RestClientException | IllegalStateException exception) {
         model.addAttribute("overviewStatisticsError",
                 "Your activity summary is temporarily unavailable.");
     }

     try {
         model.addAttribute("overviewCategories",
                 toMapList(customerWorkspaceApiService.getServiceCategories(jwt)));
     } catch (RestClientException | IllegalStateException
             | IllegalArgumentException exception) {
         model.addAttribute("overviewLoadError",
                 "Service categories are temporarily unavailable.");
     }

     try {
         Map<String, Object> page = toMap(
                 customerWorkspaceApiService.getCustomerBookings(jwt, 0, 5));
         if (page == null) {
             throw new IllegalStateException("Booking summary was not returned.");
         }
         model.addAttribute("overviewBookings",
                 toMapList(page.get("content")));
         model.addAttribute("overviewBookingCount",
                 page.get("totalElements"));
     } catch (RestClientException | IllegalStateException
             | IllegalArgumentException exception) {
         model.addAttribute("overviewBookingError",
                 "Your booking summary is temporarily unavailable.");
     }

     try {
         List<Map<String, Object>> quotations = toMapList(
                 customerWorkspaceApiService.getCustomerQuotations(jwt));
         long pendingCount = quotations.stream()
                 .filter(quotation -> "SUBMITTED".equals(
                         String.valueOf(quotation.get("quotationStatus"))))
                 .count();
         model.addAttribute("overviewQuotationCount", quotations.size());
         model.addAttribute("overviewPendingQuotationCount", pendingCount);
     } catch (RestClientException | IllegalStateException
             | IllegalArgumentException exception) {
         model.addAttribute("overviewQuotationError",
                 "Your quotation summary is temporarily unavailable.");
     }

     try {
         List<Map<String, Object>> repairJobs = toMapList(
                 customerWorkspaceApiService.getCustomerRepairJobs(jwt));
         model.addAttribute("overviewRepairJobCount", repairJobs.size());
     } catch (RestClientException | IllegalStateException
             | IllegalArgumentException exception) {
         model.addAttribute("overviewRepairJobError",
                 "Your repair-job summary is temporarily unavailable.");
     }

     try {
         List<Map<String, Object>> opportunities = toMapList(
                 customerWorkspaceApiService.getCustomerOpportunities(jwt));
         long openCount = opportunities.stream()
                 .filter(opportunity -> "OPEN".equals(
                         String.valueOf(opportunity.get("status"))))
                 .count();
         model.addAttribute("overviewOpenOpportunityCount", openCount);
     } catch (RestClientException | IllegalStateException
             | IllegalArgumentException exception) {
         model.addAttribute("overviewOpportunityError",
                 "Your posted-job summary is temporarily unavailable.");
     }
 }

 private void loadCustomerReviews(
         HttpSession session,
         Model model) {

     String jwt = (String) session.getAttribute("KC_JWT");
     try {
         model.addAttribute("customerReviews",
                 toMapList(customerWorkspaceApiService.getCustomerReviews(jwt)));
         model.addAttribute("customerReviewsError", null);
     } catch (Exception exception) {
         model.addAttribute("customerReviews", List.of());
         model.addAttribute("customerReviewsError",
                 "Unable to load your reviews right now.");
     }
 }

 private void loadCustomerComplaints(
         HttpSession session,
         Model model) {

     String jwt = (String) session.getAttribute("KC_JWT");
     try {
         model.addAttribute("customerComplaints",
                 toMapList(customerWorkspaceApiService.getCustomerComplaints(jwt)));
         model.addAttribute("customerComplaintsError", null);
     } catch (Exception exception) {
         model.addAttribute("customerComplaints", List.of());
         model.addAttribute("customerComplaintsError",
                 "Unable to load your complaints right now.");
     }
 }

 // ---------------------------------------------------------
 // CUSTOMER INSPECTION HISTORY
 // ---------------------------------------------------------

 private void loadCustomerInspections(
         HttpSession session,
         Model model,
         int page) {

     String jwt = (String) session.getAttribute("KC_JWT");

     model.addAttribute("inspectionPage", Math.max(0, page));

     if (jwt == null || jwt.isBlank()) {

         model.addAttribute(
                 "inspections",
                 List.of()
         );

         model.addAttribute(
                 "inspectionLoadError",
                 "Your session has expired. Please sign in again."
         );

         return;
     }

     try {

         var response =
                 customerWorkspaceApiService.getCustomerInspections(
                         jwt,
                         Math.max(0, page),
                         10
                 );

         Map<String, Object> pageData = toMap(response);

         if (pageData == null) {
             throw new IllegalStateException(
                     "Invalid inspection history response");
         }

         List<Map<String, Object>> inspections =
                 toMapList(pageData.get("content"));
         for (Map<String, Object> inspection : inspections) {
             addWorkflowDateDisplays(
                     inspection, List.of("createdAt", "startedAt",
                             "completedAt", "updatedAt"));
         }

         model.addAttribute("inspections", inspections);

         model.addAttribute(
                 "inspectionTotalPages",
                 pageData.get("totalPages")
         );

         model.addAttribute(
                 "inspectionTotalElements",
                 pageData.get("totalElements")
         );

         model.addAttribute(
                 "inspectionIsFirst",
                 pageData.get("first")
         );

         model.addAttribute(
                 "inspectionIsLast",
                 pageData.get("last")
         );

         model.addAttribute(
                 "inspectionLoadError",
                 null
         );

     } catch (RestClientException exception) {

         model.addAttribute("inspections", List.of());

         model.addAttribute(
                 "inspectionLoadError",
                 "Unable to retrieve your inspection history right now."
         );

     } catch (Exception exception) {

         model.addAttribute("inspections", List.of());

         model.addAttribute(
                 "inspectionLoadError",
                 "Something went wrong while loading inspections."
         );
     }
 }
 
//---------------------------------------------------------
//CUSTOMER QUOTATIONS
//---------------------------------------------------------


private void loadCustomerQuotations(
        HttpSession session,
        Model model) {

    String jwt = (String) session.getAttribute("KC_JWT");

    if (jwt == null || jwt.isBlank()) {
        model.addAttribute("quotations", List.of());
        model.addAttribute(
                "quotationLoadError",
                "Your session has expired. Please sign in again."
        );
        return;
    }

    try {
        var response =
                customerWorkspaceApiService.getCustomerQuotations(jwt);

        List<Map<String, Object>> quotations = toMapList(response);

        for (Map<String, Object> quotation : quotations) {
            addWorkflowDateDisplays(
                    quotation, List.of("submittedAt", "updatedAt",
                            "createdAt", "customerDecisionAt"));

            Object bookingIdValue = quotation.get("bookingId");

            if (!(bookingIdValue instanceof Number)) {
                quotation.put("inspectionFee", null);
                quotation.put("overallEstimatedCost", null);
                continue;
            }

            Long bookingId =
                    ((Number) bookingIdValue).longValue();

            try {
                var bookingResponse =
                        customerWorkspaceApiService.getCustomerBookingById(
                                jwt,
                                bookingId
                        );

                Map<String, Object> booking =
                        objectMapper.convertValue(
                                bookingResponse,
                                new TypeReference<Map<String, Object>>() {}
                        );

                java.math.BigDecimal repairAmount =
                        new java.math.BigDecimal(
                                quotation.get("totalAmount").toString()
                        );

                Object inspectionFeeValue =
                        booking.get("inspectionFee");

                if (inspectionFeeValue == null) {
                    quotation.put("inspectionFee", null);
                    quotation.put("overallEstimatedCost", null);
                    continue;
                }

                java.math.BigDecimal inspectionFee =
                        new java.math.BigDecimal(
                                inspectionFeeValue.toString()
                        );

                java.math.BigDecimal overallEstimatedCost =
                        repairAmount.add(inspectionFee);

                quotation.put("inspectionFee", inspectionFee);
                quotation.put(
                        "overallEstimatedCost",
                        overallEstimatedCost
                );

                quotation.put(
                        "currencyCode",
                        booking.get("currencyCode") != null
                                ? booking.get("currencyCode")
                                : quotation.get("currencyCode")
                );

            } catch (Exception bookingException) {

                // Do not present the repair amount as the overall cost
                // when the original booking fee could not be retrieved.
                quotation.put("inspectionFee", null);
                quotation.put("overallEstimatedCost", null);
            }
        }

        model.addAttribute("quotations", quotations);
        model.addAttribute("quotationLoadError", null);

    } catch (RestClientException exception) {

        model.addAttribute("quotations", List.of());
        model.addAttribute(
                "quotationLoadError",
                "Unable to retrieve your quotations right now."
        );

    } catch (Exception exception) {

        model.addAttribute("quotations", List.of());
        model.addAttribute(
                "quotationLoadError",
                "Something went wrong while loading your quotations."
        );
    }
}

/*
 * CUSTOMER DISCOVER SERVICES DATA
 */

private void loadCustomerDiscovery(
        HttpSession session,
        Model model) {

    String jwt =
            (String) session.getAttribute("KC_JWT");

    // Load service categories
    try {

        model.addAttribute(
                "serviceCategories",
                toMapList(
                        customerWorkspaceApiService
                                .getServiceCategories(jwt)
                )
        );

        model.addAttribute("discoveryLoadError", null);

    } catch (Exception exception) {

        model.addAttribute(
                "serviceCategories",
                List.of()
        );

        model.addAttribute(
                "discoveryLoadError",
                "We couldn't load services right now. "
                + "Please check your connection and try again."
        );
    }

    // Load customer's selected service location
    try {

        model.addAttribute(
                "serviceLocation",
                toMap(
                        customerWorkspaceApiService
                                .getServiceLocation(jwt)
                )
        );

    } catch (Exception exception) {

        model.addAttribute(
                "serviceLocation",
                null
        );
    }
}

/*
 * CUSTOMER MY JOBS DATA
 */

private void loadCustomerJobs(
        HttpSession session,
        Model model) {

    String jwt = (String) session.getAttribute("KC_JWT");

    try {

        List<Map<String, Object>> jobs =
                toMapList(
                        customerWorkspaceApiService
                                .getCustomerOpportunities(jwt)
                );

        int openCount = 0;
        int filledCount = 0;
        int closedCount = 0;
        int expiredCount = 0;
        long totalInterests = 0;

        for (Map<String, Object> job : jobs) {

            String status = String.valueOf(job.get("status"));

            switch (status) {
                case "OPEN" -> openCount++;
                case "FILLED" -> filledCount++;
                case "CLOSED" -> closedCount++;
                case "EXPIRED" -> expiredCount++;
                default -> {
                    // Unknown status is not silently counted.
                }
            }

            Object interestValue = job.get("interestCount");

            if (interestValue instanceof Number number) {
                totalInterests += number.longValue();
            }
        }

        model.addAttribute("customerJobs", jobs);
        model.addAttribute("jobsLoadError", null);

        model.addAttribute("totalJobsCount", jobs.size());
        model.addAttribute("openJobsCount", openCount);
        model.addAttribute("filledJobsCount", filledCount);
        model.addAttribute("closedJobsCount", closedCount);
        model.addAttribute("expiredJobsCount", expiredCount);
        model.addAttribute("totalWorkerInterests", totalInterests);

    } catch (Exception exception) {

        exception.printStackTrace();

        model.addAttribute("customerJobs", List.of());
        model.addAttribute("jobsLoadError",
                "We couldn't load your posted jobs. Please try again.");

        model.addAttribute("totalJobsCount", 0);
        model.addAttribute("openJobsCount", 0);
        model.addAttribute("filledJobsCount", 0);
        model.addAttribute("closedJobsCount", 0);
        model.addAttribute("expiredJobsCount", 0);
        model.addAttribute("totalWorkerInterests", 0);
    }
}

private void loadCustomerResponseDetails(
        HttpSession session,
        Model model) {
    String jwt = (String) session.getAttribute("KC_JWT");
    List<Map<String, Object>> jobs = new ArrayList<>();
    Object jobsValue = model.asMap().get("customerJobs");
    if (jobsValue instanceof List<?> values) {
        for (Object value : values) {
            if (value instanceof Map<?, ?> map) {
                Map<String, Object> job = new LinkedHashMap<>();
                map.forEach((key, item) -> {
                    if (key instanceof String stringKey) {
                        job.put(stringKey, item);
                    }
                });
                jobs.add(job);
            }
        }
    }

    List<Map<String, Object>> responseDetails = new ArrayList<>();
    String loadError = null;
    for (Map<String, Object> job : jobs) {
        Object count = job.get("interestCount");
        Object opportunityId = job.get("opportunityId");
        if (!(count instanceof Number number)
                || number.longValue() == 0
                || opportunityId == null) {
            continue;
        }
        try {
            Long id = Long.valueOf(opportunityId.toString());
            responseDetails.add(Map.of(
                    "job", job,
                    "interests", asMaps(
                            customerWorkspaceApiService
                                    .getOpportunityInterests(jwt, id))));
        } catch (RestClientException | IllegalStateException
                | NumberFormatException exception) {
            loadError = "Some worker responses could not be loaded.";
        }
    }

    model.addAttribute("responseDetails", responseDetails);
    model.addAttribute("responsesLoadError", loadError);
}
/*
 * CUSTOMER DISCOVER SERVICES - SPECIALISATIONS
 *
 * Browser -> Frontend Controller -> Backend API
 * JWT stays inside the server-side session.
 */

@GetMapping("/customer/discover/specialisations")
@ResponseBody
public ResponseEntity<?> getCustomerSpecialisations(
        @RequestParam Long categoryId,
        HttpSession session) {

    String jwt = (String) session.getAttribute("KC_JWT");

    if (jwt == null || jwt.isBlank()) {

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of(
                        "message",
                        "Your session has expired. Please log in again."
                ));
    }

    if (categoryId == null || categoryId <= 0) {

        return ResponseEntity
                .badRequest()
                .body(Map.of(
                        "message",
                        "Invalid service category."
                ));
    }

    try {

        List<Map<String, Object>> specialisations =
                toMapList(
                        customerWorkspaceApiService
                                .getServiceSpecialisations(
                                        jwt,
                                        categoryId
                                )
                );

        return ResponseEntity.ok(specialisations);

    } catch (Exception exception) {

        return ResponseEntity
                .status(HttpStatus.BAD_GATEWAY)
                .body(Map.of(
                        "message",
                        "Unable to load services. Please try again."
                ));
    }
}

    /*
     * CUSTOMER ACCOUNT DATA
     */

    private void loadCustomerAccount(
            HttpSession session,
            Model model) {

        String jwt =
                (String) session.getAttribute("KC_JWT");

        try {

            model.addAttribute(
                    "accountUser",
                    toMap(
                            customerWorkspaceApiService
                                    .getUserProfile(jwt)
                    )
            );

            model.addAttribute(
                    "customerProfile",
                    toMap(
                            customerWorkspaceApiService
                                    .getCustomerProfile(jwt)
                    )
            );

            model.addAttribute(
                    "customerAccount",
                    toMap(
                            customerWorkspaceApiService
                                    .getAccount(jwt)
                    )
            );

            model.addAttribute(
                    "customerAddresses",
                    toMapList(
                            customerWorkspaceApiService
                                    .getAddresses(jwt)
                    )
            );

            model.addAttribute("accountLoadError", null);

        } catch (Exception exception) {

            model.addAttribute(
                    "accountLoadError",
                    "We couldn't load your account information. "
                    + "Please check the backend connection and refresh."
            );

            model.addAttribute("accountUser", null);
            model.addAttribute("customerProfile", null);
            model.addAttribute("customerAccount", null);
            model.addAttribute("customerAddresses", List.of());
        }

        /*
         * These two sections are optional.
         * Their failure should not prevent the rest
         * of the Account workspace from loading.
         */

        try {

            model.addAttribute(
                    "serviceLocation",
                    toMap(
                            customerWorkspaceApiService
                                    .getServiceLocation(jwt)
                    )
            );

        } catch (Exception exception) {

            model.addAttribute("serviceLocation", null);
        }

        try {

            model.addAttribute(
                    "notificationPreferences",
                    toMap(
                            customerWorkspaceApiService
                                    .getNotificationPreferences(jwt)
                    )
            );

        } catch (Exception exception) {

            model.addAttribute(
                    "notificationPreferences",
                    null
            );
        }
    }

    /*
     * Convert Jackson ObjectNode / JsonNode / Map
     * into a normal Java Map for Thymeleaf.
     *
     * This prevents errors such as:
     * Property 'profilePhoto' cannot be found
     * on ObjectNode.
     */

    private Map<String, Object> toMap(Object value) {

        if (value == null) {
            return null;
        }

        return objectMapper.convertValue(
                value,
                new TypeReference<Map<String, Object>>() {}
        );
    }

    /*
     * Convert address responses into a list of Maps.
     */

    private List<Map<String, Object>> toMapList(Object value) {

        if (value == null) {
            return List.of();
        }

        return objectMapper.convertValue(
                value,
                new TypeReference<List<Map<String, Object>>>() {}
        );
    }

    /*
     * ROLE-BASED DASHBOARD NAVIGATION
     */

    private Map<String, String> getTabsForRole(String role) {

        Map<String, String> tabs = new LinkedHashMap<>();

        tabs.put("overview", "Overview");

        switch (role) {

            case "CUSTOMER":

                tabs.put("discover", "Discover Professionals");
                tabs.put("bookings", "My Bookings");
                tabs.put("inspections", "Inspections");
                tabs.put("quotations", "Quotations");
                tabs.put("jobs", "My Jobs");
                tabs.put("post-job", "Post a Job");
                tabs.put("responses", "Worker Responses");
                tabs.put("reviews", "My Reviews");
                tabs.put("complaints", "Complaints");
                tabs.put("account", "My Account");

                break;

            case "WORKER":

                tabs.put("requests", "Service Requests");
                tabs.put("inspections", "Inspections");
                tabs.put("quotations", "Quotations");
                tabs.put("active-jobs", "Active Jobs");
                tabs.put("opportunities", "Job Opportunities");
                tabs.put("interests", "My Interests");
                tabs.put("profile", "My Profile");
                tabs.put("services", "My Services");
                tabs.put("service-areas", "Service Areas");
                tabs.put("availability", "Availability");
                tabs.put("verification", "Verification");
                tabs.put("travel", "Travel Settings");
                tabs.put("reviews", "My Reviews");

                break;

            case "ADMIN":

                tabs.put("customers", "Customers");
                tabs.put("workers", "Workers");
                tabs.put("identity", "Identity Verification");
                tabs.put("skills", "Skill Verification");
                tabs.put("travel-origin", "Travel Origin Reviews");
                tabs.put("categories", "Service Categories");
                tabs.put("fees", "Inspection Fees");
                tabs.put("complaints", "Complaints");
                tabs.put("account", "Admin Account");

                break;

            default:
                break;
        }

        return tabs;
    }
}
