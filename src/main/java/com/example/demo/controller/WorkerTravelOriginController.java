
package com.example.demo.controller;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.WorkerTravelOriginRequest;
import com.example.demo.entity.User;
import com.example.demo.entity.WorkerProfile;
import com.example.demo.entity.WorkerTravelOrigin;
import com.example.demo.repository.WorkerTravelOriginRepository;
import com.example.demo.service.UserService;

import jakarta.persistence.EntityManager;
import jakarta.validation.Valid;

import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/worker/travel-origin")
public class WorkerTravelOriginController {

    private final WorkerTravelOriginRepository travelOriginRepository;
    private final UserService userService;
    private final EntityManager entityManager;

    public WorkerTravelOriginController(
            WorkerTravelOriginRepository travelOriginRepository,
            UserService userService,
            EntityManager entityManager) {

        this.travelOriginRepository = travelOriginRepository;
        this.userService = userService;
        this.entityManager = entityManager;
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
                entityManager.createQuery(
                        "SELECT wp FROM WorkerProfile wp WHERE wp.user.userId = :userId",
                        WorkerProfile.class
                )
                .setParameter("userId", userId)
                .getResultStream()
                .findFirst();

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

    // Create or update logged-in worker's travel origin
    @PutMapping
    public ResponseEntity<Map<String, Object>> saveTravelOrigin(
            Authentication authentication,
            @Valid @RequestBody WorkerTravelOriginRequest request) {

        Long userId = getLoggedInWorkerId(authentication);

        WorkerProfile workerProfile = getWorkerProfile(userId);

        WorkerTravelOrigin origin =
                travelOriginRepository
                        .findByWorkerProfile_WorkerProfileId(
                                workerProfile.getWorkerProfileId()
                        )
                        .orElseGet(WorkerTravelOrigin::new);

        origin.setWorkerProfile(workerProfile);
        origin.setAddressLine(request.getAddressLine());
        origin.setLandmark(request.getLandmark());
        origin.setLocality(request.getLocality());
        origin.setCity(request.getCity());
        origin.setState(request.getState());
        origin.setPincode(request.getPincode());
        origin.setLatitude(request.getLatitude());
        origin.setLongitude(request.getLongitude());

        WorkerTravelOrigin savedOrigin =
                travelOriginRepository.save(origin);

        return ResponseEntity.ok(buildResponse(savedOrigin));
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
