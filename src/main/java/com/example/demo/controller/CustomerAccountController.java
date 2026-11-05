package com.example.demo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.CustomerAccountDeactivationRequest;
import com.example.demo.dto.CustomerAccountResponse;
import com.example.demo.entity.User;
import com.example.demo.service.CustomerAccountService;
import com.example.demo.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/customer/account")
public class CustomerAccountController {

    private final CustomerAccountService accountService;
    private final UserService userService;

    public CustomerAccountController(
            CustomerAccountService accountService,
            UserService userService) {

        this.accountService = accountService;
        this.userService = userService;
    }

    // View customer account
    @GetMapping
    public ResponseEntity<CustomerAccountResponse> getAccount(
            Authentication authentication) {

        User user = getLoggedInCustomer(authentication);

        return ResponseEntity.ok(
                accountService.getAccount(user.getUserId()));
    }

    // Deactivate customer account
    @PatchMapping("/deactivate")
    public ResponseEntity<CustomerAccountResponse> deactivateAccount(
            @Valid @RequestBody
            CustomerAccountDeactivationRequest request,
            Authentication authentication) {

        User user = getLoggedInCustomer(authentication);

        CustomerAccountResponse response =
                accountService.deactivateAccount(
                        user.getUserId(),
                        request.getPassword());

        return ResponseEntity.ok(response);
    }

    private User getLoggedInCustomer(Authentication authentication) {

        return userService
                .getUserByEmail(authentication.getName())
                .orElseThrow(() ->
                    new com.example.demo.exception.ResourceNotFoundException(
                            "User not found"));
    }
}