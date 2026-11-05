
package com.example.demo.serviceimpl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.CustomerAddressRequest;
import com.example.demo.entity.CustomerAddress;
import com.example.demo.entity.CustomerProfile;
import com.example.demo.repository.CustomerAddressRepository;
import com.example.demo.repository.CustomerProfileRepository;
import com.example.demo.service.CustomerAddressService;
import com.example.demo.exception.ResourceNotFoundException;

@Service
public class CustomerAddressServiceImpl
        implements CustomerAddressService {

    private final CustomerAddressRepository addressRepository;
    private final CustomerProfileRepository profileRepository;

    public CustomerAddressServiceImpl(
            CustomerAddressRepository addressRepository,
            CustomerProfileRepository profileRepository) {

        this.addressRepository = addressRepository;
        this.profileRepository = profileRepository;
    }

    private CustomerProfile getProfile(Long userId) {

        return profileRepository.findByUserUserId(userId)
                .orElseThrow(() ->
                new ResourceNotFoundException("Customer profile not found")
                );
    }

    @Override
    @Transactional
    public CustomerAddress addAddress(
            Long userId,
            CustomerAddressRequest request) {

        CustomerProfile profile = getProfile(userId);

        List<CustomerAddress> existingAddresses =
                addressRepository.findByCustomerProfileProfileId(
                    profile.getProfileId()
                );

        CustomerAddress address = new CustomerAddress();

        address.setCustomerProfile(profile);

        copyAddressDetails(address, request);

        // First address automatically becomes default
        address.setDefaultAddress(existingAddresses.isEmpty());

        return addressRepository.save(address);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerAddress> getAllAddresses(Long userId) {

        CustomerProfile profile = getProfile(userId);

        return addressRepository.findByCustomerProfileProfileId(
            profile.getProfileId()
        );
    }

    @Override
    @Transactional
    public CustomerAddress updateAddress(
            Long userId,
            Long addressId,
            CustomerAddressRequest request) {

        CustomerProfile profile = getProfile(userId);

        CustomerAddress address =
                addressRepository
                    .findByAddressIdAndCustomerProfileProfileId(
                        addressId,
                        profile.getProfileId()
                    )
                    .orElseThrow(() ->
                    new ResourceNotFoundException("Address not found")
                    );

        copyAddressDetails(address, request);

        return addressRepository.save(address);
    }

    @Override
    @Transactional
    public void deleteAddress(Long userId, Long addressId) {

        // 1. Get the logged-in customer's profile
        CustomerProfile profile = getProfile(userId);

        // 2. Find the address and verify ownership
        CustomerAddress address =
                addressRepository
                        .findByAddressIdAndCustomerProfileProfileId(
                                addressId,
                                profile.getProfileId()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Address not found for this customer"
                                )
                        );

        // 3. If this is the selected service address,
        // clear the selection before deleting it
        if (profile.getSelectedServiceAddress() != null
                && profile.getSelectedServiceAddress()
                        .getAddressId().equals(addressId)) {

            profile.setSelectedServiceAddress(null);

            profileRepository.save(profile);
        }

        // 4. If this is the default address,
        // prevent the customer from having no default address
        // only if your existing business rules require a default.

        // 5. Delete the address
        addressRepository.delete(address);
    }
    @Override
    @Transactional
    public CustomerAddress setDefaultAddress(
            Long userId,
            Long addressId) {

        CustomerProfile profile = getProfile(userId);

        List<CustomerAddress> addresses =
                addressRepository.findByCustomerProfileProfileId(
                    profile.getProfileId()
                );

        CustomerAddress selectedAddress =
                addresses.stream()
                    .filter(address ->
                        address.getAddressId().equals(addressId)
                    )
                    .findFirst()
                    .orElseThrow(() ->
                        new RuntimeException(
                            "Address not found for this customer"
                        )
                    );

        // Remove default status from all saved addresses
        for (CustomerAddress address : addresses) {
            address.setDefaultAddress(false);
        }

        selectedAddress.setDefaultAddress(true);

        addressRepository.saveAll(addresses);

        return selectedAddress;
    }

    private void copyAddressDetails(
            CustomerAddress address,
            CustomerAddressRequest request) {

        address.setAddressLabel(request.getAddressLabel());
        address.setAddressLine(request.getAddressLine());
        address.setLandmark(request.getLandmark());
        address.setLocality(request.getLocality());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setPincode(request.getPincode());
        address.setLatitude(request.getLatitude());
        address.setLongitude(request.getLongitude());
    }
    
    @Override
    @Transactional
    public CustomerAddress selectServiceAddress(
            Long userId,
            Long addressId) {

        CustomerProfile profile = getProfile(userId);

        CustomerAddress address =
                addressRepository
                        .findByAddressIdAndCustomerProfileProfileId(
                                addressId,
                                profile.getProfileId()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Address not found for this customer"
                                )
                        );

        profile.setSelectedServiceAddress(address);

        profileRepository.save(profile);

        return address;
    }
}
