package com.example.demo.controller;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.MaterialBillDownloadResponse;
import com.example.demo.dto.MaterialBillResponse;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.service.MaterialBillService;
import com.example.demo.service.UserService;

@RestController
@RequestMapping("/api/worker/material-bills")
public class WorkerMaterialBillController {

    private final MaterialBillService materialBillService;
    private final UserService userService;

    public WorkerMaterialBillController(
            MaterialBillService materialBillService,
            UserService userService) {

        this.materialBillService = materialBillService;
        this.userService = userService;
    }

    // =====================================================
    // GET LOGGED-IN WORKER ID
    // =====================================================

    private Long getLoggedInWorkerId(
            Authentication authentication) {

        if (authentication == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication is required");
        }

        User user = userService.getUserByEmail(
                authentication.getName())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Authenticated user not found"));

        if (user.getRole() != Role.WORKER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only workers can access material bills");
        }

        return user.getUserId();
    }

    // =====================================================
    // 1. UPLOAD MATERIAL BILL
    // =====================================================

    @PostMapping(
        value = "/jobs/{jobId}",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<MaterialBillResponse> uploadMaterialBill(
            Authentication authentication,
            @PathVariable Long jobId,
            @RequestParam("file") MultipartFile file) {

        MaterialBillResponse response =
                materialBillService.uploadMaterialBill(
                        getLoggedInWorkerId(authentication),
                        jobId,
                        file);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // =====================================================
    // 2. LIST MATERIAL BILLS FOR A JOB
    // =====================================================

    @GetMapping("/jobs/{jobId}")
    public ResponseEntity<List<MaterialBillResponse>> getJobBills(
            Authentication authentication,
            @PathVariable Long jobId) {

        return ResponseEntity.ok(
                materialBillService.getWorkerMaterialBills(
                        getLoggedInWorkerId(authentication),
                        jobId));
    }

    // =====================================================
    // 3. DOWNLOAD MATERIAL BILL
    // =====================================================

    @GetMapping("/{materialBillId}/download")
    public ResponseEntity<Resource> downloadMaterialBill(
            Authentication authentication,
            @PathVariable Long materialBillId) {

        MaterialBillDownloadResponse response =
                materialBillService.downloadWorkerMaterialBill(
                        getLoggedInWorkerId(authentication),
                        materialBillId);

        ContentDisposition disposition =
                ContentDisposition.attachment()
                        .filename(
                                response.getOriginalFileName(),
                                StandardCharsets.UTF_8)
                        .build();

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        response.getContentType()))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        disposition.toString())
                .body(response.getResource());
    }
}