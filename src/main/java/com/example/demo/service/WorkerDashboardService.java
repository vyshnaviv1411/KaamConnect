package com.example.demo.service;

import com.example.demo.dto.WorkerDashboardStats;

public interface WorkerDashboardService {

    WorkerDashboardStats getStatistics(String workerEmail);
}
