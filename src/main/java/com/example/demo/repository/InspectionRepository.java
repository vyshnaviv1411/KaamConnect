package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Inspection;

@Repository
public interface InspectionRepository extends JpaRepository<Inspection, Long> {

    Optional<Inspection> findByBooking_BookingId(Long bookingId);

    Optional<Inspection> findByInspectionIdAndBooking_WorkerProfile_WorkerProfileId(
            Long inspectionId,
            Long workerProfileId
    );

    Optional<Inspection> findByInspectionIdAndBooking_CustomerProfile_ProfileId(
            Long inspectionId,
            Long customerProfileId
    );

    boolean existsByBooking_BookingId(Long bookingId);
}