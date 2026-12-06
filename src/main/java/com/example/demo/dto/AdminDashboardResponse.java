package com.example.demo.dto;

public class AdminDashboardResponse {

    private long totalUsers;
    private long totalCustomers;
    private long totalWorkers;
    private long totalAdmins;

    private long activeAccounts;
    private long inactiveAccounts;
    private long blockedAccounts;
    private long totalBookings;
    private long completedBookings;
    private long openOpportunities;
    private long openComplaints;
    private long totalReviews;
    private long pendingBookingRequests;
    private long totalInspections;
    private long totalQuotations;
    private long activeJobs;
    private long pendingIdentityVerifications;
    private long pendingSkillVerifications;
    private long pendingTravelOriginRequests;
    private long openSupportRequests;
    private long pendingInspections;
    private long pendingQuotations;
    private long completedJobs;

    public AdminDashboardResponse() {
    }

    public AdminDashboardResponse(
            long totalUsers,
            long totalCustomers,
            long totalWorkers,
            long totalAdmins,
            long activeAccounts,
            long inactiveAccounts,
            long blockedAccounts,
            long totalBookings,
            long completedBookings,
            long openOpportunities,
            long openComplaints,
            long totalReviews,
            long pendingBookingRequests,
            long totalInspections,
            long totalQuotations,
            long activeJobs,
            long pendingIdentityVerifications,
            long pendingSkillVerifications,
            long pendingTravelOriginRequests,
            long openSupportRequests,
            long pendingInspections,
            long pendingQuotations,
            long completedJobs) {

        this.totalUsers = totalUsers;
        this.totalCustomers = totalCustomers;
        this.totalWorkers = totalWorkers;
        this.totalAdmins = totalAdmins;
        this.activeAccounts = activeAccounts;
        this.inactiveAccounts = inactiveAccounts;
        this.blockedAccounts = blockedAccounts;
        this.totalBookings = totalBookings;
        this.completedBookings = completedBookings;
        this.openOpportunities = openOpportunities;
        this.openComplaints = openComplaints;
        this.totalReviews = totalReviews;
        this.pendingBookingRequests = pendingBookingRequests;
        this.totalInspections = totalInspections;
        this.totalQuotations = totalQuotations;
        this.activeJobs = activeJobs;
        this.pendingIdentityVerifications = pendingIdentityVerifications;
        this.pendingSkillVerifications = pendingSkillVerifications;
        this.pendingTravelOriginRequests = pendingTravelOriginRequests;
        this.openSupportRequests = openSupportRequests;
        this.pendingInspections = pendingInspections;
        this.pendingQuotations = pendingQuotations;
        this.completedJobs = completedJobs;
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public long getTotalCustomers() {
        return totalCustomers;
    }

    public long getTotalWorkers() {
        return totalWorkers;
    }

    public long getTotalAdmins() {
        return totalAdmins;
    }

    public long getActiveAccounts() {
        return activeAccounts;
    }

    public long getInactiveAccounts() {
        return inactiveAccounts;
    }

    public long getBlockedAccounts() {
        return blockedAccounts;
    }

    public long getTotalBookings() {
        return totalBookings;
    }

    public long getCompletedBookings() {
        return completedBookings;
    }

    public long getOpenOpportunities() {
        return openOpportunities;
    }

    public long getOpenComplaints() {
        return openComplaints;
    }

    public long getTotalReviews() {
        return totalReviews;
    }

    public long getPendingBookingRequests() {
        return pendingBookingRequests;
    }

    public long getTotalInspections() {
        return totalInspections;
    }

    public long getTotalQuotations() {
        return totalQuotations;
    }

    public long getActiveJobs() {
        return activeJobs;
    }

    public long getPendingIdentityVerifications() {
        return pendingIdentityVerifications;
    }

    public long getPendingSkillVerifications() {
        return pendingSkillVerifications;
    }

    public long getPendingTravelOriginRequests() {
        return pendingTravelOriginRequests;
    }

    public long getOpenSupportRequests() {
        return openSupportRequests;
    }

    public long getPendingInspections() {
        return pendingInspections;
    }

    public long getPendingQuotations() {
        return pendingQuotations;
    }

    public long getCompletedJobs() {
        return completedJobs;
    }
}