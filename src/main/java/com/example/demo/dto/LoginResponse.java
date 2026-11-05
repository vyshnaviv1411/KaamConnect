
package com.example.demo.dto;

import com.example.demo.entity.Role;

public class LoginResponse {

    private Long userId;
    private String fullName;
    private String email;
    private Role role;
    private String message;
    private String token;

    public LoginResponse(Long userId, String fullName,
                         String email, Role role,
                         String message, String token) {

        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.message = message;
        this.token = token;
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

    public Role getRole() {
        return role;
    }

    public String getMessage() {
        return message;
    }

    public String getToken() {
        return token;
    }
}
