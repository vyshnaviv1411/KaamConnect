
package com.example.demo.dto;

import com.example.demo.entity.PreferredLanguage;

public class CustomerProfileResponse {

    private Long profileId;
    private Long userId;
    private String fullName;
    private String email;
    private String phone;
    private String profilePhoto;
    private PreferredLanguage preferredLanguage;

    public CustomerProfileResponse(
            Long profileId,
            Long userId,
            String fullName,
            String email,
            String phone,
            String profilePhoto,
            PreferredLanguage preferredLanguage) {

        this.profileId = profileId;
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.profilePhoto = profilePhoto;
        this.preferredLanguage = preferredLanguage;
    }

    public Long getProfileId() {
        return profileId;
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

    public String getProfilePhoto() {
        return profilePhoto;
    }

    public PreferredLanguage getPreferredLanguage() {
        return preferredLanguage;
    }
}
