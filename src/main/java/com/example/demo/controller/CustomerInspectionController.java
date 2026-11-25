package com.example.demo.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.InspectionResponse;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.service.InspectionService;
import com.example.demo.service.UserService;

@RestController
@RequestMapping("/api/customer/inspections")
public class CustomerInspectionController {

    private final InspectionService inspectionService;
    private final UserService userService;

    public CustomerInspectionController(
            InspectionService inspectionService,
            UserService userService) {

        this.inspectionService = inspectionService;
        this.userService = userService;
    }

    private Long getLoggedInCustomerId(Authentication authentication) {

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

        if (user.getRole() != Role.CUSTOMER) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only customers can access customer inspection operations");
        }

        return user.getUserId();
    }

 // GET CUSTOMER INSPECTION HISTORY

    @GetMapping
    public ResponseEntity<
            org.springframework.data.domain.Page<InspectionResponse>
    > getInspectionHistory(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Long userId = getLoggedInCustomerId(authentication);

        if (page < 0 || size < 1 || size > 50) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid inspection history pagination details");
        }

        return ResponseEntity.ok(
                inspectionService.getCustomerInspectionHistory(
                        userId,
                        page,
                        size
                )
        );
    }
    
    // GET INSPECTION DETAILS FOR CUSTOMER'S OWN BOOKING

    @GetMapping("/{inspectionId}")
    public ResponseEntity<InspectionResponse> getInspection(
            Authentication authentication,
            @PathVariable Long inspectionId) {

        Long userId = getLoggedInCustomerId(authentication);

        return ResponseEntity.ok(
                inspectionService.getCustomerInspection(
                        userId, inspectionId));
    }
}