package com.example.demo.dto;

import com.example.demo.entity.AccountStatus;

public class CustomerAccountResponse {

    private Long userId;
    private String fullName;
    private String email;
    private String phone;
    private AccountStatus accountStatus;

    public CustomerAccountResponse(
            Long userId,
            String fullName,
            String email,
            String phone,
            AccountStatus accountStatus) {

        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.accountStatus = accountStatus;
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

    public AccountStatus getAccountStatus() {
        return accountStatus;
    }
}