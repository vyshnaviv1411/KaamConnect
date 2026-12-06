
package com.example.demo.repository;

import java.util.List;
import java.util.Optional;
import java.util.Collection;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Quotation;
import com.example.demo.entity.QuotationStatus;

@Repository
public interface QuotationRepository
        extends JpaRepository<Quotation, Long> {

    long countByQuotationStatusIn(Collection<QuotationStatus> statuses);

    long countByInspection_Booking_WorkerProfile_WorkerProfileIdAndQuotationStatusIn(
            Long workerProfileId,
            Collection<QuotationStatus> statuses);

    long countByInspection_Booking_CustomerProfile_ProfileIdAndQuotationStatusIn(
            Long customerProfileId,
            Collection<QuotationStatus> statuses);

    Optional<Quotation> findTopByInspection_InspectionIdOrderByRevisionNumberDesc(
            Long inspectionId);

    Optional<Quotation> findByQuotationIdAndInspection_InspectionId(
            Long quotationId,
            Long inspectionId);

    Optional<Quotation> findByQuotationIdAndInspection_Booking_WorkerProfile_WorkerProfileId(
            Long quotationId,
            Long workerProfileId);

    Optional<Quotation> findByQuotationIdAndInspection_Booking_CustomerProfile_ProfileId(
            Long quotationId,
            Long customerProfileId);

    boolean existsByInspection_InspectionIdAndRevisionNumber(
            Long inspectionId,
            Integer revisionNumber);

    List<Quotation> findByInspection_InspectionIdOrderByRevisionNumberDesc(
            Long inspectionId);

    List<Quotation> findByInspection_Booking_CustomerProfile_ProfileIdOrderByCreatedAtDesc(
            Long customerProfileId);

    List<Quotation> findByInspection_Booking_WorkerProfile_WorkerProfileIdOrderByCreatedAtDesc(
            Long workerProfileId);
}
