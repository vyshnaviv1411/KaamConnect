package com.example.demo.controller;
import org.springframework.http.HttpStatus;
import com.example.demo.dto.InspectionFeeConfigurationRequest;
import com.example.demo.dto.InspectionFeeConfigurationResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.core.io.Resource;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.dto.AdminProfileResponse;
import com.example.demo.dto.AdminProfileUpdateRequest;
import com.example.demo.dto.AdminDashboardResponse;
import com.example.demo.service.AdminService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.http.ResponseEntity;

import com.example.demo.dto.AdminCustomerPageResponse;
import com.example.demo.dto.AdminCustomerResponse;
import com.example.demo.entity.AccountStatus;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import com.example.demo.dto.AdminCustomerStatusRequest;
import com.example.demo.dto.AdminAccountActionResponse;

import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import com.example.demo.dto.AdminCustomerResponse;

import com.example.demo.dto.AdminWorkerDetailsResponse;
import org.springframework.web.bind.annotation.PathVariable;
@RestController
@RequestMapping("/api/admin")
@Validated
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // 1. Get admin profile
    @GetMapping("/profile")
    public ResponseEntity<AdminProfileResponse> getMyProfile(
            Authentication authentication) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                adminService.getMyProfile(email)
        );
    }

    // 2. Update admin profile
    @PutMapping("/profile")
    public ResponseEntity<AdminProfileResponse> updateMyProfile(
            Authentication authentication,
            @Valid @RequestBody AdminProfileUpdateRequest request) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                adminService.updateMyProfile(email, request)
        );
    }

    @PostMapping(
            value = "/profile/photo",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadProfilePhoto(
            Authentication authentication,
            @RequestParam("file") MultipartFile file) {
        adminService.uploadProfilePhoto(authentication.getName(), file);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/profile/photo")
    public ResponseEntity<Resource> getProfilePhoto(
            Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        adminService.getProfilePhotoContentType(email)))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .header(HttpHeaders.CACHE_CONTROL, "private, no-store")
                .body(adminService.getProfilePhoto(email));
    }

    @DeleteMapping("/profile/photo")
    public ResponseEntity<Void> deleteProfilePhoto(
            Authentication authentication) {
        adminService.deleteProfilePhoto(authentication.getName());
        return ResponseEntity.noContent().build();
    }

    // 3. Get dashboard statistics
    @GetMapping("/dashboard")
    public ResponseEntity<AdminDashboardResponse> getDashboard() {

        return ResponseEntity.ok(
                adminService.getDashboardStatistics()
        );
    }
    
    @GetMapping("/customers")
    public ResponseEntity<AdminCustomerPageResponse> getCustomers(

            @RequestParam(required = false) String keyword,

            @RequestParam(required = false) AccountStatus status,

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size,

            @RequestParam(defaultValue = "createdAt") String sortBy,

            @RequestParam(defaultValue = "DESC") String direction) {

        AdminCustomerPageResponse response = adminService.getCustomers(
                keyword,
                status,
                page,
                size,
                sortBy,
                direction
        );

        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/customers/{customerId}")
    public ResponseEntity<AdminCustomerResponse> getCustomerById(
            @PathVariable Long customerId) {

        AdminCustomerResponse response =
                adminService.getCustomerById(customerId);

        return ResponseEntity.ok(response);
    }
    
 // ==========================================
 // PHASE 9 - INSPECTION FEE MANAGEMENT
 // ==========================================

 // 1. Get global inspection fee configuration
 @GetMapping("/inspection-fees")
 public ResponseEntity<InspectionFeeConfigurationResponse>
 getInspectionFeeConfiguration() {

     return ResponseEntity.ok(
             adminService.getInspectionFeeConfiguration()
     );
 }

 // 2. Create global inspection fee configuration
 @PostMapping("/inspection-fees")
 public ResponseEntity<InspectionFeeConfigurationResponse>
 createInspectionFeeConfiguration(
         @Valid @RequestBody InspectionFeeConfigurationRequest request) {

     return ResponseEntity.status(HttpStatus.CREATED).body(
             adminService.createInspectionFeeConfiguration(request)
     );
 }

 // 3. Update global inspection fee configuration
 @PutMapping("/inspection-fees")
 public ResponseEntity<InspectionFeeConfigurationResponse>
 updateInspectionFeeConfiguration(
         @Valid @RequestBody InspectionFeeConfigurationRequest request) {

     return ResponseEntity.ok(
             adminService.updateInspectionFeeConfiguration(request)
     );
 }

 // 1. Activate customer
 @PatchMapping("/customers/{customerId}/activate")
 public ResponseEntity<AdminCustomerResponse> activateCustomer(
         Authentication authentication,
         @PathVariable Long customerId,
         @Valid @RequestBody AdminCustomerStatusRequest request) {

     return ResponseEntity.ok(
             adminService.activateCustomer(
                     authentication.getName(),
                     customerId,
                     request
             )
     );
 }

 // 2. Deactivate customer
 @PatchMapping("/customers/{customerId}/deactivate")
 public ResponseEntity<AdminCustomerResponse> deactivateCustomer(
         Authentication authentication,
         @PathVariable Long customerId,
         @Valid @RequestBody AdminCustomerStatusRequest request) {

     return ResponseEntity.ok(
             adminService.deactivateCustomer(
                     authentication.getName(),
                     customerId,
                     request
             )
     );
 }

 // 3. Block customer
 @PatchMapping("/customers/{customerId}/block")
 public ResponseEntity<AdminCustomerResponse> blockCustomer(
         Authentication authentication,
         @PathVariable Long customerId,
         @Valid @RequestBody AdminCustomerStatusRequest request) {

     return ResponseEntity.ok(
             adminService.blockCustomer(
                     authentication.getName(),
                     customerId,
                     request
             )
     );
 }

 // 4. Unblock customer
 @PatchMapping("/customers/{customerId}/unblock")
 public ResponseEntity<AdminCustomerResponse> unblockCustomer(
         Authentication authentication,
         @PathVariable Long customerId,
         @Valid @RequestBody AdminCustomerStatusRequest request) {

     return ResponseEntity.ok(
             adminService.unblockCustomer(
                     authentication.getName(),
                     customerId,
                     request
             )
     );
 }

 // 5. Get customer account history
 @GetMapping("/customers/{customerId}/account-history")
 public ResponseEntity<List<AdminAccountActionResponse>>
 getCustomerAccountHistory(@PathVariable Long customerId) {

     return ResponseEntity.ok(
             adminService.getCustomerAccountHistory(customerId)
     );
 }
 
 

}