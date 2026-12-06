package com.example.demo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.WorkerDashboardStats;
import com.example.demo.service.WorkerDashboardService;

@RestController
@RequestMapping("/api/worker/dashboard")
public class WorkerDashboardController {

    private final WorkerDashboardService workerDashboardService;

    public WorkerDashboardController(
            WorkerDashboardService workerDashboardService) {
        this.workerDashboardService = workerDashboardService;
    }

    @GetMapping("/statistics")
    public ResponseEntity<WorkerDashboardStats> getStatistics(
            Authentication authentication) {
        return ResponseEntity.ok(
                workerDashboardService.getStatistics(authentication.getName()));
    }
}
