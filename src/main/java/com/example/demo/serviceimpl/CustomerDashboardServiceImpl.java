package com.example.demo.serviceimpl;

import java.time.LocalDateTime;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.CustomerDashboardStats;
import com.example.demo.entity.AccountStatus;
import com.example.demo.entity.BookingStatus;
import com.example.demo.entity.JobStatus;
import com.example.demo.entity.OpportunityStatus;
import com.example.demo.entity.QuotationStatus;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.entity.CustomerProfile;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.CustomerProfileRepository;
import com.example.demo.repository.InspectionRepository;
import com.example.demo.repository.JobRepository;
import com.example.demo.repository.OpportunityRepository;
import com.example.demo.repository.QuotationRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.CustomerDashboardService;

@Service
public class CustomerDashboardServiceImpl implements CustomerDashboardService {

    private final UserRepository userRepository;
    private final CustomerProfileRepository customerProfileRepository;
    private final BookingRepository bookingRepository;
    private final InspectionRepository inspectionRepository;
    private final QuotationRepository quotationRepository;
    private final JobRepository jobRepository;
    private final OpportunityRepository opportunityRepository;

    public CustomerDashboardServiceImpl(
            UserRepository userRepository,
            CustomerProfileRepository customerProfileRepository,
            BookingRepository bookingRepository,
            InspectionRepository inspectionRepository,
            QuotationRepository quotationRepository,
            JobRepository jobRepository,
            OpportunityRepository opportunityRepository) {
        this.userRepository = userRepository;
        this.customerProfileRepository = customerProfileRepository;
        this.bookingRepository = bookingRepository;
        this.inspectionRepository = inspectionRepository;
        this.quotationRepository = quotationRepository;
        this.jobRepository = jobRepository;
        this.opportunityRepository = opportunityRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerDashboardStats getStatistics(String customerEmail) {
        User user = userRepository.findByEmail(customerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Customer account not found"));
        if (user.getRole() != Role.CUSTOMER
                || user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Active customer account required");
        }

        CustomerProfile customer = customerProfileRepository
                .findByUserUserId(user.getUserId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Customer profile not found"));
        Long customerProfileId = customer.getProfileId();

        long totalBookings =
                bookingRepository.countByCustomerProfile_ProfileId(
                        customerProfileId);
        long pendingBookings =
                bookingRepository.countByCustomerProfile_ProfileIdAndBookingStatus(
                        customerProfileId, BookingStatus.REQUESTED);
        long upcomingBookings = bookingRepository
                .countByCustomerProfile_ProfileIdAndBookingStatusAndAppointmentStartDateTimeAfter(
                        customerProfileId, BookingStatus.ACCEPTED,
                        LocalDateTime.now());
        long completedBookings =
                bookingRepository.countByCustomerProfile_ProfileIdAndBookingStatus(
                        customerProfileId, BookingStatus.COMPLETED);
        long inspections =
                inspectionRepository.countByBooking_CustomerProfile_ProfileId(
                        customerProfileId);
        long quotationsAwaitingDecision = quotationRepository
                .countByInspection_Booking_CustomerProfile_ProfileIdAndQuotationStatusIn(
                        customerProfileId, Set.of(QuotationStatus.SUBMITTED));
        long activeJobs = jobRepository
                .countByQuotation_Inspection_Booking_CustomerProfile_ProfileIdAndJobStatusIn(
                        customerProfileId,
                        Set.of(JobStatus.NOT_STARTED, JobStatus.IN_PROGRESS,
                                JobStatus.COMPLETION_PENDING));
        long completedJobs = jobRepository
                .countByQuotation_Inspection_Booking_CustomerProfile_ProfileIdAndJobStatusIn(
                        customerProfileId, Set.of(JobStatus.COMPLETED));
        long openPostedJobs =
                opportunityRepository.countByCustomerProfile_ProfileIdAndStatus(
                        customerProfileId, OpportunityStatus.OPEN);

        return new CustomerDashboardStats(
                totalBookings, pendingBookings, upcomingBookings,
                completedBookings, inspections, quotationsAwaitingDecision,
                activeJobs, completedJobs, openPostedJobs);
    }
}
