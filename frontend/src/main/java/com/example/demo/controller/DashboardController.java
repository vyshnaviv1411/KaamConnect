
package com.example.demo.controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClientException;

import com.example.demo.dto.AdminDashboardStats;
import com.example.demo.service.AdminDashboardService;
import com.example.demo.service.CustomerWorkspaceApiService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ResponseBody;
@Controller
public class DashboardController {

    private final AdminDashboardService adminDashboardService;
    private final CustomerWorkspaceApiService customerWorkspaceApiService;
    private final ObjectMapper objectMapper;

    public DashboardController(
            AdminDashboardService adminDashboardService,
            CustomerWorkspaceApiService customerWorkspaceApiService,
            ObjectMapper objectMapper) {

        this.adminDashboardService = adminDashboardService;
        this.customerWorkspaceApiService = customerWorkspaceApiService;
        this.objectMapper = objectMapper;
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
            model.addAttribute("booking", booking);
            model.addAttribute("bookingLoadError", null);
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

             model.addAttribute(
                     "booking",
                     toMap(bookingResponse)
             );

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
            HttpSession session,
            Model model) {

    	return renderDashboard(
    	        "WORKER",
    	        tab,
    	        0,
    	        session,
    	        model
    	);
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(
            @RequestParam(defaultValue = "overview") String tab,
            HttpSession session,
            Model model) {

    	return renderDashboard(
    	        "ADMIN",
    	        tab,
    	        0,
    	        session,
    	        model
    	);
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
                && "jobs".equals(activeTab)) {

            loadCustomerJobs(session, model);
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
