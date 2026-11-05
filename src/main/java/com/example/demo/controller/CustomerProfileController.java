package com.example.demo.controller;

import java.util.Map;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;

import com.example.demo.dto.CustomerProfileResponse;
import com.example.demo.dto.CustomerProfileUpdateRequest;
import com.example.demo.entity.CustomerProfile;
import com.example.demo.service.UserService;
import com.example.demo.service.CustomerProfileService;

@RestController
@RequestMapping("/api/customer/profile")
@Validated
public class CustomerProfileController {

    private final CustomerProfileService customerProfileService;
    private final UserService userService;

    public CustomerProfileController(
            CustomerProfileService customerProfileService,
            UserService userService) {

        this.customerProfileService = customerProfileService;
        this.userService = userService;
    }

    // Get customer profile
    @GetMapping
    public ResponseEntity<CustomerProfileResponse> getProfile(
            Authentication authentication) {

        Long userId = getLoggedInUserId(authentication);

        CustomerProfile profile =
                customerProfileService.getCustomerProfile(userId);

        return ResponseEntity.ok(convertToResponse(profile));
    }

    // Update customer profile
    @PutMapping
    public ResponseEntity<CustomerProfileResponse> updateProfile(
            Authentication authentication,
            @Valid @RequestBody CustomerProfileUpdateRequest request) {

        Long userId = getLoggedInUserId(authentication);

        CustomerProfile updatedProfile =
                customerProfileService.updateCustomerProfile(
                        userId,
                        request.getPreferredLanguage()
                );

        return ResponseEntity.ok(convertToResponse(updatedProfile));
    }

    // Upload or replace profile photo
    @PostMapping(
            value = "/photo",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> uploadProfilePhoto(
            Authentication authentication,
            @RequestParam("file") MultipartFile file) {

        Long userId = getLoggedInUserId(authentication);

        customerProfileService.uploadCustomerProfilePhoto(
                userId,
                file
        );

        CustomerProfile updatedProfile =
                customerProfileService.getCustomerProfile(userId);

        return ResponseEntity.ok(
                Map.of(
                        "message", "Profile photo uploaded successfully",
                        "profile", convertToResponse(updatedProfile)
                )
        );
    }

    // Retrieve profile photo
    @GetMapping("/photo")
    public ResponseEntity<Resource> getProfilePhoto(
            Authentication authentication) {

        Long userId = getLoggedInUserId(authentication);

        Resource photo =
                customerProfileService.getCustomerProfilePhoto(userId);

        String contentType =
                customerProfileService
                        .getCustomerProfilePhotoContentType(userId);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "inline"
                )
                .body(photo);
    }

    // Delete profile photo
    @DeleteMapping("/photo")
    public ResponseEntity<?> deleteProfilePhoto(
            Authentication authentication) {

        Long userId = getLoggedInUserId(authentication);

        customerProfileService.deleteCustomerProfilePhoto(userId);

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "Profile photo deleted successfully"
                )
        );
    }

    // Get currently authenticated customer's ID
    private Long getLoggedInUserId(Authentication authentication) {

        var user = userService.getUserByEmail(
                authentication.getName()
        ).orElseThrow(() ->
                new RuntimeException("User not found")
        );

        return user.getUserId();
    }

    // Convert entity into response DTO
    private CustomerProfileResponse convertToResponse(
            CustomerProfile profile) {

        var user = profile.getUser();

        String photoUrl = profile.getProfilePhoto() == null
                ? null
                : "/api/customer/profile/photo";

        return new CustomerProfileResponse(
                profile.getProfileId(),
                user.getUserId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                photoUrl,
                profile.getPreferredLanguage()
        );
    }
}