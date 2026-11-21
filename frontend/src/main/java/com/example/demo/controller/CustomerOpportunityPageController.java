
package com.example.demo.controller;

import java.util.List;
import java.util.Map;
import java.util.Map;
import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.service.CustomerWorkspaceApiService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Controller
public class CustomerOpportunityPageController {

    private final CustomerWorkspaceApiService apiService;
    private final ObjectMapper objectMapper;

    public CustomerOpportunityPageController(
            CustomerWorkspaceApiService apiService,
            ObjectMapper objectMapper) {

        this.apiService = apiService;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/customer/post-job")
    public String postJobPage(
            HttpSession session,
            Model model) {

        String jwt = (String) session.getAttribute("KC_JWT");

        if (jwt == null || jwt.isBlank()) {
            return "redirect:/login";
        }

        model.addAttribute("role", "CUSTOMER");
        model.addAttribute("activeNav", "post-job");
        model.addAttribute("pageTitle", "Post a Job");

        model.addAttribute(
                "userName",
                session.getAttribute("KC_FULL_NAME"));

        model.addAttribute(
                "userEmail",
                session.getAttribute("KC_EMAIL"));

        try {

            // Convert category JsonNodes into normal Java Maps.
            List<Map<String, Object>> categories =
                    toMapList(
                            apiService.getServiceCategories(jwt)
                    );

            // Convert address JsonNodes into normal Java Maps.
            List<Map<String, Object>> addresses =
                    toMapList(
                            apiService.getAddresses(jwt)
                    );

            model.addAttribute("categories", categories);
            model.addAttribute("addresses", addresses);

            model.addAttribute("pageError", null);

        } catch (Exception exception) {

            model.addAttribute("categories", List.of());
            model.addAttribute("addresses", List.of());

            model.addAttribute(
                    "pageError",
                    "Unable to load your categories or saved addresses."
            );
        }

        return "customer/post-job";
    }


@PostMapping("/customer/api/opportunities")
@ResponseBody
public ResponseEntity<?> createOpportunity(
        HttpSession session,
        @RequestBody Map<String, Object> request) {

    String jwt = (String) session.getAttribute("KC_JWT");

    if (jwt == null || jwt.isBlank()) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body("Your session has expired. Please log in again.");
    }

    try {

        String result = apiService.createOpportunity(jwt, request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .body(result);

    } catch (RestClientResponseException exception) {

        return ResponseEntity.status(exception.getStatusCode())
                .body(exception.getResponseBodyAsString());

    } catch (Exception exception) {

        exception.printStackTrace();

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body("Unable to post your job right now.");
    }
}


@PostMapping(
        value = "/customer/api/opportunities/{opportunityId}/photos",
        consumes = "multipart/form-data"
)
@ResponseBody
public ResponseEntity<?> uploadPhotos(
        HttpSession session,
        @PathVariable Long opportunityId,
        @RequestParam("files") List<MultipartFile> files) {

    String jwt = (String) session.getAttribute("KC_JWT");

    if (jwt == null || jwt.isBlank()) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body("Your session has expired. Please log in again.");
    }

    try {

        String result = apiService.uploadOpportunityPhotos(
                jwt, opportunityId, files
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                .body(result);

    } catch (RestClientResponseException exception) {

        return ResponseEntity.status(exception.getStatusCode())
                .body(exception.getResponseBodyAsString());

    } catch (Exception exception) {

        exception.printStackTrace();

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body("The job was posted, but photo upload failed. You can retry.");
    }
}

    /*
     * Convert Jackson JsonNode / ObjectNode responses
     * into normal Java Maps for Thymeleaf.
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
}
