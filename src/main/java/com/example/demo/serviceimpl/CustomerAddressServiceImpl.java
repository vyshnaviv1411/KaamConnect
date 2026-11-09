
package com.example.demo.serviceimpl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.CustomerAddressRequest;
import com.example.demo.entity.CustomerAddress;
import com.example.demo.entity.CustomerProfile;
import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.CustomerAddressRepository;
import com.example.demo.repository.CustomerProfileRepository;
import com.example.demo.service.CustomerAddressService;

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

    // --------------------------------------------------
    // COMMON CUSTOMER PROFILE RETRIEVAL
    // --------------------------------------------------

    private CustomerProfile getProfile(Long userId) {

        return profileRepository.findByUserUserId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Customer profile not found"
                        )
                );
    }

    // --------------------------------------------------
    // ADD CUSTOMER ADDRESS
    // --------------------------------------------------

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

    // --------------------------------------------------
    // GET ALL CUSTOMER ADDRESSES
    // --------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<CustomerAddress> getAllAddresses(Long userId) {

        CustomerProfile profile = getProfile(userId);

        return addressRepository.findByCustomerProfileProfileId(
                profile.getProfileId()
        );
    }

    // --------------------------------------------------
    // UPDATE CUSTOMER ADDRESS
    // --------------------------------------------------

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
                                new ResourceNotFoundException(
                                        "Address not found"
                                )
                        );

        copyAddressDetails(address, request);

        return addressRepository.save(address);
    }

    // --------------------------------------------------
    // DELETE CUSTOMER ADDRESS
    // --------------------------------------------------

    @Override
    @Transactional
    public void deleteAddress(
            Long userId,
            Long addressId) {

        CustomerProfile profile = getProfile(userId);

        // Verify address ownership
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

        // Clear selected service address before deleting
        if (profile.getSelectedServiceAddress() != null
                && profile.getSelectedServiceAddress()
                        .getAddressId().equals(addressId)) {

            profile.setSelectedServiceAddress(null);

            profileRepository.save(profile);
        }

        // Delete address
        addressRepository.delete(address);
    }

    // --------------------------------------------------
    // SET DEFAULT ADDRESS
    // --------------------------------------------------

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

        // Set selected address as default
        selectedAddress.setDefaultAddress(true);

        addressRepository.saveAll(addresses);

        return selectedAddress;
    }

    // --------------------------------------------------
    // SELECT SERVICE ADDRESS
    // --------------------------------------------------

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

    // --------------------------------------------------
    // COPY ADDRESS DETAILS
    // --------------------------------------------------

    private void copyAddressDetails(
            CustomerAddress address,
            CustomerAddressRequest request) {

        // Validate coordinates before saving
        validateCoordinates(
                request.getLatitude(),
                request.getLongitude()
        );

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

    // --------------------------------------------------
    // COORDINATE VALIDATION
    // --------------------------------------------------

    private void validateCoordinates(
            Double latitude,
            Double longitude) {

        // Both coordinates must be supplied together
        if ((latitude == null) != (longitude == null)) {

            throw new BadRequestException(
                    "Latitude and longitude must be provided together"
            );
        }

        // Coordinates are optional when saving an address
        if (latitude == null) {
            return;
        }

        // Validate latitude
        if (!Double.isFinite(latitude)
                || latitude < -90
                || latitude > 90) {

            throw new BadRequestException(
                    "Latitude must be between -90 and 90"
            );
        }

        // Validate longitude
        if (!Double.isFinite(longitude)
                || longitude < -180
                || longitude > 180) {

            throw new BadRequestException(
                    "Longitude must be between -180 and 180"
            );
        }
    }
}
