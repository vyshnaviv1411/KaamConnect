
package com.example.demo.dto;

import com.example.demo.entity.PreferredLanguage;

import jakarta.validation.constraints.NotNull;

public class CustomerProfileUpdateRequest {

    @NotNull(message = "Preferred language is required")
    private PreferredLanguage preferredLanguage;

    public PreferredLanguage getPreferredLanguage() {
        return preferredLanguage;
    }

    public void setPreferredLanguage(
            PreferredLanguage preferredLanguage) {
        this.preferredLanguage = preferredLanguage;
    }
}
