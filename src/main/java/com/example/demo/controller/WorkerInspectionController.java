package com.example.demo.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.InspectionRequest;
import com.example.demo.dto.InspectionResponse;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.service.InspectionService;
import com.example.demo.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/worker/inspections")
public class WorkerInspectionController {

    private final InspectionService inspectionService;
    private final UserService userService;

    public WorkerInspectionController(
            InspectionService inspectionService,
            UserService userService) {

        this.inspectionService = inspectionService;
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
                    "Only workers can access inspection operations");
        }

        return user.getUserId();
    }

    @GetMapping
    public ResponseEntity<Page<InspectionResponse>> getMyInspections(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
                inspectionService.getWorkerInspectionHistory(
                        getLoggedInWorkerId(authentication), page, size));
    }

    // 1. CREATE INSPECTION FOR AN ACCEPTED BOOKING

    @PostMapping("/bookings/{bookingId}")
    public ResponseEntity<InspectionResponse> createInspection(
            Authentication authentication,
            @PathVariable Long bookingId) {

        Long userId = getLoggedInWorkerId(authentication);

        InspectionResponse response =
                inspectionService.createInspection(userId, bookingId);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 2. GET WORKER INSPECTION DETAILS

    @GetMapping("/{inspectionId}")
    public ResponseEntity<InspectionResponse> getInspection(
            Authentication authentication,
            @PathVariable Long inspectionId) {

        Long userId = getLoggedInWorkerId(authentication);

        return ResponseEntity.ok(
                inspectionService.getWorkerInspection(userId, inspectionId));
    }

    // 3. START INSPECTION

    @PatchMapping("/{inspectionId}/start")
    public ResponseEntity<InspectionResponse> startInspection(
            Authentication authentication,
            @PathVariable Long inspectionId) {

        Long userId = getLoggedInWorkerId(authentication);

        return ResponseEntity.ok(
                inspectionService.startInspection(userId, inspectionId));
    }

    // 4. COMPLETE INSPECTION

    @PatchMapping("/{inspectionId}/complete")
    public ResponseEntity<InspectionResponse> completeInspection(
            Authentication authentication,
            @PathVariable Long inspectionId,
            @Valid @RequestBody InspectionRequest request) {

        Long userId = getLoggedInWorkerId(authentication);

        return ResponseEntity.ok(
                inspectionService.completeInspection(
                        userId, inspectionId, request));
    }
}