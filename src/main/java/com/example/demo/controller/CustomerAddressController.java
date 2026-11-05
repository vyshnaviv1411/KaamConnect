
package com.example.demo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.example.demo.dto.CustomerAddressRequest;
import com.example.demo.dto.CustomerAddressResponse;
import com.example.demo.entity.CustomerAddress;
import com.example.demo.service.CustomerAddressService;
import com.example.demo.service.UserService;

@RestController
@RequestMapping("/api/customer/addresses")
public class CustomerAddressController {

    private final CustomerAddressService addressService;
    private final UserService userService;

    public CustomerAddressController(
            CustomerAddressService addressService,
            UserService userService) {

        this.addressService = addressService;
        this.userService = userService;
    }

    // Add a new address
    @PostMapping
    public ResponseEntity<CustomerAddressResponse> addAddress(
            Authentication authentication,
            @Valid @RequestBody CustomerAddressRequest request) {

        Long userId = getLoggedInUserId(authentication);

        CustomerAddress address =
                addressService.addAddress(userId, request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(convertToResponse(address));
    }

    // Get all saved addresses
    @GetMapping
    public ResponseEntity<List<CustomerAddressResponse>> getAllAddresses(
            Authentication authentication) {

        Long userId = getLoggedInUserId(authentication);

        List<CustomerAddressResponse> response =
                addressService.getAllAddresses(userId)
                    .stream()
                    .map(this::convertToResponse)
                    .toList();

        return ResponseEntity.ok(response);
    }

    // Update an existing address
    @PutMapping("/{addressId}")
    public ResponseEntity<CustomerAddressResponse> updateAddress(
            Authentication authentication,
            @PathVariable Long addressId,
            @Valid @RequestBody CustomerAddressRequest request) {

        Long userId = getLoggedInUserId(authentication);

        CustomerAddress updatedAddress =
                addressService.updateAddress(
                    userId,
                    addressId,
                    request
                );

        return ResponseEntity.ok(
            convertToResponse(updatedAddress)
        );
    }

    // Delete an address
    @DeleteMapping("/{addressId}")
    public ResponseEntity<String> deleteAddress(
            Authentication authentication,
            @PathVariable Long addressId) {

        Long userId = getLoggedInUserId(authentication);

        addressService.deleteAddress(userId, addressId);

        return ResponseEntity.ok(
            "Address deleted successfully"
        );
    }

    // Set an address as default
    @PatchMapping("/{addressId}/default")
    public ResponseEntity<CustomerAddressResponse> setDefaultAddress(
            Authentication authentication,
            @PathVariable Long addressId) {

        Long userId = getLoggedInUserId(authentication);

        CustomerAddress address =
                addressService.setDefaultAddress(
                    userId,
                    addressId
                );

        return ResponseEntity.ok(
            convertToResponse(address)
        );
    }

    // Identify the logged-in user through JWT authentication
    private Long getLoggedInUserId(
            Authentication authentication) {

        var user = userService.getUserByEmail(
            authentication.getName()
        ).orElseThrow(() ->
            new RuntimeException("User not found")
        );

        return user.getUserId();
    }

    // Convert entity into response DTO
    private CustomerAddressResponse convertToResponse(
            CustomerAddress address) {

        return new CustomerAddressResponse(
            address.getAddressId(),
            address.getAddressLabel(),
            address.getAddressLine(),
            address.getLandmark(),
            address.getLocality(),
            address.getCity(),
            address.getState(),
            address.getPincode(),
            address.getLatitude(),
            address.getLongitude(),
            address.isDefaultAddress()
        );
    }
    
    @PatchMapping("/{addressId}/select-service-address")
    public ResponseEntity<CustomerAddressResponse> selectServiceAddress(
            Authentication authentication,
            @PathVariable Long addressId) {

        Long userId = getLoggedInUserId(authentication);

        CustomerAddress address =
                addressService.selectServiceAddress(
                        userId,
                        addressId
                );

        return ResponseEntity.ok(
                convertToResponse(address)
        );
    }
}
