package com.example.demo.dto;

public record WorkerDashboardStats(
        long bookingRequests,
        long upcomingAppointments,
        long pendingInspections,
        long quotationsAwaitingCustomer,
        long activeJobs,
        long completedJobs,
        long reviewCount,
        Double averageRating) {
}
