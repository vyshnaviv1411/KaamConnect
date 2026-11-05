package com.example.demo.dto;

public class AdminDashboardResponse {

    private long totalUsers;
    private long totalCustomers;
    private long totalWorkers;
    private long totalAdmins;

    private long activeAccounts;
    private long inactiveAccounts;
    private long blockedAccounts;

    public AdminDashboardResponse() {
    }

    public AdminDashboardResponse(
            long totalUsers,
            long totalCustomers,
            long totalWorkers,
            long totalAdmins,
            long activeAccounts,
            long inactiveAccounts,
            long blockedAccounts) {

        this.totalUsers = totalUsers;
        this.totalCustomers = totalCustomers;
        this.totalWorkers = totalWorkers;
        this.totalAdmins = totalAdmins;
        this.activeAccounts = activeAccounts;
        this.inactiveAccounts = inactiveAccounts;
        this.blockedAccounts = blockedAccounts;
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
}