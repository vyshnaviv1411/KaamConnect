
package com.example.demo.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.CategoryInspectionFeeConfigurationRequest;
import com.example.demo.dto.CategoryInspectionFeeConfigurationResponse;
import com.example.demo.service.CategoryInspectionFeeAdminService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/inspection-fee/categories")
public class CategoryInspectionFeeAdminController {

    private final CategoryInspectionFeeAdminService adminService;

    public CategoryInspectionFeeAdminController(
            CategoryInspectionFeeAdminService adminService) {
        this.adminService = adminService;
    }

    // CREATE CATEGORY PRICING
    @PostMapping("/{categoryId}")
    public ResponseEntity<CategoryInspectionFeeConfigurationResponse> create(
            @PathVariable Long categoryId,
            @Valid @RequestBody CategoryInspectionFeeConfigurationRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminService.create(categoryId, request));
    }

    // GET PRICING BY CATEGORY ID
    @GetMapping("/{categoryId}")
    public ResponseEntity<CategoryInspectionFeeConfigurationResponse> getByCategory(
            @PathVariable Long categoryId) {

        return ResponseEntity.ok(
                adminService.getByCategoryId(categoryId)
        );
    }

    // GET ALL CATEGORY PRICING CONFIGURATIONS
    @GetMapping
    public ResponseEntity<List<CategoryInspectionFeeConfigurationResponse>> getAll() {

        return ResponseEntity.ok(adminService.getAll());
    }

    // UPDATE CATEGORY PRICING
    @PutMapping("/{categoryId}")
    public ResponseEntity<CategoryInspectionFeeConfigurationResponse> update(
            @PathVariable Long categoryId,
            @Valid @RequestBody CategoryInspectionFeeConfigurationRequest request) {

        return ResponseEntity.ok(
                adminService.update(categoryId, request)
        );
    }

    // ACTIVATE OR DEACTIVATE CATEGORY PRICING
    @PatchMapping("/{categoryId}/status")
    public ResponseEntity<CategoryInspectionFeeConfigurationResponse> updateStatus(
            @PathVariable Long categoryId,
            @RequestBody Map<String, Boolean> request) {

        if (request == null || !request.containsKey("active")
                || request.get("active") == null) {

            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Active status is required"
            );
        }

        return ResponseEntity.ok(
                adminService.updateStatus(
                        categoryId,
                        request.get("active")
                )
        );
    }
}
