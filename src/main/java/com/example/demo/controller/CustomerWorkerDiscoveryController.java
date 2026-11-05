package com.example.demo.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.CustomerWorkerDiscoveryPageResponse;
import com.example.demo.dto.DiscoverySortOption;
import com.example.demo.entity.User;
import com.example.demo.service.CustomerWorkerDiscoveryService;
import com.example.demo.service.UserService;

@RestController
@RequestMapping("/api/customer/discovery")
public class CustomerWorkerDiscoveryController {

    private final CustomerWorkerDiscoveryService discoveryService;
    private final UserService userService;

    public CustomerWorkerDiscoveryController(
            CustomerWorkerDiscoveryService discoveryService,
            UserService userService) {

        this.discoveryService = discoveryService;
        this.userService = userService;
    }

    private Long getLoggedInCustomerId(Authentication authentication) {

        User user = userService.getUserByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Authenticated user not found"));

        return user.getUserId();
    }

    // Specialisation-based discovery with pagination
    @GetMapping("/workers")
    public ResponseEntity<CustomerWorkerDiscoveryPageResponse> discoverWorkers(
            Authentication authentication,

            @RequestParam Long specialisationId,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date,

            @RequestParam(required = false)
            Integer minExperience,

            @RequestParam(required = false)
            Integer maxExperience,

            @RequestParam(required = false, defaultValue = "false")
            Boolean availableOnly,

            @RequestParam(required = false, defaultValue = "LOCATION_RELEVANCE")
            DiscoverySortOption sortBy,

            @RequestParam(defaultValue = "0")
            Integer page,

            @RequestParam(defaultValue = "10")
            Integer size) {

        Long userId = getLoggedInCustomerId(authentication);

        return ResponseEntity.ok(
                discoveryService.discoverWorkersPage(
                        userId,
                        specialisationId,
                        date,
                        minExperience,
                        maxExperience,
                        availableOnly,
                        sortBy,
                        page,
                        size));
    }

    // Category-based discovery with pagination
    @GetMapping("/categories/{categoryId}/workers")
    public ResponseEntity<CustomerWorkerDiscoveryPageResponse>
            discoverWorkersByCategory(

                    Authentication authentication,

                    @PathVariable Long categoryId,

                    @RequestParam
                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate date,

                    @RequestParam(required = false)
                    Integer minExperience,

                    @RequestParam(required = false)
                    Integer maxExperience,

                    @RequestParam(required = false, defaultValue = "false")
                    Boolean availableOnly,

                    @RequestParam(required = false, defaultValue = "LOCATION_RELEVANCE")
                    DiscoverySortOption sortBy,

                    @RequestParam(defaultValue = "0")
                    Integer page,

                    @RequestParam(defaultValue = "10")
                    Integer size) {

        Long userId = getLoggedInCustomerId(authentication);

        return ResponseEntity.ok(
                discoveryService.discoverWorkersByCategoryPage(
                        userId,
                        categoryId,
                        date,
                        minExperience,
                        maxExperience,
                        availableOnly,
                        sortBy,
                        page,
                        size));
    }
}