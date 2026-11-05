package com.example.demo.service;

import com.example.demo.dto.CustomerServiceLocationResponse;

public interface CustomerServiceLocationService {

    CustomerServiceLocationResponse selectServiceLocation(
            Long userId, Long addressId);

    CustomerServiceLocationResponse getSelectedServiceLocation(
            Long userId);
}