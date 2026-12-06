package com.example.demo.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.OfflinePaymentConfirmationRequest;
import com.example.demo.dto.VerifyJobOtpRequest;
import com.example.demo.entity.AccountStatus;
import com.example.demo.entity.Booking;
import com.example.demo.entity.IdentityVerificationStatus;
import com.example.demo.entity.Inspection;
import com.example.demo.entity.Job;
import com.example.demo.entity.JobStatus;
import com.example.demo.entity.OfflinePaymentMethod;
import com.example.demo.entity.Quotation;
import com.example.demo.entity.Role;
import com.example.demo.entity.SkillVerificationStatus;
import com.example.demo.entity.User;
import com.example.demo.entity.WorkerProfile;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.CustomerProfileRepository;
import com.example.demo.repository.InspectionFeePaymentRepository;
import com.example.demo.repository.InspectionRepository;
import com.example.demo.repository.JobCompletionOtpRepository;
import com.example.demo.repository.JobProgressRepository;
import com.example.demo.repository.JobRepository;
import com.example.demo.repository.QuotationRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WorkerProfileRepository;
import com.example.demo.service.NotificationEventPublisher;

@ExtendWith(MockitoExtension.class)
class JobServiceImplTest {

    private static final Long WORKER_ID = 24L;
    private static final Long WORKER_PROFILE_ID = 44L;
    private static final Long JOB_ID = 72L;

    @Mock
    private JobRepository jobRepository;
    @Mock
    private QuotationRepository quotationRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private WorkerProfileRepository workerProfileRepository;
    @Mock
    private CustomerProfileRepository customerProfileRepository;
    @Mock
    private JobCompletionOtpRepository otpRepository;
    @Mock
    private JobProgressRepository jobProgressRepository;
    @Mock
    private InspectionFeePaymentRepository inspectionFeePaymentRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private InspectionRepository inspectionRepository;
    @Mock
    private NotificationEventPublisher notificationEvents;

    private JobServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new JobServiceImpl(
                jobRepository,
                quotationRepository,
                userRepository,
                workerProfileRepository,
                customerProfileRepository,
                otpRepository,
                jobProgressRepository,
                inspectionFeePaymentRepository,
                bookingRepository,
                inspectionRepository,
                notificationEvents);

        User user = new User();
        user.setUserId(WORKER_ID);
        user.setRole(Role.WORKER);
        user.setAccountStatus(AccountStatus.ACTIVE);

        WorkerProfile worker = new WorkerProfile();
        worker.setWorkerProfileId(WORKER_PROFILE_ID);
        worker.setIdentityVerificationStatus(
                IdentityVerificationStatus.VERIFIED);
        worker.setSkillVerificationStatus(
                SkillVerificationStatus.VERIFIED);

