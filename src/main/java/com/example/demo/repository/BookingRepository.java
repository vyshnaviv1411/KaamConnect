
package com.example.demo.repository;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
import java.util.Collection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Booking;
import com.example.demo.entity.BookingStatus;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Find booking by ID and customer ownership
    Optional<Booking> findByBookingIdAndCustomerProfile_ProfileId(
            Long bookingId,
            Long customerProfileId
    );

    // Find booking by ID and worker ownership
    Optional<Booking> findByBookingIdAndWorkerProfile_WorkerProfileId(
            Long bookingId,
            Long workerProfileId
    );

    // Get all bookings belonging to a customer
    Page<Booking> findByCustomerProfile_ProfileIdOrderByCreatedAtDesc(
            Long customerProfileId,
            Pageable pageable
    );

    // Get all bookings assigned to a worker
    Page<Booking> findByWorkerProfile_WorkerProfileIdOrderByCreatedAtDesc(
            Long workerProfileId,
            Pageable pageable
    );

    // Find customer bookings by status
    List<Booking> findByCustomerProfile_ProfileIdAndBookingStatus(
            Long customerProfileId,
            BookingStatus bookingStatus
    );

    // Find worker bookings by status
    List<Booking> findByWorkerProfile_WorkerProfileIdAndBookingStatus(
            Long workerProfileId,
            BookingStatus bookingStatus
    );

    // Find all bookings by status
    Page<Booking> findByBookingStatus(
            BookingStatus bookingStatus,
            Pageable pageable
    );

    // Check whether a booking exists
    boolean existsByBookingId(Long bookingId);
    
    boolean existsByWorkerProfile_WorkerProfileIdAndBookingStatusInAndAppointmentStartDateTimeLessThanAndAppointmentEndDateTimeGreaterThan(
            Long workerProfileId,
            Collection<BookingStatus> bookingStatuses,
            LocalDateTime requestedEnd,
            LocalDateTime requestedStart
    );
    
    Page<Booking> findByWorkerProfile_WorkerProfileIdAndBookingStatusOrderByCreatedAtDesc(
            Long workerProfileId,
            BookingStatus bookingStatus,
            Pageable pageable
    );

    boolean existsByWorkerProfile_WorkerProfileIdAndBookingStatusInAndAppointmentStartDateTimeLessThanAndAppointmentEndDateTimeGreaterThanAndBookingIdNot(
            Long workerProfileId,
            Collection<BookingStatus> bookingStatuses,
            LocalDateTime requestedEnd,
            LocalDateTime requestedStart,
            Long excludedBookingId
    );
    

List<Booking> findByBookingStatusAndAppointmentStartDateTimeLessThanEqual(
        BookingStatus bookingStatus,
        LocalDateTime appointmentStartDateTime
);

}
