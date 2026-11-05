package com.example.demo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.CustomerServiceLocationResponse;
import com.example.demo.entity.User;
import com.example.demo.service.CustomerServiceLocationService;
import com.example.demo.service.UserService;

@RestController
@RequestMapping("/api/customer/service-location")
public class CustomerServiceLocationController {

    private final CustomerServiceLocationService service;
    private final UserService userService;

    public CustomerServiceLocationController(
            CustomerServiceLocationService service,
            UserService userService) {

        this.service = service;
        this.userService = userService;
    }

    // Select service location
    @PatchMapping("/{addressId}")
    public ResponseEntity<CustomerServiceLocationResponse>
            selectServiceLocation(
                    @PathVariable Long addressId,
                    Authentication authentication) {

        User user = userService
                .getUserByEmail(authentication.getName())
                .orElseThrow(() ->
                    new RuntimeException("User not found"));

        Long userId = user.getUserId();

        CustomerServiceLocationResponse response =
                service.selectServiceLocation(userId, addressId);

        return ResponseEntity.ok(response);
    }

    // Get selected service location
    @GetMapping
    public ResponseEntity<CustomerServiceLocationResponse>
            getSelectedServiceLocation(
                    Authentication authentication) {

        User user = userService
                .getUserByEmail(authentication.getName())
                .orElseThrow(() ->
                    new RuntimeException("User not found"));

        Long userId = user.getUserId();

        CustomerServiceLocationResponse response =
                service.getSelectedServiceLocation(userId);

        return ResponseEntity.ok(response);
    }
}