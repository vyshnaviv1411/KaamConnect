
package com.example.demo.repository;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
import java.util.Collection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Booking;
import com.example.demo.entity.BookingStatus;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByOpportunity_OpportunityId(Long opportunityId);

    boolean existsByOpportunity_OpportunityId(Long opportunityId);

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

    @Query(value = """
            select count(*)
            from inspections
            where booking_id = :bookingId
            """, nativeQuery = true)
    long countInspectionsForBooking(@Param("bookingId") Long bookingId);

    @Query(value = """
            select case
                when exists (
                    select 1 from jobs j
                    join quotations q on q.quotation_id = j.quotation_id
                    join inspections i on i.inspection_id = q.inspection_id
                    where i.booking_id = :bookingId and j.job_status = 'COMPLETED'
                ) then 'COMPLETED'
                when exists (
                    select 1 from jobs j
                    join quotations q on q.quotation_id = j.quotation_id
                    join inspections i on i.inspection_id = q.inspection_id
                    where i.booking_id = :bookingId and j.job_status = 'CANCELLED'
                ) then 'REPAIR_CANCELLED'
                when exists (
                    select 1 from jobs j
                    join quotations q on q.quotation_id = j.quotation_id
                    join inspections i on i.inspection_id = q.inspection_id
                    where i.booking_id = :bookingId and j.job_status = 'COMPLETION_PENDING'
                ) then 'COMPLETION_PENDING'
                when exists (
                    select 1 from jobs j
                    join quotations q on q.quotation_id = j.quotation_id
                    join inspections i on i.inspection_id = q.inspection_id
                    where i.booking_id = :bookingId and j.job_status = 'IN_PROGRESS'
                ) then 'IN_PROGRESS'
                when exists (
                    select 1 from jobs j
                    join quotations q on q.quotation_id = j.quotation_id
                    join inspections i on i.inspection_id = q.inspection_id
                    where i.booking_id = :bookingId and j.job_status = 'NOT_STARTED'
                ) then 'JOB_NOT_STARTED'
                when exists (
                    select 1 from quotations q
                    join inspections i on i.inspection_id = q.inspection_id
                    where i.booking_id = :bookingId
                      and q.revision_number = (
                          select max(q2.revision_number)
                          from quotations q2
                          where q2.inspection_id = q.inspection_id
                      )
                      and q.quotation_status = 'APPROVED'
                ) then 'REPAIR_PENDING'
                when exists (
                    select 1 from quotations q
                    join inspections i on i.inspection_id = q.inspection_id
                    where i.booking_id = :bookingId
                      and q.revision_number = (
                          select max(q2.revision_number)
                          from quotations q2
                          where q2.inspection_id = q.inspection_id
                      )
                      and q.quotation_status = 'REJECTED'
                ) then 'QUOTATION_REJECTED'
                when exists (
                    select 1 from quotations q
                    join inspections i on i.inspection_id = q.inspection_id
                    where i.booking_id = :bookingId
                      and q.revision_number = (
                          select max(q2.revision_number)
                          from quotations q2
                          where q2.inspection_id = q.inspection_id
                      )
                      and q.quotation_status = 'EXPIRED'
                ) then 'QUOTATION_EXPIRED'
                when exists (
                    select 1 from inspections i
                    where i.booking_id = :bookingId and i.inspection_status = 'IN_PROGRESS'
                ) then 'INSPECTION_IN_PROGRESS'
                when exists (
                    select 1 from inspections i
                    where i.booking_id = :bookingId and i.inspection_status = 'COMPLETED'
                ) then 'INSPECTION_COMPLETED'
                when exists (
                    select 1 from inspections i
                    where i.booking_id = :bookingId and i.inspection_status = 'SCHEDULED'
                ) then 'INSPECTION_SCHEDULED'
                when exists (
                    select 1 from inspections i
                    where i.booking_id = :bookingId and i.inspection_status = 'CANCELLED'
                ) then 'INSPECTION_CANCELLED'
                else (select booking_status from bookings where booking_id = :bookingId)
            end
            """, nativeQuery = true)
    String findEffectiveServiceStatus(@Param("bookingId") Long bookingId);

    @Query(value = """
            select
                (select count(*)
                 from jobs j
                 join quotations q on q.quotation_id = j.quotation_id
                 join inspections i on i.inspection_id = q.inspection_id
                 where i.booking_id = :bookingId
                   and j.job_status in ('COMPLETED', 'CANCELLED'))
                + (select count(*)
                   from inspections i
                   where i.booking_id = :bookingId
                     and i.inspection_status = 'CANCELLED')
                + (select count(*)
                   from quotations q
                   join inspections i on i.inspection_id = q.inspection_id
                   where i.booking_id = :bookingId
                     and q.revision_number = (
                         select max(q2.revision_number)
                         from quotations q2
                         where q2.inspection_id = q.inspection_id
                     )
                     and q.quotation_status in ('REJECTED', 'EXPIRED'))
            """, nativeQuery = true)
    long countTerminalContactStagesForBooking(
            @Param("bookingId") Long bookingId);

    @Query(value = """
            select count(*)
            from jobs j
            join quotations q on q.quotation_id = j.quotation_id
            join inspections i on i.inspection_id = q.inspection_id
            join bookings b on b.booking_id = i.booking_id
            where b.worker_profile_id = :workerProfileId
              and j.job_status = 'COMPLETED'
            """, nativeQuery = true)
    long countCompletedJobsForWorker(
            @Param("workerProfileId") Long workerProfileId);

    long countByBookingStatus(com.example.demo.entity.BookingStatus bookingStatus);

    long countByWorkerProfile_WorkerProfileIdAndBookingStatus(
            Long workerProfileId,
            BookingStatus bookingStatus);

    long countByCustomerProfile_ProfileId(Long customerProfileId);

    long countByCustomerProfile_ProfileIdAndBookingStatus(
            Long customerProfileId,
            BookingStatus bookingStatus);

    long countByCustomerProfile_ProfileIdAndBookingStatusAndAppointmentStartDateTimeAfter(
            Long customerProfileId,
            BookingStatus bookingStatus,
            LocalDateTime appointmentStartDateTime);

    long countByWorkerProfile_WorkerProfileIdAndBookingStatusAndAppointmentStartDateTimeAfter(
            Long workerProfileId,
            BookingStatus bookingStatus,
            LocalDateTime appointmentStartDateTime);
    
    boolean existsByWorkerProfile_WorkerProfileIdAndBookingStatusInAndAppointmentStartDateTimeLessThanAndAppointmentEndDateTimeGreaterThan(
            Long workerProfileId,
            Collection<BookingStatus> bookingStatuses,
            LocalDateTime requestedEnd,
            LocalDateTime requestedStart
    );

    List<Booking>
    findByWorkerProfile_WorkerProfileIdAndBookingStatusInAndAppointmentStartDateTimeLessThanAndAppointmentEndDateTimeGreaterThan(
            Long workerProfileId,
            Collection<BookingStatus> bookingStatuses,
            LocalDateTime requestedEnd,
            LocalDateTime requestedStart
    );

    @Query(value = """
            select * from bookings
            where worker_profile_id = :workerProfileId
              and booking_status in (:bookingStatuses)
              and appointment_start < :requestedEnd
              and appointment_end > :requestedStart
            for update
            """, nativeQuery = true)
    List<Booking> findOverlappingBookingsForUpdate(
            @Param("workerProfileId") Long workerProfileId,
            @Param("bookingStatuses") Collection<BookingStatus> bookingStatuses,
            @Param("requestedEnd") LocalDateTime requestedEnd,
            @Param("requestedStart") LocalDateTime requestedStart);
    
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
