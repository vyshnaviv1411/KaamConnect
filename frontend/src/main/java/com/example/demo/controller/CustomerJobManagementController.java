package com.example.demo.controller;

import java.util.List;
import java.util.Map;
import java.time.LocalDate;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientResponseException;

import com.example.demo.service.CustomerWorkspaceApiService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

@Controller
public class CustomerJobManagementController {

    private final CustomerWorkspaceApiService apiService;
    private final ObjectMapper objectMapper;

    public CustomerJobManagementController(
            CustomerWorkspaceApiService apiService,
            ObjectMapper objectMapper) {

        this.apiService = apiService;
        this.objectMapper = objectMapper;
    }

    // =====================================================
    // JOB DETAILS PAGE
    // =====================================================

    @GetMapping("/customer/jobs/{opportunityId}")
    public String jobDetails(
            @PathVariable Long opportunityId,
            HttpSession session,
            Model model) {

        String jwt = getJwt(session);

        if (jwt == null) {
            return "redirect:/login";
        }

        try {

            Map<String, Object> job = toMap(
                    apiService.getCustomerOpportunity(
                            jwt,
                            opportunityId
                    )
            );

            List<Map<String, Object>> photos = toMapList(
                    apiService.getOpportunityPhotos(
                            jwt,
                            opportunityId
                    )
            );

            List<Map<String, Object>> interests = toMapList(
                    apiService.getOpportunityInterests(
                            jwt,
                            opportunityId
                    )
            );

            model.addAttribute("job", job);
            model.addAttribute("jobPhotos", photos);
            model.addAttribute("jobInterests", interests);

            model.addAttribute("role", "CUSTOMER");
            model.addAttribute("activeNav", "jobs");
            model.addAttribute("pageTitle", "Job Details");
            model.addAttribute(
                    "userName",
                    session.getAttribute("KC_FULL_NAME")
            );
            model.addAttribute(
                    "userEmail",
                    session.getAttribute("KC_EMAIL")
            );

            model.addAttribute("pageError", null);

        } catch (RestClientResponseException exception) {

            model.addAttribute("job", null);
            model.addAttribute("jobPhotos", List.of());
            model.addAttribute("jobInterests", List.of());
            model.addAttribute(
                    "pageError",
                    "Unable to load this job. It may no longer be available."
            );

            model.addAttribute("role", "CUSTOMER");
            model.addAttribute("activeNav", "jobs");
            model.addAttribute("pageTitle", "Job Details");
            model.addAttribute(
                    "userName",
                    session.getAttribute("KC_FULL_NAME")
            );
            model.addAttribute(
                    "userEmail",
                    session.getAttribute("KC_EMAIL")
            );
        }

        return "customer/job-details";
    }

    // =====================================================
    // EDIT JOB PAGE
    // =====================================================

    @GetMapping("/customer/jobs/{opportunityId}/edit")
    public String editJobPage(
            @PathVariable Long opportunityId,
            HttpSession session,
            Model model) {

        String jwt = getJwt(session);

        if (jwt == null) {
            return "redirect:/login";
        }

        try {

            Map<String, Object> job = toMap(
                    apiService.getCustomerOpportunity(
                            jwt,
                            opportunityId
                    )
            );

            if (!"OPEN".equals(String.valueOf(job.get("status")))) {
                return "redirect:/customer/jobs/" + opportunityId;
            }

            model.addAttribute("job", job);

            model.addAttribute(
                    "categories",
                    toMapList(apiService.getServiceCategories(jwt))
            );

            model.addAttribute(
                    "addresses",
                    toMapList(apiService.getAddresses(jwt))
            );

            model.addAttribute("role", "CUSTOMER");
            model.addAttribute("activeNav", "jobs");
            model.addAttribute("pageTitle", "Edit Job");
            model.addAttribute(
                    "userName",
                    session.getAttribute("KC_FULL_NAME")
            );
            model.addAttribute(
                    "userEmail",
                    session.getAttribute("KC_EMAIL")
            );

        } catch (RestClientResponseException exception) {

            return "redirect:/customer/dashboard?tab=jobs";
        }

        return "customer/edit-job";
    }

    // =====================================================
    // UPDATE JOB
    // =====================================================

