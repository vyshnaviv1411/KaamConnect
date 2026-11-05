package com.example.demo.serviceimpl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.CustomerNotificationPreferenceRequest;
import com.example.demo.dto.CustomerNotificationPreferenceResponse;
import com.example.demo.entity.CustomerNotificationPreference;
import com.example.demo.entity.CustomerProfile;
import com.example.demo.repository.CustomerNotificationPreferenceRepository;
import com.example.demo.repository.CustomerProfileRepository;
import com.example.demo.service.CustomerNotificationPreferenceService;
import com.example.demo.exception.ResourceNotFoundException;

@Service
public class CustomerNotificationPreferenceServiceImpl
        implements CustomerNotificationPreferenceService {

    private final CustomerProfileRepository profileRepository;

    private final CustomerNotificationPreferenceRepository
            preferenceRepository;

    public CustomerNotificationPreferenceServiceImpl(
            CustomerProfileRepository profileRepository,
            CustomerNotificationPreferenceRepository preferenceRepository) {

        this.profileRepository = profileRepository;
        this.preferenceRepository = preferenceRepository;
    }

    @Override
    @Transactional
    public CustomerNotificationPreferenceResponse getPreferences(
            Long userId) {

        CustomerProfile profile = profileRepository
                .findByUserUserId(userId)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Customer profile not found"));

        CustomerNotificationPreference preference =
                preferenceRepository
                    .findByCustomerProfileProfileId(
                            profile.getProfileId())
                    .orElseGet(() -> createDefaultPreferences(profile));

        return convertToResponse(preference);
    }

    @Override
    @Transactional
    public CustomerNotificationPreferenceResponse updatePreferences(
            Long userId,
            CustomerNotificationPreferenceRequest request) {

        CustomerProfile profile = profileRepository
                .findByUserUserId(userId)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Customer profile not found"));

        CustomerNotificationPreference preference =
                preferenceRepository
                    .findByCustomerProfileProfileId(
                            profile.getProfileId())
                    .orElseGet(() -> createDefaultPreferences(profile));

        preference.setBookingUpdates(request.getBookingUpdates());
        preference.setQuotationUpdates(request.getQuotationUpdates());
        preference.setPromotionalUpdates(request.getPromotionalUpdates());

        CustomerNotificationPreference savedPreference =
                preferenceRepository.save(preference);

        return convertToResponse(savedPreference);
    }

    private CustomerNotificationPreference createDefaultPreferences(
            CustomerProfile profile) {

        CustomerNotificationPreference preference =
                new CustomerNotificationPreference();

        preference.setCustomerProfile(profile);
        preference.setBookingUpdates(true);
        preference.setQuotationUpdates(true);
        preference.setPromotionalUpdates(false);

        return preferenceRepository.save(preference);
    }

    private CustomerNotificationPreferenceResponse convertToResponse(
            CustomerNotificationPreference preference) {

        return new CustomerNotificationPreferenceResponse(
                preference.getPreferenceId(),
                preference.isBookingUpdates(),
                preference.isQuotationUpdates(),
                preference.isPromotionalUpdates()
        );
    }
}