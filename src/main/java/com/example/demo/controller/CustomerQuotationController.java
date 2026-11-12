
package com.example.demo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.QuotationDecisionRequest;
import com.example.demo.dto.QuotationResponse;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.service.QuotationService;
import com.example.demo.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/customer/quotations")
public class CustomerQuotationController {

    private final QuotationService quotationService;
    private final UserService userService;

    public CustomerQuotationController(
            QuotationService quotationService,
            UserService userService) {

        this.quotationService = quotationService;
        this.userService = userService;
    }

    // =====================================================
    // GET LOGGED-IN CUSTOMER ID
    // =====================================================

    private Long getLoggedInCustomerId(
            Authentication authentication) {

        if (authentication == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication is required");
        }

        User user = userService.getUserByEmail(
                authentication.getName())
                .orElseThrow(() ->
                        new org.springframework.web.server.ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Authenticated user not found"));

        if (user.getRole() != Role.CUSTOMER) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only customers can access quotation operations");
        }

        return user.getUserId();
    }

    // =====================================================
    // 1. GET CUSTOMER QUOTATION
    // =====================================================

    @GetMapping("/{quotationId}")
    public ResponseEntity<QuotationResponse> getQuotation(
            Authentication authentication,
            @PathVariable Long quotationId) {

        return ResponseEntity.ok(
                quotationService.getCustomerQuotation(
                        getLoggedInCustomerId(authentication),
                        quotationId));
    }

    // =====================================================
    // 2. GET QUOTATION HISTORY FOR AN INSPECTION
    // =====================================================

    @GetMapping("/inspection/{inspectionId}/history")
    public ResponseEntity<List<QuotationResponse>> getQuotationHistory(
            Authentication authentication,
            @PathVariable Long inspectionId) {

        return ResponseEntity.ok(
                quotationService.getCustomerQuotationHistory(
                        getLoggedInCustomerId(authentication),
                        inspectionId));
    }

    // =====================================================
    // 3. APPROVE QUOTATION
    // =====================================================

    @PostMapping("/{quotationId}/approve")
    public ResponseEntity<QuotationResponse> approveQuotation(
            Authentication authentication,
            @PathVariable Long quotationId) {

        return ResponseEntity.ok(
                quotationService.approveQuotation(
                        getLoggedInCustomerId(authentication),
                        quotationId));
    }

    // =====================================================
    // 4. REJECT QUOTATION
    // =====================================================

    @PostMapping("/{quotationId}/reject")
    public ResponseEntity<QuotationResponse> rejectQuotation(
            Authentication authentication,
            @PathVariable Long quotationId,
            @Valid @RequestBody QuotationDecisionRequest request) {

        return ResponseEntity.ok(
                quotationService.rejectQuotation(
                        getLoggedInCustomerId(authentication),
                        quotationId,
                        request.getReason()));
    }

    // =====================================================
    // 5. REQUEST QUOTATION REVISION
    // =====================================================

    @PostMapping("/{quotationId}/request-revision")
    public ResponseEntity<QuotationResponse> requestRevision(
            Authentication authentication,
            @PathVariable Long quotationId,
            @Valid @RequestBody QuotationDecisionRequest request) {

        return ResponseEntity.ok(
                quotationService.requestQuotationRevision(
                        getLoggedInCustomerId(authentication),
                        quotationId,
                        request.getReason()));
    }
    
    @GetMapping
    public ResponseEntity<List<QuotationResponse>> getMyQuotations(
            Authentication authentication) {

        return ResponseEntity.ok(
                quotationService.getCustomerQuotations(
                        getLoggedInCustomerId(authentication)));
    }
}
