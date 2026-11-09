
package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.entity.CustomerProfile;

public interface CustomerProfileRepository
        extends JpaRepository<CustomerProfile, Long> {

    // Retrieve the customer profile along with its selected service address.
    @Query("""
            SELECT cp
            FROM CustomerProfile cp
            LEFT JOIN FETCH cp.selectedServiceAddress
            WHERE cp.user.userId = :userId
            """)
    Optional<CustomerProfile> findByUserUserId(
            @Param("userId") Long userId
    );

    boolean existsByUserUserId(Long userId);
}
