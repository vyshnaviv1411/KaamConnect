
package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.CustomerAddress;
import org.springframework.data.jpa.repository.Query;

public interface CustomerAddressRepository
        extends JpaRepository<CustomerAddress, Long> {

    @Query("SELECT c FROM CustomerAddress c WHERE c.customerProfile.profileId = :profileId")
	List<CustomerAddress> findByCustomerProfileProfileId(
        Long profileId
    );

    @Query("SELECT c FROM CustomerAddress c WHERE c.addressId = :addressId AND c.customerProfile.profileId = :profileId")
	Optional<CustomerAddress> findByAddressIdAndCustomerProfileProfileId(
        Long addressId,
        Long profileId
    );

    boolean existsByCustomerProfileProfileIdAndDefaultAddressTrue(
        Long profileId
    );
}
