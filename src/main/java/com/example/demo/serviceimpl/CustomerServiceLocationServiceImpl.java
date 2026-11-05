package com.example.demo.serviceimpl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.CustomerServiceLocationResponse;
import com.example.demo.entity.CustomerAddress;
import com.example.demo.entity.CustomerProfile;
import com.example.demo.repository.CustomerAddressRepository;
import com.example.demo.repository.CustomerProfileRepository;
import com.example.demo.service.CustomerServiceLocationService;
import com.example.demo.exception.ResourceNotFoundException;

@Service
public class CustomerServiceLocationServiceImpl
        implements CustomerServiceLocationService {

    private final CustomerProfileRepository profileRepository;
    private final CustomerAddressRepository addressRepository;

    public CustomerServiceLocationServiceImpl(
            CustomerProfileRepository profileRepository,
            CustomerAddressRepository addressRepository) {

        this.profileRepository = profileRepository;
        this.addressRepository = addressRepository;
    }

    @Override
    @Transactional
    public CustomerServiceLocationResponse selectServiceLocation(
            Long userId, Long addressId) {

        CustomerProfile profile = profileRepository
                .findByUserUserId(userId)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Customer profile not found"));

        CustomerAddress address = addressRepository
                .findByAddressIdAndCustomerProfileProfileId(
                        addressId, profile.getProfileId())
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Address not found for this customer"));

        profile.setSelectedServiceAddress(address);

        profileRepository.save(profile);

        return convertToResponse(address);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerServiceLocationResponse getSelectedServiceLocation(
            Long userId) {

        CustomerProfile profile = profileRepository
                .findByUserUserId(userId)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Customer profile not found"));

        CustomerAddress address = profile.getSelectedServiceAddress();

        if (address == null) {
            throw new ResourceNotFoundException(
                    "No service location has been selected");
        }

        return convertToResponse(address);
    }

    private CustomerServiceLocationResponse convertToResponse(
            CustomerAddress address) {

        return new CustomerServiceLocationResponse(
                address.getAddressId(),
                address.getAddressLabel(),
                address.getAddressLine(),
                address.getLandmark(),
                address.getLocality(),
                address.getCity(),
                address.getState(),
                address.getPincode()
        );
    }
}