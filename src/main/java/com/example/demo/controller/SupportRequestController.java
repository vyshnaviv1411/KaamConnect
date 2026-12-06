package com.example.demo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.SupportRequestDecision;
import com.example.demo.dto.SupportRequestResponse;
import com.example.demo.dto.SupportRequestSubmission;
import com.example.demo.entity.Role;
import com.example.demo.entity.SupportRequestStatus;
import com.example.demo.entity.User;
import com.example.demo.service.SupportRequestService;
import com.example.demo.service.UserService;

@RestController
@RequestMapping("/api/support")
public class SupportRequestController {

    private final SupportRequestService supportService;
    private final UserService userService;

    public SupportRequestController(
            SupportRequestService supportService,
            UserService userService) {
        this.supportService = supportService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<SupportRequestResponse> submit(
            Authentication authentication,
            @RequestBody SupportRequestSubmission request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                supportService.submit(userId(authentication), request));
    }

    @GetMapping("/mine")
    public ResponseEntity<List<SupportRequestResponse>> mine(
            Authentication authentication) {
        return ResponseEntity.ok(
                supportService.getMine(userId(authentication)));
    }

    @GetMapping("/admin")
    public ResponseEntity<List<SupportRequestResponse>> adminQueue(
            Authentication authentication,
            @RequestParam(required = false) SupportRequestStatus status,
            @RequestParam(required = false) Role role) {
        requireRole(authentication, Role.ADMIN);
        return ResponseEntity.ok(
                supportService.getAdminQueue(status, role));
    }

    @PatchMapping("/admin/{supportRequestId}")
    public ResponseEntity<SupportRequestResponse> decide(
            Authentication authentication,
            @PathVariable Long supportRequestId,
            @RequestBody SupportRequestDecision decision) {
        requireRole(authentication, Role.ADMIN);
        return ResponseEntity.ok(supportService.decide(
                userId(authentication), supportRequestId, decision));
    }

    private void requireRole(Authentication authentication, Role role) {
        User user = authenticatedUser(authentication);
        if (user.getRole() != role) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "This operation is not available for your role.");
        }
    }

    private Long userId(Authentication authentication) {
        return authenticatedUser(authentication).getUserId();
    }

    private User authenticatedUser(Authentication authentication) {
        if (authentication == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication is required.");
        }
        return userService.getUserByEmail(authentication.getName())
                .orElseThrow(() ->
                        new org.springframework.web.server.ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Authenticated user not found."));
    }
}
