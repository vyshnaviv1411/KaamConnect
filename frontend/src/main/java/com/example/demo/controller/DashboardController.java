
package com.example.demo.controller;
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
            HttpSession session,
            Model model) {

        return renderDashboard("CUSTOMER", tab, session, model);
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

    @GetMapping("/worker/dashboard")
    public String workerDashboard(
            @RequestParam(defaultValue = "overview") String tab,
            HttpSession session,
            Model model) {

        return renderDashboard("WORKER", tab, session, model);
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(
            @RequestParam(defaultValue = "overview") String tab,
            HttpSession session,
            Model model) {

        return renderDashboard("ADMIN", tab, session, model);
    }

    private String renderDashboard(
            String role,
            String requestedTab,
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
