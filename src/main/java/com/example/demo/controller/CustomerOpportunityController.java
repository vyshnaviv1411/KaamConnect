package com.example.demo.controller;
import com.example.demo.dto.OpportunityRepostRequest;
import java.util.List;
import java.time.LocalDate;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.OpportunityRequest;
import com.example.demo.dto.OpportunityResponse;
import com.example.demo.dto.OpportunityBookingRequest;
import com.example.demo.dto.CustomerInspectionFeeQuoteResponse;
import com.example.demo.dto.CustomerBookingResponse;
import com.example.demo.dto.WorkerDailySlotsResponse;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.service.OpportunityService;
import com.example.demo.service.BookingService;
import com.example.demo.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/customer/opportunities")
public class CustomerOpportunityController {

    private final OpportunityService opportunityService;
    private final BookingService bookingService;
    private final UserService userService;

    public CustomerOpportunityController(
            OpportunityService opportunityService,
            BookingService bookingService,
            UserService userService) {

        this.opportunityService = opportunityService;
        this.bookingService = bookingService;
        this.userService = userService;
    }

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
                    "Only customers can access these operations");
        }

        return user.getUserId();
    }

    @PostMapping
    public ResponseEntity<OpportunityResponse> createOpportunity(
            Authentication authentication,
            @Valid @RequestBody OpportunityRequest request) {

        OpportunityResponse response =
                opportunityService.createOpportunity(
                        getLoggedInCustomerId(authentication),
                        request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<OpportunityResponse>> getMyOpportunities(
            Authentication authentication) {

        return ResponseEntity.ok(
                opportunityService.getCustomerOpportunities(
                        getLoggedInCustomerId(authentication)));
    }

    @GetMapping("/{opportunityId}/inspection-fee")
    public ResponseEntity<CustomerInspectionFeeQuoteResponse> getInspectionFee(
            Authentication authentication,
            @PathVariable Long opportunityId) {
        return ResponseEntity.ok(bookingService.getOpportunityInspectionFeeQuote(
                getLoggedInCustomerId(authentication), opportunityId));
    }

    @GetMapping("/{opportunityId}/availability")
    public ResponseEntity<WorkerDailySlotsResponse> getInspectionAvailability(
            Authentication authentication,
            @PathVariable Long opportunityId,
            @RequestParam LocalDate date) {
        return ResponseEntity.ok(bookingService.getOpportunityDailySlots(
                getLoggedInCustomerId(authentication), opportunityId, date));
    }

    @PostMapping("/{opportunityId}/inspection-booking")
    public ResponseEntity<CustomerBookingResponse> createInspectionBooking(
            Authentication authentication,
            @PathVariable Long opportunityId,
            @RequestBody OpportunityBookingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                bookingService.createOpportunityInspectionBooking(
                        getLoggedInCustomerId(authentication), opportunityId, request));
    }

    @GetMapping("/{opportunityId}")
    public ResponseEntity<OpportunityResponse> getOpportunity(
            Authentication authentication,
            @PathVariable Long opportunityId) {

        return ResponseEntity.ok(
                opportunityService.getCustomerOpportunity(
                        getLoggedInCustomerId(authentication),
                        opportunityId));
    }

    @PutMapping("/{opportunityId}")
    public ResponseEntity<OpportunityResponse> updateOpportunity(
            Authentication authentication,
            @PathVariable Long opportunityId,
            @Valid @RequestBody OpportunityRequest request) {

        return ResponseEntity.ok(
                opportunityService.updateOpportunity(
                        getLoggedInCustomerId(authentication),
                        opportunityId,
                        request));
    }

    @PatchMapping("/{opportunityId}/close")
    public ResponseEntity<OpportunityResponse> closeOpportunity(
            Authentication authentication,
            @PathVariable Long opportunityId) {

        return ResponseEntity.ok(
                opportunityService.closeOpportunity(
                        getLoggedInCustomerId(authentication),
                        opportunityId));
    }
    
    @PostMapping("/{opportunityId}/repost")
    public ResponseEntity<OpportunityResponse> repostExpiredOpportunity(
            Authentication authentication,
            @PathVariable Long opportunityId,
            @Valid @RequestBody OpportunityRepostRequest request) {

        OpportunityResponse response =
                opportunityService.repostExpiredOpportunity(
                        getLoggedInCustomerId(authentication),
                        opportunityId,
                        request
                );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }
}