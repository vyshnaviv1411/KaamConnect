package com.example.demo.service;

import com.example.demo.dto.CustomerDashboardStats;

public interface CustomerDashboardService {

    CustomerDashboardStats getStatistics(String customerEmail);
}
