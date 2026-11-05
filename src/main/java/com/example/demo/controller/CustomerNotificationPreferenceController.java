package com.example.demo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.CustomerNotificationPreferenceRequest;
import com.example.demo.dto.CustomerNotificationPreferenceResponse;
import com.example.demo.entity.User;
import com.example.demo.service.CustomerNotificationPreferenceService;
import com.example.demo.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/customer/notification-preferences")
public class CustomerNotificationPreferenceController {

    private final CustomerNotificationPreferenceService preferenceService;

    private final UserService userService;

    public CustomerNotificationPreferenceController(
            CustomerNotificationPreferenceService preferenceService,
            UserService userService) {

        this.preferenceService = preferenceService;
        this.userService = userService;
    }

    // Get notification preferences
    @GetMapping
    public ResponseEntity<CustomerNotificationPreferenceResponse>
            getPreferences(Authentication authentication) {

        User user = userService
                .getUserByEmail(authentication.getName())
                .orElseThrow(() ->
                    new RuntimeException("User not found"));

        return ResponseEntity.ok(
                preferenceService.getPreferences(user.getUserId()));
    }

    // Update notification preferences
    @PutMapping
    public ResponseEntity<CustomerNotificationPreferenceResponse>
            updatePreferences(
                    @Valid @RequestBody
                    CustomerNotificationPreferenceRequest request,
                    Authentication authentication) {

        User user = userService
                .getUserByEmail(authentication.getName())
                .orElseThrow(() ->
                    new RuntimeException("User not found"));

        return ResponseEntity.ok(
                preferenceService.updatePreferences(
                        user.getUserId(), request));
    }
}