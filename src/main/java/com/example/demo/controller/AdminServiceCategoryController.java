
package com.example.demo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.ServiceCategoryRequest;
import com.example.demo.dto.ServiceCategoryResponse;
import com.example.demo.dto.ServiceSpecialisationRequest;
import com.example.demo.dto.ServiceSpecialisationResponse;
import com.example.demo.service.ServiceCategoryAdminService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/service-categories")
public class AdminServiceCategoryController {

    private final ServiceCategoryAdminService categoryAdminService;

    public AdminServiceCategoryController(
            ServiceCategoryAdminService categoryAdminService) {

        this.categoryAdminService = categoryAdminService;
    }

    // ================= CATEGORY APIs =================

    // Create category
    @PostMapping
    public ResponseEntity<ServiceCategoryResponse> createCategory(
            @Valid @RequestBody ServiceCategoryRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(categoryAdminService.createCategory(request));
    }

    // Get all categories
    @GetMapping
    public ResponseEntity<List<ServiceCategoryResponse>> getAllCategories() {

        return ResponseEntity.ok(
                categoryAdminService.getAllCategories());
    }

    // Get active categories
    @GetMapping("/active")
    public ResponseEntity<List<ServiceCategoryResponse>> getActiveCategories() {

        return ResponseEntity.ok(
                categoryAdminService.getActiveCategories());
    }

    // Get category by ID
    @GetMapping("/{categoryId}")
    public ResponseEntity<ServiceCategoryResponse> getCategory(
            @PathVariable Long categoryId) {

        return ResponseEntity.ok(
                categoryAdminService.getCategory(categoryId));
    }

    // Update category
    @PutMapping("/{categoryId}")
    public ResponseEntity<ServiceCategoryResponse> updateCategory(
            @PathVariable Long categoryId,
            @Valid @RequestBody ServiceCategoryRequest request) {

        return ResponseEntity.ok(
                categoryAdminService.updateCategory(categoryId, request));
    }

    // Activate category
    @PatchMapping("/{categoryId}/activate")
    public ResponseEntity<ServiceCategoryResponse> activateCategory(
            @PathVariable Long categoryId) {

        return ResponseEntity.ok(
                categoryAdminService.changeCategoryStatus(categoryId, true));
    }

    // Deactivate category
    @PatchMapping("/{categoryId}/deactivate")
    public ResponseEntity<ServiceCategoryResponse> deactivateCategory(
            @PathVariable Long categoryId) {

        return ResponseEntity.ok(
                categoryAdminService.changeCategoryStatus(categoryId, false));
    }

    // ================= SPECIALISATION APIs =================

    // Create specialisation
    @PostMapping("/specialisations")
    public ResponseEntity<ServiceSpecialisationResponse> createSpecialisation(
            @Valid @RequestBody ServiceSpecialisationRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(categoryAdminService.createSpecialisation(request));
    }

    // Get specialisations under a category
    @GetMapping("/{categoryId}/specialisations")
    public ResponseEntity<List<ServiceSpecialisationResponse>>
            getSpecialisationsByCategory(
                    @PathVariable Long categoryId) {

        return ResponseEntity.ok(
                categoryAdminService
                        .getSpecialisationsByCategory(categoryId));
    }

    // Update specialisation
    @PutMapping("/specialisations/{specialisationId}")
    public ResponseEntity<ServiceSpecialisationResponse>
            updateSpecialisation(
                    @PathVariable Long specialisationId,
                    @Valid @RequestBody ServiceSpecialisationRequest request) {

        return ResponseEntity.ok(
                categoryAdminService.updateSpecialisation(
                        specialisationId, request));
    }

    // Activate specialisation
    @PatchMapping("/specialisations/{specialisationId}/activate")
    public ResponseEntity<ServiceSpecialisationResponse>
            activateSpecialisation(
                    @PathVariable Long specialisationId) {

        return ResponseEntity.ok(
                categoryAdminService.changeSpecialisationStatus(
                        specialisationId, true));
    }

    // Deactivate specialisation
    @PatchMapping("/specialisations/{specialisationId}/deactivate")
    public ResponseEntity<ServiceSpecialisationResponse>
            deactivateSpecialisation(
                    @PathVariable Long specialisationId) {

        return ResponseEntity.ok(
                categoryAdminService.changeSpecialisationStatus(
                        specialisationId, false));
    }
}
