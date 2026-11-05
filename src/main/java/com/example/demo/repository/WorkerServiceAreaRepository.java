
package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.WorkerServiceArea;

@Repository
public interface WorkerServiceAreaRepository
        extends JpaRepository<WorkerServiceArea, Long> {

    List<WorkerServiceArea>
    findByWorkerProfile_WorkerProfileIdOrderByCreatedAtDesc(
            Long workerProfileId
    );

    List<WorkerServiceArea>
    findByWorkerProfile_WorkerProfileIdAndActiveTrueOrderByCreatedAtDesc(
            Long workerProfileId
    );

    Optional<WorkerServiceArea>
    findByServiceAreaIdAndWorkerProfile_WorkerProfileId(
            Long serviceAreaId,
            Long workerProfileId
    );

    Optional<WorkerServiceArea>
    findByWorkerProfile_WorkerProfileIdAndLocalityIgnoreCaseAndCityIgnoreCaseAndStateIgnoreCaseAndPincode(
            Long workerProfileId,
            String locality,
            String city,
            String state,
            String pincode
    );

    boolean
    existsByWorkerProfile_WorkerProfileIdAndLocalityIgnoreCaseAndCityIgnoreCaseAndStateIgnoreCaseAndPincodeAndServiceAreaIdNot(
            Long workerProfileId,
            String locality,
            String city,
            String state,
            String pincode,
            Long serviceAreaId
    );
    List<WorkerServiceArea>
    findByLocalityIgnoreCaseAndCityIgnoreCaseAndStateIgnoreCaseAndActiveTrue(
            String locality,
            String city,
            String state
    );
    
    List<WorkerServiceArea>
    findByLocalityIgnoreCaseAndCityIgnoreCaseAndStateIgnoreCaseAndPincodeAndActiveTrue(
            String locality,
            String city,
            String state,
            String pincode
    );
}
