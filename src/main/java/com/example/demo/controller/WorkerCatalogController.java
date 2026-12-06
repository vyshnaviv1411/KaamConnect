package com.example.demo.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.ServiceCategoryResponse;
import com.example.demo.dto.ServiceSpecialisationResponse;
import com.example.demo.service.ServiceCategoryAdminService;

@RestController
@RequestMapping("/api/worker/catalog")
public class WorkerCatalogController {

    private final ServiceCategoryAdminService categoryService;

    public WorkerCatalogController(
            ServiceCategoryAdminService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/categories")
    public ResponseEntity<List<ServiceCategoryResponse>> getActiveCategories() {
        return ResponseEntity.ok(categoryService.getActiveCategories());
    }

    @GetMapping("/categories/{categoryId}/specialisations")
    public ResponseEntity<List<ServiceSpecialisationResponse>>
            getActiveSpecialisations(@PathVariable Long categoryId) {

        ServiceCategoryResponse category =
                categoryService.getCategory(categoryId);

        if (!Boolean.TRUE.equals(category.getActive())) {
            return ResponseEntity.ok(List.of());
        }

        List<ServiceSpecialisationResponse> specialisations =
                categoryService.getSpecialisationsByCategory(categoryId)
                        .stream()
                        .filter(specialisation ->
                                Boolean.TRUE.equals(
                                        specialisation.getActive()))
                        .toList();

        return ResponseEntity.ok(specialisations);
    }
}
