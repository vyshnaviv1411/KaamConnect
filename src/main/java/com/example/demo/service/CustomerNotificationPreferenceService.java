package com.example.demo.service;

import com.example.demo.dto.CustomerNotificationPreferenceRequest;
import com.example.demo.dto.CustomerNotificationPreferenceResponse;

public interface CustomerNotificationPreferenceService {

    CustomerNotificationPreferenceResponse getPreferences(Long userId);

    CustomerNotificationPreferenceResponse updatePreferences(
            Long userId,
            CustomerNotificationPreferenceRequest request);
}