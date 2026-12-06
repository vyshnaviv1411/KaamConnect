package com.example.demo.controller;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.WorkerBookingResponse;
import com.example.demo.dto.ContactSharingConsentRequest;
import com.example.demo.dto.WorkerBookingRejectionRequest;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.service.BookingService;
import com.example.demo.service.UserService;
import com.example.demo.dto.WorkerBookingCancellationRequest;
import jakarta.validation.Valid;
import com.example.demo.dto.BookingRescheduleRequest;
import com.example.demo.dto.BookingRescheduleDecisionRequest;
@RestController
@RequestMapping("/api/worker/bookings")
public class WorkerBookingController {

    private final BookingService bookingService;
    private final UserService userService;

    public WorkerBookingController(
            BookingService bookingService,
            UserService userService) {

        this.bookingService = bookingService;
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
                    "Only workers can access worker booking operations");
        }

        return user.getUserId();
    }


    // 1. GET INCOMING BOOKING REQUESTS

    @GetMapping("/requests")
    public ResponseEntity<Page<WorkerBookingResponse>> getBookingRequests(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Long userId = getLoggedInWorkerId(authentication);

        Page<WorkerBookingResponse> response =
                bookingService.getWorkerBookingRequests(
                        userId,
                        page,
                        size);

        return ResponseEntity.ok(response);
    }

    // GET ALL BOOKINGS ASSIGNED TO THE WORKER

    @GetMapping
    public ResponseEntity<Page<WorkerBookingResponse>> getWorkerBookings(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Long userId = getLoggedInWorkerId(authentication);
        return ResponseEntity.ok(
                bookingService.getWorkerBookings(userId, page, size));
    }


    // 2. GET BOOKING DETAILS

    @GetMapping("/{bookingId}")
    public ResponseEntity<WorkerBookingResponse> getBookingById(
            Authentication authentication,
            @PathVariable Long bookingId) {

        Long userId = getLoggedInWorkerId(authentication);

        WorkerBookingResponse response =
                bookingService.getWorkerBookingById(userId, bookingId);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{bookingId}/contact-sharing-consent")
    public ResponseEntity<WorkerBookingResponse> updateContactSharingConsent(
            Authentication authentication,
            @PathVariable Long bookingId,
            @Valid @RequestBody ContactSharingConsentRequest request) {
        Long userId = getLoggedInWorkerId(authentication);
        return ResponseEntity.ok(
                bookingService.updateWorkerContactSharingConsent(
                        userId, bookingId, request));
    }


    // 3. ACCEPT BOOKING

    @PostMapping("/{bookingId}/accept")
    public ResponseEntity<WorkerBookingResponse> acceptBooking(
            Authentication authentication,
            @PathVariable Long bookingId) {

        Long userId = getLoggedInWorkerId(authentication);

        WorkerBookingResponse response =
                bookingService.acceptWorkerBooking(userId, bookingId);

        return ResponseEntity.ok(response);
    }


    // 4. REJECT BOOKING

    @PostMapping("/{bookingId}/reject")
    public ResponseEntity<WorkerBookingResponse> rejectBooking(
            Authentication authentication,
            @PathVariable Long bookingId,
            @Valid @RequestBody WorkerBookingRejectionRequest request) {

        Long userId = getLoggedInWorkerId(authentication);

        WorkerBookingResponse response =
                bookingService.rejectWorkerBooking(
                        userId,
                        bookingId,
                        request);

        return ResponseEntity.ok(response);
    }
    
 // 5. CANCEL / WITHDRAW ACCEPTED BOOKING

    @PostMapping("/{bookingId}/cancel")
    public ResponseEntity<WorkerBookingResponse> cancelBooking(
            Authentication authentication,
            @PathVariable Long bookingId,
            @Valid @RequestBody WorkerBookingCancellationRequest request) {

        Long userId = getLoggedInWorkerId(authentication);

        WorkerBookingResponse response =
                bookingService.cancelWorkerBooking(
                        userId,
                        bookingId,
                        request);

        return ResponseEntity.ok(response);
    }
    
 // 6. REQUEST BOOKING RESCHEDULE

    @PostMapping("/{bookingId}/reschedule")
    public ResponseEntity<WorkerBookingResponse> requestReschedule(
            Authentication authentication,
            @PathVariable Long bookingId,
            @Valid @RequestBody BookingRescheduleRequest request) {

        Long userId = getLoggedInWorkerId(authentication);

        return ResponseEntity.ok(
                bookingService.requestWorkerBookingReschedule(
                        userId, bookingId, request));
    }


    // 7. RESPOND TO CUSTOMER RESCHEDULE PROPOSAL

    @PatchMapping("/{bookingId}/reschedule/respond")
    public ResponseEntity<WorkerBookingResponse> respondToReschedule(
            Authentication authentication,
            @PathVariable Long bookingId,
            @Valid @RequestBody BookingRescheduleDecisionRequest request) {

        Long userId = getLoggedInWorkerId(authentication);

        return ResponseEntity.ok(
                bookingService.respondToCustomerReschedule(
                        userId, bookingId, request));
    }
}