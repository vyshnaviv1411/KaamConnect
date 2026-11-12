
package com.example.demo.dto;

public class AdminDashboardStats {

    private long totalUsers;
    private long totalCustomers;
    private long totalWorkers;
    private long totalAdmins;

    private long activeAccounts;
    private long inactiveAccounts;
    private long blockedAccounts;

    public AdminDashboardStats() {
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public long getTotalCustomers() {
        return totalCustomers;
    }

    public void setTotalCustomers(long totalCustomers) {
        this.totalCustomers = totalCustomers;
    }

    public long getTotalWorkers() {
        return totalWorkers;
    }

    public void setTotalWorkers(long totalWorkers) {
        this.totalWorkers = totalWorkers;
    }

    public long getTotalAdmins() {
        return totalAdmins;
    }

    public void setTotalAdmins(long totalAdmins) {
        this.totalAdmins = totalAdmins;
    }

    public long getActiveAccounts() {
        return activeAccounts;
    }

    public void setActiveAccounts(long activeAccounts) {
        this.activeAccounts = activeAccounts;
    }

    public long getInactiveAccounts() {
        return inactiveAccounts;
    }

    public void setInactiveAccounts(long inactiveAccounts) {
        this.inactiveAccounts = inactiveAccounts;
    }

    public long getBlockedAccounts() {
        return blockedAccounts;
    }

    public void setBlockedAccounts(long blockedAccounts) {
        this.blockedAccounts = blockedAccounts;
    }
}
