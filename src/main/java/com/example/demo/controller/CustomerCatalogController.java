package com.example.demo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.ServiceCategoryResponse;
import com.example.demo.dto.ServiceSpecialisationResponse;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.service.ServiceCategoryAdminService;
import com.example.demo.service.UserService;

@RestController
@RequestMapping("/api/customer/catalog")
public class CustomerCatalogController {

    private final ServiceCategoryAdminService categoryService;
    private final UserService userService;

    public CustomerCatalogController(
            ServiceCategoryAdminService categoryService,
            UserService userService) {
        this.categoryService = categoryService;
        this.userService = userService;
    }

    private void validateCustomer(Authentication authentication) {

        if (authentication == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication is required");
        }

        User user = userService.getUserByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated user not found"));

        if (user.getRole() != Role.CUSTOMER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only customers can access the service catalogue");
        }
    }

    @GetMapping("/categories")
    public ResponseEntity<List<ServiceCategoryResponse>> getActiveCategories(
            Authentication authentication) {

        validateCustomer(authentication);

        return ResponseEntity.ok(
                categoryService.getActiveCategories());
    }

    @GetMapping("/categories/{categoryId}/specialisations")
    public ResponseEntity<List<ServiceSpecialisationResponse>>
            getSpecialisations(
                    Authentication authentication,
                    @PathVariable Long categoryId) {

        validateCustomer(authentication);

        return ResponseEntity.ok(
                categoryService.getSpecialisationsByCategory(categoryId)
                        .stream()
                        .filter(s -> Boolean.TRUE.equals(s.getActive()))
                        .toList());
    }
}