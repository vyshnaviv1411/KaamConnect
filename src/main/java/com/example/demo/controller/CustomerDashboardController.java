package com.example.demo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.CustomerDashboardStats;
import com.example.demo.service.CustomerDashboardService;

@RestController
@RequestMapping("/api/customer/dashboard")
public class CustomerDashboardController {

    private final CustomerDashboardService customerDashboardService;

    public CustomerDashboardController(
            CustomerDashboardService customerDashboardService) {
        this.customerDashboardService = customerDashboardService;
    }

    @GetMapping("/statistics")
    public ResponseEntity<CustomerDashboardStats> getStatistics(
            Authentication authentication) {
        return ResponseEntity.ok(
                customerDashboardService.getStatistics(authentication.getName()));
    }
}
