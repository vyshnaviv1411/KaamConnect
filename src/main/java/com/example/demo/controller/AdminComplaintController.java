package com.example.demo.controller;

import com.example.demo.dto.ComplaintResolutionRequest;
import com.example.demo.dto.ComplaintResponse;
import com.example.demo.entity.User;
import com.example.demo.service.ComplaintService;
import com.example.demo.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/complaints")
public class AdminComplaintController {

    private final ComplaintService complaintService;
    private final UserService userService;

    public AdminComplaintController(
            ComplaintService complaintService,
            UserService userService
    ) {
        this.complaintService = complaintService;
        this.userService = userService;
    }

    // ADMIN VIEWS ALL COMPLAINTS

    @GetMapping
    public ResponseEntity<List<ComplaintResponse>> getAllComplaints(
            Authentication authentication
    ) {

        User admin = userService
                .getUserByEmail(authentication.getName())
                .orElseThrow();

        return ResponseEntity.ok(
                complaintService.getAllComplaints(admin.getUserId())
        );
    }

    // ADMIN VIEWS ONE COMPLAINT

    @GetMapping("/{complaintId}")
    public ResponseEntity<ComplaintResponse> getComplaint(
            @PathVariable Long complaintId,
            Authentication authentication
    ) {

        User admin = userService
                .getUserByEmail(authentication.getName())
                .orElseThrow();

        return ResponseEntity.ok(
                complaintService.getComplaintById(
                        admin.getUserId(), complaintId
                )
        );
    }

    // ADMIN UPDATES COMPLAINT STATUS

    @PatchMapping("/{complaintId}/status")
    public ResponseEntity<ComplaintResponse> updateComplaintStatus(
            @PathVariable Long complaintId,
            @Valid @RequestBody ComplaintResolutionRequest request,
            Authentication authentication
    ) {

        User admin = userService
                .getUserByEmail(authentication.getName())
                .orElseThrow();

        return ResponseEntity.ok(
                complaintService.updateComplaintStatus(
                        admin.getUserId(), complaintId, request
                )
        );
    }
}