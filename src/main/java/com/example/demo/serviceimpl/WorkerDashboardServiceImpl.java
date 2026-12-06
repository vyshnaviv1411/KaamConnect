package com.example.demo.serviceimpl;

import java.util.Set;
import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.WorkerDashboardStats;
import com.example.demo.entity.AccountStatus;
import com.example.demo.entity.BookingStatus;
import com.example.demo.entity.InspectionStatus;
import com.example.demo.entity.JobStatus;
import com.example.demo.entity.QuotationStatus;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.entity.WorkerProfile;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.InspectionRepository;
import com.example.demo.repository.JobRepository;
import com.example.demo.repository.QuotationRepository;
import com.example.demo.repository.ReviewRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WorkerProfileRepository;
import com.example.demo.service.WorkerDashboardService;

@Service
public class WorkerDashboardServiceImpl implements WorkerDashboardService {

    private final UserRepository userRepository;
    private final WorkerProfileRepository workerProfileRepository;
    private final BookingRepository bookingRepository;
    private final InspectionRepository inspectionRepository;
    private final QuotationRepository quotationRepository;
    private final JobRepository jobRepository;
    private final ReviewRepository reviewRepository;

    public WorkerDashboardServiceImpl(
            UserRepository userRepository,
            WorkerProfileRepository workerProfileRepository,
            BookingRepository bookingRepository,
            InspectionRepository inspectionRepository,
            QuotationRepository quotationRepository,
            JobRepository jobRepository,
            ReviewRepository reviewRepository) {
        this.userRepository = userRepository;
        this.workerProfileRepository = workerProfileRepository;
        this.bookingRepository = bookingRepository;
        this.inspectionRepository = inspectionRepository;
        this.quotationRepository = quotationRepository;
        this.jobRepository = jobRepository;
        this.reviewRepository = reviewRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public WorkerDashboardStats getStatistics(String workerEmail) {
        User user = userRepository.findByEmail(workerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Worker account not found"));
        if (user.getRole() != Role.WORKER
                || user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Active worker account required");
        }

        WorkerProfile worker = workerProfileRepository
                .findByUserUserId(user.getUserId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Worker profile not found"));
        Long workerProfileId = worker.getWorkerProfileId();

        long bookingRequests =
                bookingRepository.countByWorkerProfile_WorkerProfileIdAndBookingStatus(
                        workerProfileId, BookingStatus.REQUESTED);
        long upcomingAppointments = bookingRepository
                .countByWorkerProfile_WorkerProfileIdAndBookingStatusAndAppointmentStartDateTimeAfter(
                        workerProfileId, BookingStatus.ACCEPTED,
                        LocalDateTime.now());
        long pendingInspections = inspectionRepository
                .countByBooking_WorkerProfile_WorkerProfileIdAndInspectionStatusIn(
                        workerProfileId,
                        Set.of(InspectionStatus.SCHEDULED,
                                InspectionStatus.IN_PROGRESS));
        long quotationsAwaitingCustomer = quotationRepository
                .countByInspection_Booking_WorkerProfile_WorkerProfileIdAndQuotationStatusIn(
                        workerProfileId, Set.of(QuotationStatus.SUBMITTED));
        long activeJobs = jobRepository
                .countByQuotation_Inspection_Booking_WorkerProfile_WorkerProfileIdAndJobStatusIn(
                        workerProfileId,
                        Set.of(JobStatus.NOT_STARTED,
                                JobStatus.IN_PROGRESS,
                                JobStatus.COMPLETION_PENDING));
        long completedJobs = jobRepository
                .countByQuotation_Inspection_Booking_WorkerProfile_WorkerProfileIdAndJobStatusIn(
                        workerProfileId, Set.of(JobStatus.COMPLETED));
        long reviewCount =
                reviewRepository.countByWorkerProfile_WorkerProfileId(
                        workerProfileId);
        Double averageRating =
                reviewRepository.averageRatingByWorkerProfileId(workerProfileId);

        return new WorkerDashboardStats(
                bookingRequests,
                upcomingAppointments,
                pendingInspections,
                quotationsAwaitingCustomer,
                activeJobs,
                completedJobs,
                reviewCount,
                averageRating);
    }
}
