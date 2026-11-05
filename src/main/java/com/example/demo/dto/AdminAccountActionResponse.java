
package com.example.demo.dto;

import java.time.LocalDateTime;

public class AdminAccountActionResponse {

    private Long actionId;
    private Long customerId;
    private String customerName;
    private Long adminId;
    private String adminName;
    private String adminEmail;
    private String previousStatus;
    private String newStatus;
    private String reason;
    private LocalDateTime actionAt;

    public AdminAccountActionResponse(
            Long actionId,
            Long customerId,
            String customerName,
            Long adminId,
            String adminName,
            String adminEmail,
            String previousStatus,
            String newStatus,
            String reason,
            LocalDateTime actionAt) {

        this.actionId = actionId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.adminId = adminId;
        this.adminName = adminName;
        this.adminEmail = adminEmail;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.reason = reason;
        this.actionAt = actionAt;
    }

    public Long getActionId() { return actionId; }
    public Long getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public Long getAdminId() { return adminId; }
    public String getAdminName() { return adminName; }
    public String getAdminEmail() { return adminEmail; }
    public String getPreviousStatus() { return previousStatus; }
    public String getNewStatus() { return newStatus; }
    public String getReason() { return reason; }
    public LocalDateTime getActionAt() { return actionAt; }
}
