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
import com.example.demo.entity.CustomerProfile;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.CustomerProfileRepository;
import com.example.demo.repository.InspectionRepository;
import com.example.demo.repository.JobRepository;
import com.example.demo.repository.OpportunityRepository;
import com.example.demo.repository.QuotationRepository;
import com.example.demo.repository.UserRepository;

class CustomerDashboardServiceImplTest {

    private UserRepository users;
    private CustomerProfileRepository customers;
    private BookingRepository bookings;
    private InspectionRepository inspections;
    private QuotationRepository quotations;
    private JobRepository jobs;
    private OpportunityRepository opportunities;
    private CustomerDashboardServiceImpl service;

    @BeforeEach
    void setUp() {
        users = mock(UserRepository.class);
        customers = mock(CustomerProfileRepository.class);
        bookings = mock(BookingRepository.class);
        inspections = mock(InspectionRepository.class);
        quotations = mock(QuotationRepository.class);
        jobs = mock(JobRepository.class);
        opportunities = mock(OpportunityRepository.class);
        service = new CustomerDashboardServiceImpl(
                users, customers, bookings, inspections, quotations, jobs,
                opportunities);
    }

    @Test
    void returnsCustomerScopedDashboardCounts() {
        User user = new User();
        user.setUserId(4L);
        user.setRole(Role.CUSTOMER);
        user.setAccountStatus(AccountStatus.ACTIVE);
        CustomerProfile customer = new CustomerProfile();
        customer.setProfileId(9L);
        when(users.findByEmail("customer@example.test"))
                .thenReturn(Optional.of(user));
        when(customers.findByUserUserId(4L)).thenReturn(Optional.of(customer));
        when(bookings.countByCustomerProfile_ProfileId(9L)).thenReturn(12L);
        when(bookings.countByCustomerProfile_ProfileIdAndBookingStatus(
                org.mockito.ArgumentMatchers.eq(9L),
                org.mockito.ArgumentMatchers.any()))
                .thenReturn(2L, 3L);
        when(bookings
                .countByCustomerProfile_ProfileIdAndBookingStatusAndAppointmentStartDateTimeAfter(
                        org.mockito.ArgumentMatchers.eq(9L),
                        org.mockito.ArgumentMatchers.any(),
                        org.mockito.ArgumentMatchers.any()))
                .thenReturn(4L);
        when(inspections.countByBooking_CustomerProfile_ProfileId(9L))
                .thenReturn(5L);
        when(quotations
                .countByInspection_Booking_CustomerProfile_ProfileIdAndQuotationStatusIn(
                        org.mockito.ArgumentMatchers.eq(9L),
                        org.mockito.ArgumentMatchers.anyCollection()))
                .thenReturn(6L);
        when(jobs
                .countByQuotation_Inspection_Booking_CustomerProfile_ProfileIdAndJobStatusIn(
                        org.mockito.ArgumentMatchers.eq(9L),
                        org.mockito.ArgumentMatchers.anyCollection()))
                .thenReturn(7L, 8L);
        when(opportunities.countByCustomerProfile_ProfileIdAndStatus(
                org.mockito.ArgumentMatchers.eq(9L),
                org.mockito.ArgumentMatchers.any())).thenReturn(1L);

        var stats = service.getStatistics("customer@example.test");

        assertEquals(12, stats.totalBookings());
        assertEquals(2, stats.pendingBookings());
        assertEquals(4, stats.upcomingBookings());
        assertEquals(3, stats.completedBookings());
        assertEquals(5, stats.inspections());
        assertEquals(6, stats.quotationsAwaitingDecision());
        assertEquals(7, stats.activeJobs());
        assertEquals(8, stats.completedJobs());
        assertEquals(1, stats.openPostedJobs());
    }

    @Test
    void rejectsNonCustomerAccountBeforeLoadingProfileOrStatistics() {
        User user = new User();
        user.setRole(Role.WORKER);
        user.setAccountStatus(AccountStatus.ACTIVE);
        when(users.findByEmail("worker@example.test"))
                .thenReturn(Optional.of(user));

        assertThrows(ResponseStatusException.class,
                () -> service.getStatistics("worker@example.test"));
        verifyNoInteractions(customers, bookings, inspections, quotations,
                jobs, opportunities);
    }
}
