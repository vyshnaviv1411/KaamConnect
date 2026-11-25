
package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.InspectionFeePayment;

@Repository
public interface InspectionFeePaymentRepository
        extends JpaRepository<InspectionFeePayment, Long> {

    Optional<InspectionFeePayment> findByBooking_BookingId(Long bookingId);

    Optional<InspectionFeePayment>
        findByBooking_BookingIdAndBooking_CustomerProfile_ProfileId(
                Long bookingId,
                Long customerProfileId);

    Optional<InspectionFeePayment>
        findByBooking_BookingIdAndBooking_WorkerProfile_WorkerProfileId(
                Long bookingId,
                Long workerProfileId);
}
