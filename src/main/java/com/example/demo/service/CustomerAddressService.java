
package com.example.demo.service;

import java.util.List;

import com.example.demo.entity.CustomerAddress;
import com.example.demo.dto.CustomerAddressRequest;

public interface CustomerAddressService {

    CustomerAddress addAddress(
            Long userId,
            CustomerAddressRequest request
    );

    List<CustomerAddress> getAllAddresses(Long userId);

    CustomerAddress updateAddress(
            Long userId,
            Long addressId,
            CustomerAddressRequest request
    );

    void deleteAddress(
            Long userId,
            Long addressId
    );

    CustomerAddress setDefaultAddress(
            Long userId,
            Long addressId
    );
    
    CustomerAddress selectServiceAddress(
            Long userId,
            Long addressId
    );
}
