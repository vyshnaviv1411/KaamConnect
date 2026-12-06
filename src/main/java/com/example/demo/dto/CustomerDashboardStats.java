package com.example.demo.dto;

public record CustomerDashboardStats(
        long totalBookings,
        long pendingBookings,
        long upcomingBookings,
        long completedBookings,
        long inspections,
        long quotationsAwaitingDecision,
        long activeJobs,
        long completedJobs,
        long openPostedJobs) {
}
