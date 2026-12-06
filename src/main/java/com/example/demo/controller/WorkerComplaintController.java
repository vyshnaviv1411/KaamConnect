package com.example.demo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.ComplaintRequest;
import com.example.demo.dto.ComplaintResponse;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.service.ComplaintService;
import com.example.demo.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/worker/complaints")
public class WorkerComplaintController {

    private final ComplaintService complaintService;
    private final UserService userService;

    public WorkerComplaintController(
            ComplaintService complaintService,
            UserService userService) {
        this.complaintService = complaintService;
        this.userService = userService;
    }

    @PostMapping("/jobs/{jobId}")
    public ResponseEntity<ComplaintResponse> createComplaint(
            Authentication authentication,
            @PathVariable Long jobId,
            @Valid @RequestBody ComplaintRequest request) {

        Long userId = getLoggedInWorkerId(authentication);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                complaintService.createComplaint(
                        userId, jobId, request, Role.WORKER.name()));
    }

    @GetMapping
    public ResponseEntity<List<ComplaintResponse>> getMyComplaints(
            Authentication authentication) {

        return ResponseEntity.ok(
                complaintService.getMyComplaints(
                        getLoggedInWorkerId(authentication),
                        Role.WORKER.name()));
    }

    private Long getLoggedInWorkerId(Authentication authentication) {
        if (authentication == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication is required");
        }

        User user = userService.getUserByEmail(authentication.getName())
                .orElseThrow(() ->
                        new org.springframework.web.server.ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Authenticated user not found"));

        if (user.getRole() != Role.WORKER) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only workers can access complaint operations");
        }

        return user.getUserId();
    }
}
