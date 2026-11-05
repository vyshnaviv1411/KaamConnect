
package com.example.demo.dto;

import com.example.demo.entity.Role;
import com.example.demo.entity.AccountStatus;

public class UserProfileResponse {

    private Long userId;
    private String fullName;
    private String email;
    private String phone;
    private Role role;
    private AccountStatus accountStatus;

    public UserProfileResponse(
            Long userId,
            String fullName,
            String email,
            String phone,
            Role role,
            AccountStatus accountStatus) {

        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.role = role;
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

    public Role getRole() {
        return role;
    }

    public AccountStatus getAccountStatus() {
        return accountStatus;
    }
}
