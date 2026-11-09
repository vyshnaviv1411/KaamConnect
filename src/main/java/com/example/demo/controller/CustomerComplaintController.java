package com.example.demo.controller;

import com.example.demo.dto.ComplaintRequest;
import com.example.demo.dto.ComplaintResponse;
import com.example.demo.entity.User;
import com.example.demo.service.ComplaintService;
import com.example.demo.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customer/complaints")
public class CustomerComplaintController {

    private final ComplaintService complaintService;
    private final UserService userService;

    public CustomerComplaintController(
            ComplaintService complaintService,
            UserService userService
    ) {
        this.complaintService = complaintService;
        this.userService = userService;
    }

    @PostMapping("/jobs/{jobId}")
    public ResponseEntity<ComplaintResponse> createComplaint(
            @PathVariable Long jobId,
            @Valid @RequestBody ComplaintRequest request,
            Authentication authentication
    ) {

        User user = userService.getUserByEmail(authentication.getName())
                .orElseThrow();

        return ResponseEntity.status(HttpStatus.CREATED).body(
                complaintService.createComplaint(
                        user.getUserId(), jobId, request, "CUSTOMER"
                )
        );
    }

    @GetMapping
    public ResponseEntity<List<ComplaintResponse>> getMyComplaints(
            Authentication authentication
    ) {

        User user = userService.getUserByEmail(authentication.getName())
                .orElseThrow();

        return ResponseEntity.ok(
                complaintService.getMyComplaints(
                        user.getUserId(), "CUSTOMER"
                )
        );
    }
}