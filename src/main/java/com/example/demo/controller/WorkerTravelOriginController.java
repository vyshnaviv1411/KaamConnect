
package com.example.demo.controller;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.WorkerTravelOriginRequest;
import com.example.demo.dto.WorkerTravelOriginChangeSubmission;
import com.example.demo.entity.User;
import com.example.demo.entity.WorkerProfile;
import com.example.demo.entity.WorkerTravelOrigin;
import com.example.demo.repository.WorkerProfileRepository;
import com.example.demo.repository.WorkerTravelOriginRepository;
import com.example.demo.service.WorkerTravelOriginChangeService;
import com.example.demo.service.UserService;

import jakarta.validation.Valid;

import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/worker/travel-origin")
public class WorkerTravelOriginController {

    private final WorkerTravelOriginRepository travelOriginRepository;
    private final WorkerProfileRepository workerProfileRepository;
    private final UserService userService;
    private final WorkerTravelOriginChangeService changeService;

    public WorkerTravelOriginController(
            WorkerTravelOriginRepository travelOriginRepository,
            WorkerProfileRepository workerProfileRepository,
            UserService userService,
            WorkerTravelOriginChangeService changeService) {

        this.travelOriginRepository = travelOriginRepository;
        this.workerProfileRepository = workerProfileRepository;
        this.userService = userService;
        this.changeService = changeService;
    }

    // Get logged-in worker's ID
    private Long getLoggedInWorkerId(Authentication authentication) {

        User user = userService.getUserByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Authenticated user not found"
                        ));

        return user.getUserId();
    }

    // Find worker profile using authenticated user ID
    private WorkerProfile getWorkerProfile(Long userId) {

        Optional<WorkerProfile> profile =
                workerProfileRepository.findByUserUserId(userId);

        return profile.orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Worker profile not found"
                ));
    }

    // Build response without exposing entity relationships
    private Map<String, Object> buildResponse(WorkerTravelOrigin origin) {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("originId", origin.getOriginId());
        response.put("addressLine", origin.getAddressLine());
        response.put("landmark", origin.getLandmark());
        response.put("locality", origin.getLocality());
        response.put("city", origin.getCity());
        response.put("state", origin.getState());
        response.put("pincode", origin.getPincode());
        response.put("latitude", origin.getLatitude());
        response.put("longitude", origin.getLongitude());

        return response;
    }

    // Keep the legacy route, but prevent it bypassing Admin review.
    @PutMapping
    public ResponseEntity<Map<String, Object>> saveTravelOrigin(
            Authentication authentication,
            @Valid @RequestBody WorkerTravelOriginRequest request) {

        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Travel-origin changes must be submitted with address proof for Admin review.");
    }

    @PostMapping("/requests")
    public ResponseEntity<?> submitTravelOriginChange(
            Authentication authentication,
            @Valid @RequestBody WorkerTravelOriginChangeSubmission request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                changeService.submit(
                        getLoggedInWorkerId(authentication), request));
    }

    @GetMapping("/requests")
    public ResponseEntity<?> getTravelOriginRequests(
            Authentication authentication) {
        return ResponseEntity.ok(
                changeService.getWorkerRequests(
                        getLoggedInWorkerId(authentication)));
    }

    // Get logged-in worker's travel origin
    @GetMapping
    public ResponseEntity<Map<String, Object>> getTravelOrigin(
            Authentication authentication) {

        Long userId = getLoggedInWorkerId(authentication);

        WorkerProfile workerProfile = getWorkerProfile(userId);

        WorkerTravelOrigin origin =
                travelOriginRepository
                        .findByWorkerProfile_WorkerProfileId(
                                workerProfile.getWorkerProfileId()
                        )
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Travel origin not found"
                                ));

        return ResponseEntity.ok(buildResponse(origin));
    }
}
