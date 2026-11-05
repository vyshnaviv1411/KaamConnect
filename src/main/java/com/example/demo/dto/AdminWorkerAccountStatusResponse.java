
package com.example.demo.dto;

import java.time.LocalDateTime;

import com.example.demo.entity.AccountStatus;

public class AdminWorkerAccountStatusResponse {

    private Long workerId;
    private String fullName;
    private String email;
    private String phone;
    private AccountStatus accountStatus;
    private LocalDateTime updatedAt;

    public AdminWorkerAccountStatusResponse(
            Long workerId,
            String fullName,
            String email,
            String phone,
            AccountStatus accountStatus,
            LocalDateTime updatedAt) {

        this.workerId = workerId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.accountStatus = accountStatus;
        this.updatedAt = updatedAt;
    }

    public Long getWorkerId() {
        return workerId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public AccountStatus getAccountStatus() {
        return accountStatus;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