        when(userRepository.findById(WORKER_ID))
                .thenReturn(Optional.of(user));
        when(workerProfileRepository.findByUserUserId(WORKER_ID))
                .thenReturn(Optional.of(worker));
    }

    @Test
    void workerCannotStartAJobOutsideNotStartedState() {
        Job job = org.mockito.Mockito.mock(Job.class);
        when(job.getJobStatus()).thenReturn(JobStatus.IN_PROGRESS);
        when(jobRepository
                .findByJobIdAndQuotation_Inspection_Booking_WorkerProfile_WorkerProfileId(
                        JOB_ID, WORKER_PROFILE_ID))
                .thenReturn(Optional.of(job));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.startJob(WORKER_ID, JOB_ID));

        assertEquals(409, exception.getStatusCode().value());
        verify(jobRepository, never()).save(any(Job.class));
    }

    @Test
    void activeUnverifiedWorkerCanReadTheirOwnJobList() {
        User user = new User();
        user.setUserId(WORKER_ID);
        user.setRole(Role.WORKER);
        user.setAccountStatus(AccountStatus.ACTIVE);
        WorkerProfile worker = new WorkerProfile();
        worker.setWorkerProfileId(WORKER_PROFILE_ID);
        worker.setIdentityVerificationStatus(
                IdentityVerificationStatus.PENDING);
        worker.setSkillVerificationStatus(SkillVerificationStatus.PENDING);
        when(userRepository.findById(WORKER_ID))
                .thenReturn(Optional.of(user));
        when(workerProfileRepository.findByUserUserId(WORKER_ID))
                .thenReturn(Optional.of(worker));
        when(jobRepository
                .findByQuotation_Inspection_Booking_WorkerProfile_WorkerProfileIdOrderByCreatedAtDesc(
                        WORKER_PROFILE_ID))
                .thenReturn(List.of());

        assertEquals(List.of(), service.getWorkerJobs(WORKER_ID));
    }

    @Test
    void unverifiedWorkerStillCannotStartAJob() {
        User user = new User();
        user.setUserId(WORKER_ID);
        user.setRole(Role.WORKER);
        user.setAccountStatus(AccountStatus.ACTIVE);
        WorkerProfile worker = new WorkerProfile();
        worker.setWorkerProfileId(WORKER_PROFILE_ID);
        worker.setIdentityVerificationStatus(
                IdentityVerificationStatus.PENDING);
        worker.setSkillVerificationStatus(SkillVerificationStatus.PENDING);
        when(userRepository.findById(WORKER_ID))
                .thenReturn(Optional.of(user));
        when(workerProfileRepository.findByUserUserId(WORKER_ID))
                .thenReturn(Optional.of(worker));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.startJob(WORKER_ID, JOB_ID));

        assertEquals(403, exception.getStatusCode().value());
    }

    @Test
    void workerPaymentMustMatchBackendRepairAndInspectionTotal() {
        Job job = org.mockito.Mockito.mock(Job.class);
        Quotation quotation = org.mockito.Mockito.mock(Quotation.class);
        Inspection inspection = org.mockito.Mockito.mock(Inspection.class);
        Booking booking = org.mockito.Mockito.mock(Booking.class);

        when(jobRepository
                .findByJobIdAndQuotation_Inspection_Booking_WorkerProfile_WorkerProfileId(
                        JOB_ID, WORKER_PROFILE_ID))
                .thenReturn(Optional.of(job));
        when(job.getJobStatus()).thenReturn(JobStatus.COMPLETION_PENDING);
        when(job.getCustomerWorkAccepted()).thenReturn(true);
        when(job.getQuotation()).thenReturn(quotation);
        when(quotation.getInspection()).thenReturn(inspection);
        when(inspection.getBooking()).thenReturn(booking);
        when(quotation.getTotalAmount()).thenReturn(
                new BigDecimal("350.00"));
        when(booking.getInspectionFeeAccepted()).thenReturn(true);
        when(booking.getInspectionFee()).thenReturn(
                new BigDecimal("50.00"));

        OfflinePaymentConfirmationRequest request =
                new OfflinePaymentConfirmationRequest();
        request.setPaymentMethod(OfflinePaymentMethod.UPI);
        request.setAmount(new BigDecimal("399.99"));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.confirmWorkerPayment(
                        WORKER_ID, JOB_ID, request));

        assertEquals(409, exception.getStatusCode().value());
        verify(jobRepository, never()).save(any(Job.class));
    }

    @Test
    void otpVerificationRequiresCustomerAcceptanceAndBothPaymentConfirmations() {
        Job job = org.mockito.Mockito.mock(Job.class);
        when(jobRepository
                .findByJobIdAndQuotation_Inspection_Booking_WorkerProfile_WorkerProfileId(
                        JOB_ID, WORKER_PROFILE_ID))
                .thenReturn(Optional.of(job));
        when(job.getJobStatus()).thenReturn(JobStatus.COMPLETION_PENDING);
        when(job.getCustomerWorkAccepted()).thenReturn(true);
        when(job.getCustomerPaymentConfirmed()).thenReturn(true);
        when(job.getWorkerPaymentConfirmed()).thenReturn(false);

        VerifyJobOtpRequest request = new VerifyJobOtpRequest();
        request.setOtp("123456");

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.verifyCompletionOtp(
                        WORKER_ID, JOB_ID, request));

        assertEquals(409, exception.getStatusCode().value());
        verify(otpRepository, never()).findByJob_JobId(JOB_ID);
    }
}