    @PutMapping("/customer/api/jobs/{opportunityId}")
    @ResponseBody
    public ResponseEntity<?> updateJob(
            @PathVariable Long opportunityId,
            @RequestBody Map<String, Object> request,
            HttpSession session) {

        String jwt = getJwt(session);

        if (jwt == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Session expired. Please log in again."));
        }

        try {

            JsonNode response = apiService.updateOpportunity(
                    jwt,
                    opportunityId,
                    request
            );

            return ResponseEntity.ok(response);

        } catch (RestClientResponseException exception) {

            return ResponseEntity.status(exception.getStatusCode())
                    .body(errorBody(exception));

        } catch (Exception exception) {

            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("message", "Unable to update this job."));
        }
    }

    // =====================================================
    // CLOSE JOB
    // =====================================================

    @PatchMapping("/customer/api/jobs/{opportunityId}/close")
    @ResponseBody
    public ResponseEntity<?> closeJob(
            @PathVariable Long opportunityId,
            HttpSession session) {

        String jwt = getJwt(session);

        if (jwt == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Session expired. Please log in again."));
        }

        try {

            JsonNode response = apiService.closeOpportunity(
                    jwt,
                    opportunityId
            );

            return ResponseEntity.ok(response);

        } catch (RestClientResponseException exception) {

            return ResponseEntity.status(exception.getStatusCode())
                    .body(errorBody(exception));

        } catch (Exception exception) {

            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("message", "Unable to close this job."));
        }
    }

    // =====================================================
    // ACCEPT INTEREST
    // =====================================================

    @PatchMapping(
            "/customer/api/jobs/{opportunityId}/interests/{interestId}/accept"
    )
    @ResponseBody
    public ResponseEntity<?> acceptInterest(
            @PathVariable Long opportunityId,
            @PathVariable Long interestId,
            HttpSession session) {

        String jwt = getJwt(session);

        if (jwt == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Session expired. Please log in again."));
        }

        try {

            return ResponseEntity.ok(
                    apiService.acceptOpportunityInterest(
                            jwt,
                            opportunityId,
                            interestId
                    )
            );

        } catch (RestClientResponseException exception) {

            return ResponseEntity.status(exception.getStatusCode())
                    .body(errorBody(exception));
        }
    }

    // =====================================================
    // REJECT INTEREST
    // =====================================================

    @PatchMapping(
            "/customer/api/jobs/{opportunityId}/interests/{interestId}/reject"
    )
    @ResponseBody
    public ResponseEntity<?> rejectInterest(
            @PathVariable Long opportunityId,
            @PathVariable Long interestId,
            HttpSession session) {

        String jwt = getJwt(session);

        if (jwt == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Session expired. Please log in again."));
        }

        try {

            return ResponseEntity.ok(
                    apiService.rejectOpportunityInterest(
                            jwt,
                            opportunityId,
                            interestId
                    )
            );

        } catch (RestClientResponseException exception) {

            return ResponseEntity.status(exception.getStatusCode())
                    .body(errorBody(exception));
        }
    }

    @GetMapping("/customer/api/jobs/{opportunityId}/inspection-fee")
    @ResponseBody
    public ResponseEntity<?> getOpportunityInspectionFee(
            @PathVariable Long opportunityId,
            HttpSession session) {
        String jwt = getJwt(session);
        if (jwt == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Session expired. Please log in again."));
        }
        try {
            return ResponseEntity.ok(
                    apiService.getOpportunityInspectionFee(jwt, opportunityId));
        } catch (RestClientResponseException exception) {
            return ResponseEntity.status(exception.getStatusCode())
                    .body(errorBody(exception));
        }
    }

    @GetMapping("/customer/api/jobs/{opportunityId}/availability")
    @ResponseBody
    public ResponseEntity<?> getOpportunityAvailability(
            @PathVariable Long opportunityId,
            @RequestParam LocalDate date,
            HttpSession session) {
        String jwt = getJwt(session);
        if (jwt == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Session expired. Please log in again."));
        }
        try {
            return ResponseEntity.ok(apiService.getOpportunityAvailability(
                    jwt, opportunityId, date.toString()));
        } catch (RestClientResponseException exception) {
            return ResponseEntity.status(exception.getStatusCode())
                    .body(errorBody(exception));
        }
    }

    @PostMapping("/customer/api/jobs/{opportunityId}/inspection-booking")
    @ResponseBody
    public ResponseEntity<?> createOpportunityInspectionBooking(
            @PathVariable Long opportunityId,
            @RequestBody Map<String, Object> request,
            HttpSession session) {
        String jwt = getJwt(session);
        if (jwt == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Session expired. Please log in again."));
        }
        if (request == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Inspection booking details are required."));
        }
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(
                    apiService.createOpportunityInspectionBooking(
                            jwt, opportunityId, request));
        } catch (RestClientResponseException exception) {
            return ResponseEntity.status(exception.getStatusCode())
                    .body(errorBody(exception));
        }
    }

    // =====================================================
    // DISPLAY PHOTO THROUGH FRONTEND SESSION
    // =====================================================

    @GetMapping("/customer/jobs/{opportunityId}/photos/{photoId}")
    @ResponseBody
    public ResponseEntity<byte[]> displayJobPhoto(
            @PathVariable Long opportunityId,
            @PathVariable Long photoId,
            HttpSession session) {

        String jwt = getJwt(session);

        if (jwt == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        try {

            ResponseEntity<byte[]> response =
                    apiService.getOpportunityPhoto(
                            jwt,
                            opportunityId,
                            photoId
                    );

            HttpHeaders headers = new HttpHeaders();

            MediaType contentType = response.getHeaders().getContentType();

            if (contentType != null) {
                headers.setContentType(contentType);
            }

            headers.setCacheControl("private, max-age=300");
            headers.set("X-Content-Type-Options", "nosniff");

            return new ResponseEntity<>(
                    response.getBody(),
                    headers,
                    response.getStatusCode()
            );

        } catch (RestClientResponseException exception) {

            return ResponseEntity.status(exception.getStatusCode()).build();
        }
    }

 // =====================================================
 // REPOST EXPIRED JOB PAGE
 // =====================================================

 @GetMapping("/customer/jobs/{opportunityId}/repost")
 public String repostJobPage(
         @PathVariable Long opportunityId,
         HttpSession session,
         Model model) {

     String jwt = getJwt(session);

     if (jwt == null) {
         return "redirect:/login";
     }

     try {

         Map<String, Object> job = toMap(
                 apiService.getCustomerOpportunity(jwt, opportunityId)
         );

         if (!"EXPIRED".equals(String.valueOf(job.get("status")))) {
             return "redirect:/customer/jobs/" + opportunityId;
         }

         model.addAttribute("job", job);
         model.addAttribute("role", "CUSTOMER");
         model.addAttribute("activeNav", "jobs");
         model.addAttribute("pageTitle", "Repost Job");
         model.addAttribute("userName", session.getAttribute("KC_FULL_NAME"));
         model.addAttribute("userEmail", session.getAttribute("KC_EMAIL"));

         return "customer/repost-job";

     } catch (RestClientResponseException exception) {

         return "redirect:/customer/dashboard?tab=jobs";
     }
 }


 // =====================================================
 // REPOST EXPIRED JOB ACTION
 // =====================================================

 @PostMapping("/customer/api/jobs/{opportunityId}/repost")
 @ResponseBody
 public ResponseEntity<?> repostJob(
         @PathVariable Long opportunityId,
         @RequestBody Map<String, Object> request,
         HttpSession session) {

     String jwt = getJwt(session);

     if (jwt == null) {
         return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                 .body(Map.of("message", "Session expired. Please log in again."));
     }

     try {

         JsonNode response = apiService.repostExpiredOpportunity(
                 jwt,
                 opportunityId,
                 request
         );

         return ResponseEntity.status(HttpStatus.CREATED).body(response);

     } catch (RestClientResponseException exception) {

         return ResponseEntity.status(exception.getStatusCode())
                 .body(errorBody(exception));

     } catch (Exception exception) {

         return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                 .body(Map.of("message", "Unable to repost this job."));
     }
 }
    
    // =====================================================
    // HELPERS
    // =====================================================

    private String getJwt(HttpSession session) {

        String jwt = (String) session.getAttribute("KC_JWT");

        return (jwt == null || jwt.isBlank()) ? null : jwt;
    }

    private Map<String, Object> toMap(Object value) {

        if (value == null) {
            return null;
        }

        return objectMapper.convertValue(
                value,
                new TypeReference<Map<String, Object>>() {}
        );
    }

    private List<Map<String, Object>> toMapList(Object value) {

        if (value == null) {
            return List.of();
        }

        return objectMapper.convertValue(
                value,
                new TypeReference<List<Map<String, Object>>>() {}
        );
    }

    private Map<String, Object> errorBody(
            RestClientResponseException exception) {

        try {

            JsonNode body = objectMapper.readTree(
                    exception.getResponseBodyAsString()
            );

            String message = body.hasNonNull("message")
                    ? body.get("message").asText()
                    : exception.getStatusText();

            return Map.of("message", message);

        } catch (Exception ignored) {

            return Map.of(
                    "message",
                    exception.getStatusText() == null
                            ? "The request could not be completed."
                            : exception.getStatusText()
            );
        }
    }
}