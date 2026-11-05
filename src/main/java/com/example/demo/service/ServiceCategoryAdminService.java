
package com.example.demo.service;

import java.util.List;

import com.example.demo.dto.ServiceCategoryRequest;
import com.example.demo.dto.ServiceCategoryResponse;
import com.example.demo.dto.ServiceSpecialisationRequest;
import com.example.demo.dto.ServiceSpecialisationResponse;

public interface ServiceCategoryAdminService {

    ServiceCategoryResponse createCategory(ServiceCategoryRequest request);

    ServiceCategoryResponse updateCategory(
            Long categoryId, ServiceCategoryRequest request);

    ServiceCategoryResponse getCategory(Long categoryId);

    List<ServiceCategoryResponse> getAllCategories();

    List<ServiceCategoryResponse> getActiveCategories();

    ServiceCategoryResponse changeCategoryStatus(
            Long categoryId, boolean active);

    ServiceSpecialisationResponse createSpecialisation(
            ServiceSpecialisationRequest request);

    ServiceSpecialisationResponse updateSpecialisation(
            Long specialisationId, ServiceSpecialisationRequest request);

    List<ServiceSpecialisationResponse> getSpecialisationsByCategory(
            Long categoryId);

    ServiceSpecialisationResponse changeSpecialisationStatus(
            Long specialisationId, boolean active);
}

