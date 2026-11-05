
package com.example.demo.controller;

import com.example.demo.dto.UserProfileResponse;
import com.example.demo.dto.UserProfileUpdateRequest;
import com.example.demo.entity.User;
import com.example.demo.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserProfileController {

    private final UserService userService;

    public UserProfileController(UserService userService) {
        this.userService = userService;
    }

    // Get logged-in user's profile
    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> getMyProfile(
            Authentication authentication) {

        User user = userService.getUserByEmail(
            authentication.getName()
        ).orElseThrow(() ->
            new RuntimeException("User not found")
        );

        UserProfileResponse response = new UserProfileResponse(
            user.getUserId(),
            user.getFullName(),
            user.getEmail(),
            user.getPhone(),
            user.getRole(),
            user.getAccountStatus()
        );

        return ResponseEntity.ok(response);
    }

    // Update logged-in user's profile
    @PutMapping("/me")
    public ResponseEntity<UserProfileResponse> updateMyProfile(
            Authentication authentication,
            @Valid @RequestBody UserProfileUpdateRequest request) {

        User user = userService.getUserByEmail(
            authentication.getName()
        ).orElseThrow(() ->
            new RuntimeException("User not found")
        );

        User updatedUser = userService.updateUserProfile(
            user.getUserId(),
            request.getFullName(),
            request.getPhone()
        );

        UserProfileResponse response = new UserProfileResponse(
            updatedUser.getUserId(),
            updatedUser.getFullName(),
            updatedUser.getEmail(),
            updatedUser.getPhone(),
            updatedUser.getRole(),
            updatedUser.getAccountStatus()
        );

        return ResponseEntity.ok(response);
    }
}
