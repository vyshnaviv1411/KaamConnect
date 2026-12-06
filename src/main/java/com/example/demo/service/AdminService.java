package com.example.demo.service;

import com.example.demo.dto.AdminProfileResponse;

import com.example.demo.dto.AdminProfileUpdateRequest;
import com.example.demo.dto.AdminDashboardResponse;

import com.example.demo.dto.AdminCustomerPageResponse;
import com.example.demo.dto.AdminCustomerResponse;
import com.example.demo.entity.AccountStatus;

import java.util.List;
import com.example.demo.dto.AdminCustomerStatusRequest;
import com.example.demo.dto.AdminAccountActionResponse;
import com.example.demo.dto.AdminCustomerResponse;
import com.example.demo.dto.AdminWorkerAccountStatusResponse;
import com.example.demo.dto.AdminWorkerAccountActionResponse;
import com.example.demo.dto.InspectionFeeConfigurationRequest;
import com.example.demo.dto.InspectionFeeConfigurationResponse;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;
public interface AdminService {

    AdminProfileResponse getMyProfile(String email);

    AdminProfileResponse updateMyProfile(
            String email,
            AdminProfileUpdateRequest request
    );

    void uploadProfilePhoto(String email, MultipartFile file);

    Resource getProfilePhoto(String email);

    String getProfilePhotoContentType(String email);

    void deleteProfilePhoto(String email);

    AdminDashboardResponse getDashboardStatistics();
    
    AdminCustomerPageResponse getCustomers(
            String keyword,
            AccountStatus status,
            int page,
            int size,
            String sortBy,
            String direction
    );

    AdminCustomerResponse getCustomerById(Long customerId);
    
    AdminCustomerResponse activateCustomer(
            String adminEmail, Long customerId,
            AdminCustomerStatusRequest request);

    AdminCustomerResponse deactivateCustomer(
            String adminEmail, Long customerId,
            AdminCustomerStatusRequest request);

    AdminCustomerResponse blockCustomer(
            String adminEmail, Long customerId,
            AdminCustomerStatusRequest request);

    AdminCustomerResponse unblockCustomer(
            String adminEmail, Long customerId,
            AdminCustomerStatusRequest request);

    List<AdminAccountActionResponse> getCustomerAccountHistory(
            Long customerId);
    
    AdminWorkerAccountStatusResponse activateWorker(
            String adminEmail, Long workerId,
            AdminCustomerStatusRequest request);

    AdminWorkerAccountStatusResponse deactivateWorker(
            String adminEmail, Long workerId,
            AdminCustomerStatusRequest request);

    AdminWorkerAccountStatusResponse blockWorker(
            String adminEmail, Long workerId,
            AdminCustomerStatusRequest request);

    AdminWorkerAccountStatusResponse unblockWorker(
            String adminEmail, Long workerId,
            AdminCustomerStatusRequest request);

    List<AdminWorkerAccountActionResponse> getWorkerAccountHistory(
            Long workerId);
    
    InspectionFeeConfigurationResponse getInspectionFeeConfiguration();

    InspectionFeeConfigurationResponse createInspectionFeeConfiguration(
            InspectionFeeConfigurationRequest request);

    InspectionFeeConfigurationResponse updateInspectionFeeConfiguration(
            InspectionFeeConfigurationRequest request);
}