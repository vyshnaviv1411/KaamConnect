package com.example.demo.serviceimpl;

import java.nio.file.Path;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import com.example.demo.entity.CustomerProfile;
import com.example.demo.entity.PreferredLanguage;
import com.example.demo.entity.Role;
import com.example.demo.repository.CustomerProfileRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.CustomerProfilePhotoStorageService;
import com.example.demo.service.CustomerProfileService;

@Service
public class CustomerProfileServiceImpl
        implements CustomerProfileService {

    private final CustomerProfileRepository customerProfileRepository;
    private final UserRepository userRepository;
    private final CustomerProfilePhotoStorageService photoStorageService;

    public CustomerProfileServiceImpl(
            CustomerProfileRepository customerProfileRepository,
            UserRepository userRepository,
            CustomerProfilePhotoStorageService photoStorageService) {

        this.customerProfileRepository = customerProfileRepository;
        this.userRepository = userRepository;
        this.photoStorageService = photoStorageService;
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerProfile getCustomerProfile(Long userId) {

        var user = userRepository.findById(userId)
                .orElseThrow(() ->
                    new RuntimeException("User not found")
                );

        if (user.getRole() != Role.CUSTOMER) {
            throw new IllegalArgumentException(
                    "Only customers can access customer profiles"
            );
        }

        return customerProfileRepository.findByUserUserId(userId)
                .orElseThrow(() ->
                    new RuntimeException("Customer profile not found")
                );
    }

    @Override
    @Transactional
    public CustomerProfile updateCustomerProfile(
            Long userId,
            PreferredLanguage preferredLanguage) {

        CustomerProfile profile = getCustomerProfile(userId);

        profile.setPreferredLanguage(preferredLanguage);

        return customerProfileRepository.save(profile);
    }

    // Upload or replace profile photo
    @Override
    @Transactional
    public String uploadCustomerProfilePhoto(
            Long userId,
            MultipartFile file) {

        CustomerProfile profile = getCustomerProfile(userId);

        String oldPhoto = profile.getProfilePhoto();

        // Store new photo first.
        String newPhoto = photoStorageService.store(file);

        try {
            profile.setProfilePhoto(newPhoto);

            customerProfileRepository.saveAndFlush(profile);

        } catch (RuntimeException e) {

            // Remove newly uploaded file if database update fails.
            photoStorageService.delete(newPhoto);

            throw e;
        }

        // Delete the old photo after the new one is saved.
        if (oldPhoto != null && !oldPhoto.equals(newPhoto)) {
            photoStorageService.delete(oldPhoto);
        }

        return newPhoto;
    }

    // Retrieve profile photo
    @Override
    @Transactional(readOnly = true)
    public Resource getCustomerProfilePhoto(Long userId) {

        CustomerProfile profile = getCustomerProfile(userId);

        String photoName = profile.getProfilePhoto();

        if (photoName == null || photoName.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Customer has not uploaded a profile photo"
            );
        }

        Path photoPath = photoStorageService.load(photoName);

        try {
            return new UrlResource(photoPath.toUri());

        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Profile photo not found"
            );
        }
    }

    // Determine image content type
    @Override
    @Transactional(readOnly = true)
    public String getCustomerProfilePhotoContentType(Long userId) {

        CustomerProfile profile = getCustomerProfile(userId);

        String photoName = profile.getProfilePhoto();

        if (photoName == null || photoName.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Profile photo not found"
            );
        }

        if (photoName.endsWith(".png")) {
            return MediaType.IMAGE_PNG_VALUE;
        }

        if (photoName.endsWith(".jpg")) {
            return MediaType.IMAGE_JPEG_VALUE;
        }

        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Unsupported profile photo"
        );
    }

    // Delete profile photo
    @Override
    @Transactional
    public void deleteCustomerProfilePhoto(Long userId) {

        CustomerProfile profile = getCustomerProfile(userId);

        String photoName = profile.getProfilePhoto();

        if (photoName == null || photoName.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No profile photo available to delete"
            );
        }

        profile.setProfilePhoto(null);

        customerProfileRepository.saveAndFlush(profile);

        photoStorageService.delete(photoName);
    }
}