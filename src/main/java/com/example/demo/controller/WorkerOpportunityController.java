package com.example.demo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.OpportunityResponse;
import com.example.demo.dto.OpportunityInterestRequest;
import com.example.demo.dto.OpportunityInterestResponse;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.service.OpportunityService;
import com.example.demo.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/worker/opportunities")
public class WorkerOpportunityController {

    private final OpportunityService opportunityService;
    private final UserService userService;

    public WorkerOpportunityController(
            OpportunityService opportunityService,
            UserService userService) {

        this.opportunityService = opportunityService;
        this.userService = userService;
    }

    private Long getLoggedInWorkerId(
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

        if (user.getRole() != Role.WORKER) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only workers can access these operations");
        }

        return user.getUserId();
    }

    @GetMapping
    public ResponseEntity<List<OpportunityResponse>> getOpportunityFeed(
            Authentication authentication) {

        return ResponseEntity.ok(
                opportunityService.getWorkerOpportunityFeed(
                        getLoggedInWorkerId(authentication)));
    }

    @GetMapping("/{opportunityId}")
    public ResponseEntity<OpportunityResponse> getOpportunity(
            Authentication authentication,
            @PathVariable Long opportunityId) {

        return ResponseEntity.ok(
                opportunityService.getWorkerOpportunity(
                        getLoggedInWorkerId(authentication),
                        opportunityId));
    }

    @PostMapping("/{opportunityId}/interest")
    public ResponseEntity<OpportunityInterestResponse> expressInterest(
            Authentication authentication,
            @PathVariable Long opportunityId,
            @Valid @RequestBody OpportunityInterestRequest request) {

        OpportunityInterestResponse response =
                opportunityService.expressInterest(
                        getLoggedInWorkerId(authentication),
                        opportunityId,
                        request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/my-interests")
    public ResponseEntity<List<OpportunityInterestResponse>> getMyInterests(
            Authentication authentication) {

        return ResponseEntity.ok(
                opportunityService.getWorkerInterests(
                        getLoggedInWorkerId(authentication)));
    }
}