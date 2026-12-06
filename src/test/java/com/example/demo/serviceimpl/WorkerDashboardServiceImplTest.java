package com.example.demo.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.entity.AccountStatus;
import com.example.demo.entity.User;
import com.example.demo.entity.WorkerProfile;
import com.example.demo.entity.Role;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.InspectionRepository;
import com.example.demo.repository.JobRepository;
import com.example.demo.repository.QuotationRepository;
import com.example.demo.repository.ReviewRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WorkerProfileRepository;

class WorkerDashboardServiceImplTest {

    private UserRepository users;
    private WorkerProfileRepository workers;
    private BookingRepository bookings;
    private InspectionRepository inspections;
    private QuotationRepository quotations;
    private JobRepository jobs;
    private ReviewRepository reviews;
    private WorkerDashboardServiceImpl service;

    @BeforeEach
    void setUp() {
        users = mock(UserRepository.class);
        workers = mock(WorkerProfileRepository.class);
        bookings = mock(BookingRepository.class);
        inspections = mock(InspectionRepository.class);
        quotations = mock(QuotationRepository.class);
        jobs = mock(JobRepository.class);
        reviews = mock(ReviewRepository.class);
        service = new WorkerDashboardServiceImpl(
                users, workers, bookings, inspections, quotations, jobs, reviews);
    }

    @Test
    void returnsWorkerScopedOperationalMetrics() {
        User user = new User();
        user.setUserId(17L);
        user.setRole(Role.WORKER);
        user.setAccountStatus(AccountStatus.ACTIVE);
        WorkerProfile worker = new WorkerProfile();
        worker.setWorkerProfileId(23L);
        when(users.findByEmail("worker@example.test"))
                .thenReturn(Optional.of(user));
        when(workers.findByUserUserId(17L)).thenReturn(Optional.of(worker));
        when(bookings.countByWorkerProfile_WorkerProfileIdAndBookingStatus(
                23L, com.example.demo.entity.BookingStatus.REQUESTED))
                .thenReturn(2L);
        when(bookings
                .countByWorkerProfile_WorkerProfileIdAndBookingStatusAndAppointmentStartDateTimeAfter(
                        org.mockito.ArgumentMatchers.eq(23L),
                        org.mockito.ArgumentMatchers.any(),
                        org.mockito.ArgumentMatchers.any()))
                .thenReturn(8L);
        when(inspections
                .countByBooking_WorkerProfile_WorkerProfileIdAndInspectionStatusIn(
                        org.mockito.ArgumentMatchers.eq(23L),
                        org.mockito.ArgumentMatchers.anyCollection()))
                .thenReturn(3L);
        when(quotations
                .countByInspection_Booking_WorkerProfile_WorkerProfileIdAndQuotationStatusIn(
                        org.mockito.ArgumentMatchers.eq(23L),
                        org.mockito.ArgumentMatchers.anyCollection()))
                .thenReturn(4L);
        when(jobs
                .countByQuotation_Inspection_Booking_WorkerProfile_WorkerProfileIdAndJobStatusIn(
                        org.mockito.ArgumentMatchers.eq(23L),
                        org.mockito.ArgumentMatchers.anyCollection()))
                .thenReturn(5L, 6L);
        when(reviews.countByWorkerProfile_WorkerProfileId(23L))
                .thenReturn(7L);
        when(reviews.averageRatingByWorkerProfileId(23L)).thenReturn(4.5);

        var stats = service.getStatistics("worker@example.test");

        assertEquals(2, stats.bookingRequests());
        assertEquals(8, stats.upcomingAppointments());
        assertEquals(3, stats.pendingInspections());
        assertEquals(4, stats.quotationsAwaitingCustomer());
        assertEquals(5, stats.activeJobs());
        assertEquals(6, stats.completedJobs());
        assertEquals(7, stats.reviewCount());
        assertEquals(4.5, stats.averageRating());
    }

    @Test
    void rejectsNonActiveOrNonWorkerAccountBeforeLoadingWorkerData() {
        User user = new User();
        user.setRole(Role.CUSTOMER);
        user.setAccountStatus(AccountStatus.ACTIVE);
        when(users.findByEmail("customer@example.test"))
                .thenReturn(Optional.of(user));

        assertThrows(ResponseStatusException.class,
                () -> service.getStatistics("customer@example.test"));
        verifyNoInteractions(workers, bookings, inspections, quotations, jobs,
                reviews);
    }
}
