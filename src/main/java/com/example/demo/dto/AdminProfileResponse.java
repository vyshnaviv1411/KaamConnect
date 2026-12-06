package com.example.demo.dto;

import java.time.LocalDateTime;

import com.example.demo.entity.AccountStatus;
import com.example.demo.entity.Role;

public class AdminProfileResponse {

    private Long userId;
    private String fullName;
    private String email;
    private String phone;
    private boolean profilePhotoAvailable;
    private Role role;
    private AccountStatus accountStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public AdminProfileResponse() {
    }

    public AdminProfileResponse(
            Long userId,
            String fullName,
            String email,
            String phone,
            boolean profilePhotoAvailable,
            Role role,
            AccountStatus accountStatus,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {

        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.profilePhotoAvailable = profilePhotoAvailable;
        this.role = role;
        this.accountStatus = accountStatus;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getUserId() {
        return userId;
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

    public boolean isProfilePhotoAvailable() {
        return profilePhotoAvailable;
    }

    public Role getRole() {
        return role;
    }

    public AccountStatus getAccountStatus() {
        return accountStatus;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}