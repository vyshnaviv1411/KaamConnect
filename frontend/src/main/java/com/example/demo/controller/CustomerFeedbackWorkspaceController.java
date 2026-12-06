package com.example.demo.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import com.example.demo.service.CustomerWorkspaceApiService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpSession;

@Controller
public class CustomerFeedbackWorkspaceController {

    private final CustomerWorkspaceApiService apiService;
    private final ObjectMapper objectMapper;

    public CustomerFeedbackWorkspaceController(
            CustomerWorkspaceApiService apiService,
            ObjectMapper objectMapper) {
        this.apiService = apiService;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/customer/api/complaints/jobs/{jobId}")
    @ResponseBody
    public ResponseEntity<?> submitComplaint(
            @PathVariable Long jobId,
            @RequestBody Map<String, String> request,
            HttpSession session) {

        String jwt = (String) session.getAttribute("KC_JWT");
        if (jwt == null || jwt.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Your session has expired. Please sign in again."));
        }
        if (jobId == null || jobId <= 0 || request == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Please provide valid complaint details."));
        }

        String subject = request.get("subject");
        String description = request.get("description");
        if (subject == null || subject.isBlank() || subject.trim().length() > 150) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Enter a complaint subject up to 150 characters."));
        }
        if (description == null || description.isBlank()
                || description.trim().length() > 2000) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Enter a complaint description up to 2000 characters."));
        }

        try {
            JsonNode response = apiService.createCustomerComplaint(
                    jwt,
                    jobId,
                    Map.of("subject", subject.trim(), "description", description.trim()));
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RestClientResponseException exception) {
            return ResponseEntity.status(exception.getStatusCode())
                    .body(errorBody(exception));
        } catch (RestClientException exception) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("message", "The complaint service is temporarily unavailable."));
        }
    }

    private Object errorBody(RestClientResponseException exception) {
        try {
            return objectMapper.readTree(exception.getResponseBodyAsString());
        } catch (Exception ignored) {
            return Map.of("message", "The complaint request could not be completed.");
        }
    }
}
