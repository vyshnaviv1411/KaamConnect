package com.example.demo.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.QuotationRequest;
import com.example.demo.dto.QuotationResponse;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.service.QuotationService;
import com.example.demo.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/worker")
public class WorkerQuotationController {

    private final QuotationService quotationService;
    private final UserService userService;

    public WorkerQuotationController(
            QuotationService quotationService,
            UserService userService) {

        this.quotationService = quotationService;
        this.userService = userService;
    }

    private Long getLoggedInWorkerId(Authentication authentication) {

        if (authentication == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication is required");
        }

        User user = userService.getUserByEmail(authentication.getName())
                .orElseThrow(() ->
                        new org.springframework.web.server.ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Authenticated user not found"));

        if (user.getRole() != Role.WORKER) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only workers can access quotation operations");
        }

        return user.getUserId();
    }

    // 1. CREATE DRAFT QUOTATION

    @PostMapping("/inspections/{inspectionId}/quotations")
    public ResponseEntity<QuotationResponse> createDraftQuotation(
            Authentication authentication,
            @PathVariable Long inspectionId,
            @Valid @RequestBody QuotationRequest request) {

        Long userId = getLoggedInWorkerId(authentication);

        QuotationResponse response =
                quotationService.createDraftQuotation(
                        userId,
                        inspectionId,
                        request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 2. GET WORKER QUOTATION DETAILS

    @GetMapping("/quotations/{quotationId}")
    public ResponseEntity<QuotationResponse> getQuotation(
            Authentication authentication,
            @PathVariable Long quotationId) {

        Long userId = getLoggedInWorkerId(authentication);

        return ResponseEntity.ok(
                quotationService.getWorkerQuotation(
                        userId,
                        quotationId));
    }
}