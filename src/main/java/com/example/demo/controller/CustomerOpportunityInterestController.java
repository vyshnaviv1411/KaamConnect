package com.example.demo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.OpportunityInterestResponse;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.service.OpportunityService;
import com.example.demo.service.UserService;

@RestController
@RequestMapping("/api/customer/opportunities")
public class CustomerOpportunityInterestController {

    private final OpportunityService opportunityService;
    private final UserService userService;

    public CustomerOpportunityInterestController(
            OpportunityService opportunityService,
            UserService userService) {

        this.opportunityService = opportunityService;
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

    // VIEW INTERESTED WORKERS

    @GetMapping("/{opportunityId}/interests")
    public ResponseEntity<List<OpportunityInterestResponse>> getInterests(
            Authentication authentication,
            @PathVariable Long opportunityId) {

        return ResponseEntity.ok(
                opportunityService.getCustomerOpportunityInterests(
                        getLoggedInCustomerId(authentication),
                        opportunityId));
    }

    // ACCEPT WORKER

    @PatchMapping("/{opportunityId}/interests/{interestId}/accept")
    public ResponseEntity<OpportunityInterestResponse> acceptInterest(
            Authentication authentication,
            @PathVariable Long opportunityId,
            @PathVariable Long interestId) {

        return ResponseEntity.ok(
                opportunityService.acceptOpportunityInterest(
                        getLoggedInCustomerId(authentication),
                        opportunityId,
                        interestId));
    }

    // REJECT WORKER

    @PatchMapping("/{opportunityId}/interests/{interestId}/reject")
    public ResponseEntity<OpportunityInterestResponse> rejectInterest(
            Authentication authentication,
            @PathVariable Long opportunityId,
            @PathVariable Long interestId) {

        return ResponseEntity.ok(
                opportunityService.rejectOpportunityInterest(
                        getLoggedInCustomerId(authentication),
                        opportunityId,
                        interestId));
    }
}