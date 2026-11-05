
package com.example.demo.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.AdminWorkerPageResponse;
import com.example.demo.dto.AdminWorkerDetailsResponse;
import com.example.demo.dto.AdminWorkerAccountStatusResponse;
import com.example.demo.dto.AdminWorkerAccountActionResponse;
import com.example.demo.dto.AdminCustomerStatusRequest;

import com.example.demo.entity.AccountStatus;
import com.example.demo.entity.IdentityVerificationStatus;
import com.example.demo.entity.SkillVerificationStatus;

import com.example.demo.service.AdminWorkerService;
import com.example.demo.service.AdminService;

@RestController
@RequestMapping("/api/admin/workers")
public class AdminWorkerController {

    private final AdminWorkerService adminWorkerService;
    private final AdminService adminService;

    public AdminWorkerController(
            AdminWorkerService adminWorkerService,
            AdminService adminService) {

        this.adminWorkerService = adminWorkerService;
        this.adminService = adminService;
    }

    // 1. Get all workers with search and filters
    @GetMapping
    public ResponseEntity<AdminWorkerPageResponse> getWorkers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) AccountStatus status,
            @RequestParam(required = false)
            IdentityVerificationStatus identityStatus,
            @RequestParam(required = false)
            SkillVerificationStatus skillStatus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction) {

        AdminWorkerPageResponse response = adminWorkerService.getWorkers(
                keyword,
                status,
                identityStatus,
                skillStatus,
                page,
                size,
                sortBy,
                direction
        );

        return ResponseEntity.ok(response);
    }

    // 2. Get individual worker details
    @GetMapping("/{workerId}")
    public ResponseEntity<AdminWorkerDetailsResponse> getWorkerDetails(
            @PathVariable Long workerId) {

        AdminWorkerDetailsResponse response =
                adminWorkerService.getWorkerDetails(workerId);

        return ResponseEntity.ok(response);
    }

    // 3. Activate worker
    @PatchMapping("/{workerId}/activate")
    public ResponseEntity<AdminWorkerAccountStatusResponse> activateWorker(
            @PathVariable Long workerId,
            @RequestBody AdminCustomerStatusRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                adminService.activateWorker(
                        authentication.getName(), workerId, request));
    }

    // 4. Deactivate worker
    @PatchMapping("/{workerId}/deactivate")
    public ResponseEntity<AdminWorkerAccountStatusResponse> deactivateWorker(
            @PathVariable Long workerId,
            @RequestBody AdminCustomerStatusRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                adminService.deactivateWorker(
                        authentication.getName(), workerId, request));
    }

    // 5. Block worker
    @PatchMapping("/{workerId}/block")
    public ResponseEntity<AdminWorkerAccountStatusResponse> blockWorker(
            @PathVariable Long workerId,
            @RequestBody AdminCustomerStatusRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                adminService.blockWorker(
                        authentication.getName(), workerId, request));
    }

    // 6. Unblock worker
    @PatchMapping("/{workerId}/unblock")
    public ResponseEntity<AdminWorkerAccountStatusResponse> unblockWorker(
            @PathVariable Long workerId,
            @RequestBody AdminCustomerStatusRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                adminService.unblockWorker(
                        authentication.getName(), workerId, request));
    }

    // 7. Get worker account action history
    @GetMapping("/{workerId}/account-history")
    public ResponseEntity<List<AdminWorkerAccountActionResponse>>
            getWorkerAccountHistory(@PathVariable Long workerId) {

        return ResponseEntity.ok(
                adminService.getWorkerAccountHistory(workerId));
    }
}
