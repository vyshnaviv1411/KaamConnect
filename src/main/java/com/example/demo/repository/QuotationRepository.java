package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Quotation;

@Repository
public interface QuotationRepository extends JpaRepository<Quotation, Long> {

    Optional<Quotation> findTopByInspection_InspectionIdOrderByRevisionNumberDesc(
            Long inspectionId
    );

    Optional<Quotation> findByQuotationIdAndInspection_InspectionId(
            Long quotationId,
            Long inspectionId
    );

    Optional<Quotation> findByQuotationIdAndInspection_Booking_WorkerProfile_WorkerProfileId(
            Long quotationId,
            Long workerProfileId
    );

    Optional<Quotation> findByQuotationIdAndInspection_Booking_CustomerProfile_ProfileId(
            Long quotationId,
            Long customerProfileId
    );

    boolean existsByInspection_InspectionIdAndRevisionNumber(
            Long inspectionId,
            Integer revisionNumber
    );
}