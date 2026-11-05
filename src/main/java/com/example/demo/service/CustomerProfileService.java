package com.example.demo.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.entity.CustomerProfile;
import com.example.demo.entity.PreferredLanguage;

public interface CustomerProfileService {

    CustomerProfile getCustomerProfile(Long userId);

    CustomerProfile updateCustomerProfile(
            Long userId,
            PreferredLanguage preferredLanguage
    );

    String uploadCustomerProfilePhoto(
            Long userId,
            MultipartFile file
    );

    Resource getCustomerProfilePhoto(Long userId);

    String getCustomerProfilePhotoContentType(Long userId);

    void deleteCustomerProfilePhoto(Long userId);
}