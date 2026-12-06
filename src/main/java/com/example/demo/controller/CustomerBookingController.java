package com.example.demo.controller;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.core.io.Resource;

import com.example.demo.dto.CustomerBookingCancellationRequest;
import com.example.demo.dto.CustomerBookingRequest;
import com.example.demo.dto.CustomerBookingResponse;
import com.example.demo.dto.ContactSharingConsentRequest;
import com.example.demo.dto.CustomerInspectionFeeQuoteRequest;
import com.example.demo.dto.CustomerInspectionFeeQuoteResponse;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.service.BookingService;
import com.example.demo.service.UserService;
import com.example.demo.service.WorkerService;

import jakarta.validation.Valid;
import com.example.demo.dto.BookingRescheduleRequest;
import com.example.demo.dto.BookingRescheduleDecisionRequest;
@RestController
@RequestMapping("/api/customer/bookings")
public class CustomerBookingController {

    private final BookingService bookingService;
    private final UserService userService;
    private final WorkerService workerService;

    public CustomerBookingController(
            BookingService bookingService,
            UserService userService,
            WorkerService workerService) {

        this.bookingService = bookingService;
        this.userService = userService;
        this.workerService = workerService;
    }

    private Long getLoggedInCustomerId(Authentication authentication) {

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

        if (user.getRole() != Role.CUSTOMER) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only customers can access customer booking operations");
        }

        return user.getUserId();
    }

    // 1. GET INSPECTION FEE QUOTATION

    @PostMapping("/inspection-fee")
    public ResponseEntity<CustomerInspectionFeeQuoteResponse>
    getInspectionFeeQuote(
            Authentication authentication,
            @Valid @RequestBody CustomerInspectionFeeQuoteRequest request) {

        Long userId = getLoggedInCustomerId(authentication);

        CustomerInspectionFeeQuoteResponse response =
                bookingService.getCustomerInspectionFeeQuote(userId, request);

        return ResponseEntity.ok(response);
    }

    // 2. CREATE CUSTOMER BOOKING

    @PostMapping
    public ResponseEntity<CustomerBookingResponse> createBooking(
            Authentication authentication,
            @Valid @RequestBody CustomerBookingRequest request) {

        Long userId = getLoggedInCustomerId(authentication);

        CustomerBookingResponse response =
                bookingService.createCustomerBooking(userId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 3. GET CUSTOMER BOOKING HISTORY

    @GetMapping
    public ResponseEntity<Page<CustomerBookingResponse>> getCustomerBookings(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Long userId = getLoggedInCustomerId(authentication);

        Page<CustomerBookingResponse> response =
                bookingService.getCustomerBookings(userId, page, size);

        return ResponseEntity.ok(response);
    }

    // 4. GET CUSTOMER BOOKING DETAILS

    @GetMapping("/{bookingId}")
    public ResponseEntity<CustomerBookingResponse> getBookingById(
            Authentication authentication,
            @PathVariable Long bookingId) {

        Long userId = getLoggedInCustomerId(authentication);

        CustomerBookingResponse response =
                bookingService.getCustomerBookingById(userId, bookingId);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{bookingId}/professional/photo")
    public ResponseEntity<Resource> getAssignedProfessionalPhoto(
            Authentication authentication,
            @PathVariable Long bookingId) {
        Long userId = getLoggedInCustomerId(authentication);
        CustomerBookingResponse booking =
                bookingService.getCustomerBookingById(userId, bookingId);
        String contentType =
                workerService.getWorkerProfilePhotoContentTypeByProfileId(
                        booking.getWorkerProfileId());
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .header(HttpHeaders.CACHE_CONTROL, "private, max-age=300")
                .body(workerService.getWorkerProfilePhotoByProfileId(
                        booking.getWorkerProfileId()));
    }

    @PatchMapping("/{bookingId}/contact-sharing-consent")
    public ResponseEntity<CustomerBookingResponse> updateContactSharingConsent(
            Authentication authentication,
            @PathVariable Long bookingId,
            @Valid @RequestBody ContactSharingConsentRequest request) {
        Long userId = getLoggedInCustomerId(authentication);
        return ResponseEntity.ok(
                bookingService.updateCustomerContactSharingConsent(
                        userId, bookingId, request));
    }

    // 5. CANCEL CUSTOMER BOOKING

    @PatchMapping("/{bookingId}/cancel")
    public ResponseEntity<CustomerBookingResponse> cancelBooking(
            Authentication authentication,
            @PathVariable Long bookingId,
            @Valid @RequestBody CustomerBookingCancellationRequest request) {

        Long userId = getLoggedInCustomerId(authentication);

        CustomerBookingResponse response =
                bookingService.cancelCustomerBooking(userId, bookingId, request);

        return ResponseEntity.ok(response);
    }
    
 // 6. REQUEST BOOKING RESCHEDULE

    @PostMapping("/{bookingId}/reschedule")
    public ResponseEntity<CustomerBookingResponse> requestReschedule(
            Authentication authentication,
            @PathVariable Long bookingId,
            @Valid @RequestBody BookingRescheduleRequest request) {

        Long userId = getLoggedInCustomerId(authentication);

        return ResponseEntity.ok(
                bookingService.requestCustomerBookingReschedule(
                        userId, bookingId, request));
    }


    // 7. RESPOND TO WORKER RESCHEDULE PROPOSAL

    @PatchMapping("/{bookingId}/reschedule/respond")
    public ResponseEntity<CustomerBookingResponse> respondToReschedule(
            Authentication authentication,
            @PathVariable Long bookingId,
            @Valid @RequestBody BookingRescheduleDecisionRequest request) {

        Long userId = getLoggedInCustomerId(authentication);

        return ResponseEntity.ok(
                bookingService.respondToWorkerReschedule(
                        userId, bookingId, request));
    }
}