
package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.InspectionFeeConfiguration;

@Repository
public interface InspectionFeeConfigurationRepository
        extends JpaRepository<InspectionFeeConfiguration, Long> {

    Optional<InspectionFeeConfiguration>
    findByConfigurationKey(String configurationKey);
}
