package com.example.demo.serviceimpl;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.InspectionRepository;
import com.example.demo.dto.InspectionFeePaymentResponse;
import com.example.demo.entity.InspectionFeePayment;
import com.example.demo.entity.InspectionFeePaymentStatus;
import com.example.demo.repository.InspectionFeePaymentRepository;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.GenerateJobOtpResponse;
import com.example.demo.dto.JobProgressResponse;
import com.example.demo.dto.JobResponse;
import com.example.demo.dto.VerifyJobOtpRequest;
import com.example.demo.dto.VerifyJobOtpResponse;

import com.example.demo.entity.AccountStatus;
import com.example.demo.entity.Booking;
import com.example.demo.entity.CustomerProfile;
import com.example.demo.entity.IdentityVerificationStatus;
import com.example.demo.entity.Inspection;
import com.example.demo.entity.Job;
import com.example.demo.entity.JobCompletionOtp;
import com.example.demo.entity.JobProgressUpdate;
import com.example.demo.entity.JobStatus;
import com.example.demo.entity.Quotation;
import com.example.demo.entity.QuotationStatus;
import com.example.demo.entity.Role;
import com.example.demo.entity.SkillVerificationStatus;
import com.example.demo.entity.User;
import com.example.demo.entity.WorkerProfile;

import com.example.demo.repository.CustomerProfileRepository;
import com.example.demo.repository.JobCompletionOtpRepository;
import com.example.demo.repository.JobProgressRepository;
import com.example.demo.repository.JobRepository;
import com.example.demo.repository.QuotationRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WorkerProfileRepository;

import com.example.demo.service.JobService;
import java.math.BigDecimal;

import com.example.demo.dto.CustomerWorkDecisionRequest;
import com.example.demo.dto.OfflinePaymentConfirmationRequest;

import com.example.demo.entity.CustomerWorkDecision;
import com.example.demo.entity.OfflinePaymentMethod;
import com.example.demo.entity.NotificationType;
import com.example.demo.service.NotificationEventPublisher;
@Service
@Transactional
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;
    private final QuotationRepository quotationRepository;
    private final UserRepository userRepository;
    private final WorkerProfileRepository workerProfileRepository;
    private final CustomerProfileRepository customerProfileRepository;
    private final JobCompletionOtpRepository otpRepository;
    private final JobProgressRepository jobProgressRepository;
    private final InspectionFeePaymentRepository inspectionFeePaymentRepository;
    private final BCryptPasswordEncoder otpEncoder =
            new BCryptPasswordEncoder();

    private static final SecureRandom SECURE_RANDOM =
            new SecureRandom();
    private final BookingRepository bookingRepository;
    private final InspectionRepository inspectionRepository;
    private final NotificationEventPublisher notificationEvents;
    private static final int OTP_EXPIRY_MINUTES = 10;
    private static final int MAX_OTP_ATTEMPTS = 5;

    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public JobServiceImpl(
            JobRepository jobRepository,
            QuotationRepository quotationRepository,
            UserRepository userRepository,
            WorkerProfileRepository workerProfileRepository,
            CustomerProfileRepository customerProfileRepository,
            JobCompletionOtpRepository otpRepository,
            JobProgressRepository jobProgressRepository,
            InspectionFeePaymentRepository inspectionFeePaymentRepository,
            BookingRepository bookingRepository,
            InspectionRepository inspectionRepository,
            NotificationEventPublisher notificationEvents) {

        this.jobRepository = jobRepository;
        this.quotationRepository = quotationRepository;
        this.userRepository = userRepository;
        this.workerProfileRepository = workerProfileRepository;
        this.customerProfileRepository = customerProfileRepository;
        this.otpRepository = otpRepository;
        this.jobProgressRepository = jobProgressRepository;
        this.inspectionFeePaymentRepository = inspectionFeePaymentRepository;
        this.bookingRepository = bookingRepository;
        this.inspectionRepository = inspectionRepository;
        this.notificationEvents = notificationEvents;
    }

    // =====================================================
    // 1. CREATE JOB FROM APPROVED QUOTATION
    // =====================================================

    @Override
    public JobResponse createJobFromApprovedQuotation(
            Long userId,
            Long quotationId) {

        WorkerProfile worker = getActiveWorker(userId);

        Quotation quotation = quotationRepository
                .findByQuotationIdAndInspection_Booking_WorkerProfile_WorkerProfileId(
                        quotationId,
                        worker.getWorkerProfileId())
                .orElseThrow(() ->
                        notFound("Quotation not found"));

        if (quotation.getQuotationStatus()
                != QuotationStatus.APPROVED) {

            throw conflict(
                    "A job can only be created from an approved quotation");
        }

        if (jobRepository.existsByQuotation_QuotationId(quotationId)) {

            throw conflict(
                    "A job already exists for this quotation");
        }

        Job job = new Job();

        job.setQuotation(quotation);
        job.setJobStatus(JobStatus.NOT_STARTED);

        Job savedJob = jobRepository.saveAndFlush(job);

        saveProgress(
                savedJob,
                userId,
                "WORKER",
                "Job created from approved quotation");

        return convertToResponse(savedJob);
    }

    // =====================================================
    // 2. GET WORKER JOB
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public JobResponse getWorkerJob(
            Long userId,
            Long jobId) {

        WorkerProfile worker = getWorkerForActiveAccount(userId);

        Job job = jobRepository
                .findByJobIdAndQuotation_Inspection_Booking_WorkerProfile_WorkerProfileId(
                        jobId,
                        worker.getWorkerProfileId())
                .orElseThrow(() ->
                        notFound("Job not found"));

        return convertToResponse(job);
    }

    // =====================================================
    // 3. GET CUSTOMER JOB
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public JobResponse getCustomerJob(
            Long userId,
            Long jobId) {

        CustomerProfile customer = getActiveCustomer(userId);

        Job job = jobRepository
                .findByJobIdAndQuotation_Inspection_Booking_CustomerProfile_ProfileId(
                        jobId,
                        customer.getProfileId())
                .orElseThrow(() ->
                        notFound("Job not found"));

        return convertToResponse(job);
    }

    // =====================================================
    // 4. GET ALL WORKER JOBS
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public List<JobResponse> getWorkerJobs(Long userId) {

        WorkerProfile worker = getWorkerForActiveAccount(userId);

        return jobRepository
                .findByQuotation_Inspection_Booking_WorkerProfile_WorkerProfileIdOrderByCreatedAtDesc(
                        worker.getWorkerProfileId())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // =====================================================
    // 5. GET ALL CUSTOMER JOBS
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public List<JobResponse> getCustomerJobs(Long userId) {

        CustomerProfile customer = getActiveCustomer(userId);

        return jobRepository
                .findByQuotation_Inspection_Booking_CustomerProfile_ProfileIdOrderByCreatedAtDesc(
                        customer.getProfileId())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // =====================================================
    // 6. START JOB
    // =====================================================

    @Override
    public JobResponse startJob(
            Long userId,
            Long jobId) {

        WorkerProfile worker = getActiveWorker(userId);

        Job job = jobRepository
                .findByJobIdAndQuotation_Inspection_Booking_WorkerProfile_WorkerProfileId(
                        jobId,
                        worker.getWorkerProfileId())
                .orElseThrow(() ->
                        notFound("Job not found"));

        if (job.getJobStatus() != JobStatus.NOT_STARTED) {

            throw conflict(
                    "Only jobs with NOT_STARTED status can be started");
        }

        job.setJobStatus(JobStatus.IN_PROGRESS);
        job.setStartedAt(LocalDateTime.now());

        Job updatedJob = jobRepository.save(job);

        saveProgress(
                updatedJob,
                userId,
                "WORKER",
                "Worker started the job");
        notifyCustomer(updatedJob, "Job started",
                "The Worker started job #" + updatedJob.getJobId() + ".",
                "started");

        return convertToResponse(updatedJob);
    }

    // =====================================================
    // 7. WORKER REQUESTS COMPLETION
    // =====================================================

    @Override
    public JobResponse requestCompletion(
            Long userId,
            Long jobId) {

        WorkerProfile worker = getActiveWorker(userId);

        Job job = jobRepository
                .findByJobIdAndQuotation_Inspection_Booking_WorkerProfile_WorkerProfileId(
                        jobId,
                        worker.getWorkerProfileId())
                .orElseThrow(() ->
                        notFound("Job not found"));

        if (job.getJobStatus() != JobStatus.IN_PROGRESS) {

            throw conflict(
                    "Only IN_PROGRESS jobs can request completion");
        }

        job.setJobStatus(JobStatus.COMPLETION_PENDING);
        job.setCompletionSubmittedAt(LocalDateTime.now());

        // Every new completion submission requires fresh customer acceptance
        // and fresh payment confirmations.
        job.setCustomerWorkAccepted(false);
        job.setCustomerWorkAcceptedAt(null);

        resetPaymentConfirmations(job);

        // Invalidate any previous OTP
        otpRepository.findByJob_JobId(jobId)
                .ifPresent(otpRepository::delete);

        Job updatedJob = jobRepository.save(job);

        saveProgress(
                updatedJob,
                userId,
                "WORKER",
                "Worker submitted the job for completion confirmation");
        notifyCustomer(updatedJob, "Completion requested",
                "The Worker submitted job #" + updatedJob.getJobId()
                        + " for your review.",
                "completion-requested");

        return convertToResponse(updatedJob);
    }
    
    @Override
    public JobResponse decideWork(
            Long userId,
            Long jobId,
            CustomerWorkDecisionRequest request) {

        CustomerProfile customer = getActiveCustomer(userId);

        Job job = jobRepository
                .findByJobIdAndQuotation_Inspection_Booking_CustomerProfile_ProfileId(
                        jobId,
                        customer.getProfileId())
                .orElseThrow(() -> notFound("Job not found"));

        if (job.getJobStatus() != JobStatus.COMPLETION_PENDING) {
            throw conflict(
                    "Work can only be reviewed after the worker requests completion");
        }

        if (request.getDecision() == CustomerWorkDecision.ACCEPT) {

            job.setCustomerWorkAccepted(true);
            job.setCustomerWorkAcceptedAt(LocalDateTime.now());

            Job updated = jobRepository.save(job);

            saveProgress(
                    updated,
                    userId,
                    "CUSTOMER",
                    "Customer accepted the submitted repair work");
            notifyWorker(updated, "Work accepted",
                    "The customer accepted the work for job #"
                            + updated.getJobId() + ".",
                    "work-accepted");

            return convertToResponse(updated);
        }

        if (request.getDecision() == CustomerWorkDecision.REPORT_ISSUE) {

            String issue = request.getIssueDescription();

            if (issue == null || issue.isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Please describe the issue before submitting");
            }

            job.setCustomerWorkAccepted(false);
            job.setCustomerWorkAcceptedAt(null);
            job.setCustomerWorkIssue(issue.trim());
            job.setCustomerWorkIssueReportedAt(LocalDateTime.now());

            job.setJobStatus(JobStatus.IN_PROGRESS);
            job.setCompletionSubmittedAt(null);

            resetPaymentConfirmations(job);

            // A previous completion OTP must never remain valid after a complaint.
            otpRepository.findByJob_JobId(jobId)
                    .ifPresent(otpRepository::delete);

            Job updated = jobRepository.save(job);

            saveProgress(
                    updated,
                    userId,
                    "CUSTOMER",
                    "Customer reported an issue with the completed work: "
                            + issue.trim());
            notifyWorker(updated, "Work issue reported",
                    "The customer reported an issue with job #"
                            + updated.getJobId() + ".",
                    "work-issue");

            return convertToResponse(updated);
        }

        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Unsupported customer work decision");
    }

    @Override
    public JobResponse confirmCustomerPayment(
            Long userId,
            Long jobId,
            OfflinePaymentConfirmationRequest request) {

        CustomerProfile customer = getActiveCustomer(userId);

        Job job = jobRepository
                .findByJobIdAndQuotation_Inspection_Booking_CustomerProfile_ProfileId(
                        jobId,
                        customer.getProfileId())
                .orElseThrow(() -> notFound("Job not found"));

        confirmPayment(job, request, true);

        Job updated = jobRepository.save(job);

        saveProgress(
                updated,
                userId,
                "CUSTOMER",
                "Customer confirmed the offline repair payment details");

        return convertToResponse(updated);
    }
    private void resetPaymentConfirmations(Job job) {

        job.setPaymentMethod(null);
        job.setConfirmedPaymentAmount(null);

        job.setCustomerPaymentConfirmed(false);
        job.setCustomerPaymentConfirmedAt(null);

        job.setWorkerPaymentConfirmed(false);
        job.setWorkerPaymentConfirmedAt(null);
    }

    @Override
    public JobResponse confirmWorkerPayment(
            Long userId,
            Long jobId,
            OfflinePaymentConfirmationRequest request) {

        WorkerProfile worker = getActiveWorker(userId);

        Job job = jobRepository
                .findByJobIdAndQuotation_Inspection_Booking_WorkerProfile_WorkerProfileId(
                        jobId,
                        worker.getWorkerProfileId())
                .orElseThrow(() -> notFound("Job not found"));

        confirmPayment(job, request, false);

        Job updated = jobRepository.save(job);

        saveProgress(
                updated,
                userId,
                "WORKER",
                "Worker confirmed the offline repair payment details");

        return convertToResponse(updated);
    }
    
    // =====================================================
    // 8. CUSTOMER GENERATES COMPLETION OTP
    // =====================================================

    @Override
    public GenerateJobOtpResponse generateCompletionOtp(
            Long userId,
            Long jobId) {

        CustomerProfile customer = getActiveCustomer(userId);

        Job job = jobRepository
                .findByJobIdAndQuotation_Inspection_Booking_CustomerProfile_ProfileId(
                        jobId,
                        customer.getProfileId())
                .orElseThrow(() ->
                        notFound("Job not found"));

        if (job.getJobStatus() != JobStatus.COMPLETION_PENDING) {

            throw conflict(
                    "Worker must request completion before OTP generation");
        }
        
        if (!Boolean.TRUE.equals(job.getCustomerWorkAccepted())) {
            throw conflict(
                    "Customer must accept the completed work before OTP generation");
        }

        if (!Boolean.TRUE.equals(job.getCustomerPaymentConfirmed())
                || !Boolean.TRUE.equals(job.getWorkerPaymentConfirmed())) {

            throw conflict(
                    "Both customer and worker must confirm the offline payment before OTP generation");
        }

        if (job.getPaymentMethod() == null
                || job.getConfirmedPaymentAmount() == null) {

            throw conflict(
                    "Matching payment details are required before OTP generation");
        }

        String otp = String.format(
                "%06d",
                SECURE_RANDOM.nextInt(1_000_000));

        LocalDateTime expiresAt =
                LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES);

        JobCompletionOtp otpRecord = otpRepository
                .findByJob_JobId(jobId)
                .orElseGet(JobCompletionOtp::new);

        otpRecord.setJob(job);
        otpRecord.setOtpHash(otpEncoder.encode(otp));
        otpRecord.setExpiresAt(expiresAt);
        otpRecord.setAttempts(0);
        otpRecord.setVerified(false);
        otpRecord.setVerifiedAt(null);

        otpRepository.save(otpRecord);

        return new GenerateJobOtpResponse(
                jobId,
                otp,
                expiresAt,
                "Share this OTP with your service worker to verify completion");
    }

    // =====================================================
    // 9. WORKER VERIFIES COMPLETION OTP
    // =====================================================

    @Override
    @Transactional(noRollbackFor = ResponseStatusException.class)
    public VerifyJobOtpResponse verifyCompletionOtp(
            Long userId,
            Long jobId,
            VerifyJobOtpRequest request) {

        WorkerProfile worker = getActiveWorker(userId);

        Job job = jobRepository
                .findByJobIdAndQuotation_Inspection_Booking_WorkerProfile_WorkerProfileId(
                        jobId,
                        worker.getWorkerProfileId())
                .orElseThrow(() ->
                        notFound("Job not found"));

        if (job.getJobStatus() != JobStatus.COMPLETION_PENDING) {

            throw conflict(
                    "Job is not waiting for completion verification");
        }
        
        if (!Boolean.TRUE.equals(job.getCustomerWorkAccepted())
                || !Boolean.TRUE.equals(job.getCustomerPaymentConfirmed())
                || !Boolean.TRUE.equals(job.getWorkerPaymentConfirmed())) {

            throw conflict(
                    "Work acceptance and mutual payment confirmation are required before OTP verification");
        }

        JobCompletionOtp otpRecord = otpRepository
                .findByJob_JobId(jobId)
                .orElseThrow(() ->
                        notFound("Completion OTP has not been generated"));

        if (Boolean.TRUE.equals(otpRecord.getVerified())) {

            throw conflict("OTP has already been verified");
        }

        if (!LocalDateTime.now().isBefore(otpRecord.getExpiresAt())) {

            throw conflict(
                    "OTP has expired. Ask the customer to generate a new OTP");
        }

        if (otpRecord.getAttempts() >= MAX_OTP_ATTEMPTS) {

            throw conflict(
                    "Maximum OTP attempts exceeded. Ask the customer to generate a new OTP");
        }

        otpRecord.setAttempts(otpRecord.getAttempts() + 1);

        if (!otpEncoder.matches(
                request.getOtp(),
                otpRecord.getOtpHash())) {

            otpRepository.saveAndFlush(otpRecord);

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid OTP. Remaining attempts: "
                            + (MAX_OTP_ATTEMPTS - otpRecord.getAttempts()));
        }

        otpRecord.setVerified(true);
        otpRecord.setVerifiedAt(LocalDateTime.now());

        otpRepository.save(otpRecord);

        saveProgress(
                job,
                userId,
                "WORKER",
                "Customer completion OTP successfully verified");

        return new VerifyJobOtpResponse(
                jobId,
                true,
                otpRecord.getVerifiedAt(),
                "OTP verified successfully. Waiting for customer confirmation");
    }

    // =====================================================
    // 10. CUSTOMER CONFIRMS JOB COMPLETION
    // =====================================================

    @Override
    public JobResponse confirmJobCompletion(
            Long userId,
            Long jobId) {

        CustomerProfile customer = getActiveCustomer(userId);

        Job job = jobRepository
                .findByJobIdAndQuotation_Inspection_Booking_CustomerProfile_ProfileId(
                        jobId,
                        customer.getProfileId())
                .orElseThrow(() ->
                        notFound("Job not found"));

        if (job.getJobStatus() != JobStatus.COMPLETION_PENDING) {

            throw conflict(
                    "Job is not waiting for customer confirmation");
        }
        
        if (!Boolean.TRUE.equals(job.getCustomerWorkAccepted())
                || !Boolean.TRUE.equals(job.getCustomerPaymentConfirmed())
                || !Boolean.TRUE.equals(job.getWorkerPaymentConfirmed())) {

            throw conflict(
                    "Work acceptance and mutual payment confirmation are required");
        }

        JobCompletionOtp otpRecord = otpRepository
                .findByJob_JobId(jobId)
                .orElseThrow(() ->
                        notFound("Completion OTP record not found"));

        if (!Boolean.TRUE.equals(otpRecord.getVerified())) {

            throw conflict(
                    "Completion OTP must be verified before customer confirmation");
        }

        job.setJobStatus(JobStatus.COMPLETED);
        job.setCompletedAt(LocalDateTime.now());

        Job completedJob = jobRepository.save(job);

        saveProgress(
                completedJob,
                userId,
                "CUSTOMER",
                "Customer confirmed that the service work is completed");
        notifyWorker(completedJob, "Job completed",
                "Job #" + completedJob.getJobId()
                        + " has been confirmed complete.",
                "completed");

        return convertToResponse(completedJob);
    }

    private void notifyCustomer(
            Job job,
            String title,
            String message,
            String transition) {
        notificationEvents.publish(
                job.getQuotation().getInspection().getBooking()
                        .getCustomerProfile().getUser().getUserId(),
                title,
                message,
                NotificationType.JOB,
                "JOB",
                job.getJobId(),
                "job:" + job.getJobId() + ":" + transition);
    }

    private void notifyWorker(
            Job job,
            String title,
            String message,
            String transition) {
        notificationEvents.publish(
                job.getQuotation().getInspection().getBooking()
                        .getWorkerProfile().getUser().getUserId(),
                title,
                message,
                NotificationType.JOB,
                "JOB",
                job.getJobId(),
                "job:" + job.getJobId() + ":" + transition);
    }

    // =====================================================
    // 11. GET WORKER JOB PROGRESS
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public List<JobProgressResponse> getWorkerJobProgress(
            Long userId,
            Long jobId) {

        WorkerProfile worker = getActiveWorker(userId);

        Job job = jobRepository
                .findByJobIdAndQuotation_Inspection_Booking_WorkerProfile_WorkerProfileId(
                        jobId,
                        worker.getWorkerProfileId())
                .orElseThrow(() ->
                        notFound("Job not found"));

        return jobProgressRepository
                .findByJob_JobIdOrderByCreatedAtAsc(job.getJobId())
                .stream()
                .map(this::convertToProgressResponse)
                .toList();
    }

    // =====================================================
    // 12. GET CUSTOMER JOB PROGRESS
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public List<JobProgressResponse> getCustomerJobProgress(
            Long userId,
            Long jobId) {

        CustomerProfile customer = getActiveCustomer(userId);

        Job job = jobRepository
                .findByJobIdAndQuotation_Inspection_Booking_CustomerProfile_ProfileId(
                        jobId,
                        customer.getProfileId())
                .orElseThrow(() ->
                        notFound("Job not found"));

        return jobProgressRepository
                .findByJob_JobIdOrderByCreatedAtAsc(job.getJobId())
                .stream()
                .map(this::convertToProgressResponse)
                .toList();
    }

    // =====================================================
    // 13. SAVE JOB PROGRESS
    // =====================================================

    private void saveProgress(
            Job job,
            Long userId,
            String role,
            String description) {

        JobProgressUpdate progress = new JobProgressUpdate();

        progress.setJob(job);
        progress.setStatus(job.getJobStatus().name());
        progress.setDescription(description);
        progress.setUpdatedByUserId(userId);
        progress.setUpdatedByRole(role);

        jobProgressRepository.save(progress);
    }

    // =====================================================
    // 14. WORKER VALIDATION
    // =====================================================

    private WorkerProfile getActiveWorker(Long userId) {

        WorkerProfile worker = getWorkerForActiveAccount(userId);

        if (worker.getIdentityVerificationStatus()
                != IdentityVerificationStatus.VERIFIED
                || worker.getSkillVerificationStatus()
                        != SkillVerificationStatus.VERIFIED) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Worker verification is required");
        }

        return worker;
    }

    private WorkerProfile getWorkerForActiveAccount(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        notFound("Worker account not found"));

        if (user.getRole() != Role.WORKER
                || user.getAccountStatus() != AccountStatus.ACTIVE) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only active workers can access jobs");
        }

        WorkerProfile worker = workerProfileRepository
                .findByUserUserId(userId)
                .orElseThrow(() ->
                        notFound("Worker profile not found"));

        return worker;
    }

    // =====================================================
    // 15. CUSTOMER VALIDATION
    // =====================================================

    private CustomerProfile getActiveCustomer(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        notFound("Customer account not found"));

        if (user.getRole() != Role.CUSTOMER
                || user.getAccountStatus() != AccountStatus.ACTIVE) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only active customers can access jobs");
        }

        return customerProfileRepository
                .findByUserUserId(userId)
                .orElseThrow(() ->
                        notFound("Customer profile not found"));
    }

    // =====================================================
    // 16. JOB RESPONSE MAPPING
    // =====================================================

    private JobResponse convertToResponse(Job job) {

        Quotation quotation = job.getQuotation();
        Inspection inspection = quotation.getInspection();
        Booking booking = inspection.getBooking();

        BigDecimal inspectionFee = booking.getInspectionFee();

        BigDecimal totalPayableAmount =
                quotation.getTotalAmount().add(inspectionFee);

        JobResponse response = new JobResponse(
                job.getJobId(),
                quotation.getQuotationId(),
                inspection.getInspectionId(),
                booking.getBookingId(),
                quotation.getRevisionNumber(),
                quotation.getTotalAmount(),
                inspectionFee,
                totalPayableAmount,
                quotation.getCurrencyCode(),
                quotation.getWorkDescription(),
                job.getJobStatus(),
                job.getStartedAt(),
                job.getCompletionSubmittedAt(),
                job.getCompletedAt(),
                Boolean.TRUE.equals(job.getCustomerWorkAccepted()),
                job.getCustomerWorkIssue(),
                job.getCustomerWorkAcceptedAt(),
                job.getCustomerWorkIssueReportedAt(),
                job.getPaymentMethod(),
                job.getConfirmedPaymentAmount(),
                Boolean.TRUE.equals(job.getCustomerPaymentConfirmed()),
                job.getCustomerPaymentConfirmedAt(),
                Boolean.TRUE.equals(job.getWorkerPaymentConfirmed()),
                job.getWorkerPaymentConfirmedAt(),
                job.getCreatedAt(),
                job.getUpdatedAt()
        );
        response.setBookedServiceName(
                booking.getSpecialisationNameSnapshot());
        return response;
    }

    // =====================================================
    // 17. PROGRESS RESPONSE MAPPING
    // =====================================================

    private JobProgressResponse convertToProgressResponse(
            JobProgressUpdate progress) {

        return new JobProgressResponse(
                progress.getProgressId(),
                progress.getJob().getJobId(),
                progress.getStatus(),
                progress.getDescription(),
                progress.getUpdatedByRole(),
                progress.getCreatedAt());
    }

    // =====================================================
    // 18. EXCEPTION HELPERS
    // =====================================================

    private ResponseStatusException notFound(String message) {

        return new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                message);
    }

    private ResponseStatusException conflict(String message) {

        return new ResponseStatusException(
                HttpStatus.CONFLICT,
                message);
    }
    

private void confirmPayment(
        Job job,
        OfflinePaymentConfirmationRequest request,
        boolean customerSide) {

    if (job.getJobStatus() != JobStatus.COMPLETION_PENDING) {
        throw conflict(
                "Payment can only be confirmed after the worker requests completion");
    }

    if (!Boolean.TRUE.equals(job.getCustomerWorkAccepted())) {
        throw conflict(
                "Customer must accept the completed work before payment confirmation");
    }

    Booking booking = job.getQuotation()
            .getInspection()
            .getBooking();

    if (!Boolean.TRUE.equals(booking.getInspectionFeeAccepted())) {
        throw conflict("Inspection fee was not accepted for this booking");
    }

    BigDecimal repairAmount = job.getQuotation().getTotalAmount();
    BigDecimal inspectionFee = booking.getInspectionFee();

    if (repairAmount == null || inspectionFee == null) {
        throw conflict("Repair amount or inspection fee is unavailable");
    }

    BigDecimal expectedAmount = repairAmount.add(inspectionFee);

    if (request.getAmount() == null
            || request.getAmount().compareTo(expectedAmount) != 0) {

        throw conflict(
                "Payment amount must match the total repair and inspection fee of "
                        + expectedAmount);
    }

    OfflinePaymentMethod requestedMethod = request.getPaymentMethod();

    if (requestedMethod == null) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Payment method is required");
    }

    boolean oppositeSideConfirmed = customerSide
            ? Boolean.TRUE.equals(job.getWorkerPaymentConfirmed())
            : Boolean.TRUE.equals(job.getCustomerPaymentConfirmed());

    if (oppositeSideConfirmed) {

        if (job.getPaymentMethod() != requestedMethod) {
            throw conflict(
                    "Payment method does not match the other party's confirmation");
        }

        if (job.getConfirmedPaymentAmount() == null
                || job.getConfirmedPaymentAmount()
                        .compareTo(expectedAmount) != 0) {
            throw conflict(
                    "Payment amount does not match the other party's confirmation");
        }
    }

    job.setPaymentMethod(requestedMethod);
    job.setConfirmedPaymentAmount(expectedAmount);

    LocalDateTime now = LocalDateTime.now();

    if (customerSide) {
        job.setCustomerPaymentConfirmed(true);
        job.setCustomerPaymentConfirmedAt(now);
    } else {
        job.setWorkerPaymentConfirmed(true);
        job.setWorkerPaymentConfirmedAt(now);
    }
}

@Override
public InspectionFeePaymentResponse confirmCustomerInspectionFeePayment(
        Long userId,
        Long bookingId,
        OfflinePaymentConfirmationRequest request) {

    CustomerProfile customer = getActiveCustomer(userId);

    Booking booking = findRejectedQuotationBookingForCustomer(
            bookingId, customer.getProfileId());

    return confirmInspectionFeePayment(
            booking, request, true);
}

@Override
public InspectionFeePaymentResponse confirmWorkerInspectionFeePayment(
        Long userId,
        Long bookingId,
        OfflinePaymentConfirmationRequest request) {

    WorkerProfile worker = getActiveWorker(userId);

    Booking booking = findRejectedQuotationBookingForWorker(
            bookingId, worker.getWorkerProfileId());

    return confirmInspectionFeePayment(
            booking, request, false);
}

@Override
@Transactional(readOnly = true)
public InspectionFeePaymentResponse getCustomerInspectionFeePayment(
        Long userId,
        Long bookingId) {

    CustomerProfile customer = getActiveCustomer(userId);

    Booking booking = findRejectedQuotationBookingForCustomer(
            bookingId, customer.getProfileId());

    InspectionFeePayment payment =
            inspectionFeePaymentRepository
                    .findByBooking_BookingId(bookingId)
                    .orElseThrow(() -> notFound(
                            "Inspection fee payment record not found"));

    return convertInspectionFeePayment(payment);
}

@Override
@Transactional(readOnly = true)
public InspectionFeePaymentResponse getWorkerInspectionFeePayment(
        Long userId,
        Long bookingId) {

    WorkerProfile worker = getActiveWorker(userId);

    Booking booking = findRejectedQuotationBookingForWorker(
            bookingId, worker.getWorkerProfileId());

    InspectionFeePayment payment =
            inspectionFeePaymentRepository
                    .findByBooking_BookingId(bookingId)
                    .orElseThrow(() -> notFound(
                            "Inspection fee payment record not found"));

    return convertInspectionFeePayment(payment);
}

private Booking findRejectedQuotationBookingForCustomer(
        Long bookingId,
        Long customerProfileId) {

    Booking booking = bookingRepository
            .findByBookingIdAndCustomerProfile_ProfileId(
                    bookingId, customerProfileId)
            .orElseThrow(() -> notFound("Booking not found"));

    validateRejectedQuotationBooking(booking);

    return booking;
}

private Booking findRejectedQuotationBookingForWorker(
        Long bookingId,
        Long workerProfileId) {

    Booking booking = bookingRepository
            .findByBookingIdAndWorkerProfile_WorkerProfileId(
                    bookingId, workerProfileId)
            .orElseThrow(() -> notFound("Booking not found"));

    validateRejectedQuotationBooking(booking);

    return booking;
}

private void validateRejectedQuotationBooking(Booking booking) {

    if (!Boolean.TRUE.equals(booking.getInspectionFeeAccepted())) {
        throw conflict("Inspection fee was not accepted");
    }

    Inspection inspection = inspectionRepository
            .findByBooking_BookingId(booking.getBookingId())
            .orElseThrow(() -> notFound("Inspection not found"));

    List<Quotation> quotations =
            quotationRepository
                    .findByInspection_InspectionIdOrderByRevisionNumberDesc(
                            inspection.getInspectionId());

    if (quotations.isEmpty()
            || quotations.get(0).getQuotationStatus()
                    != QuotationStatus.REJECTED) {

        throw conflict(
                "Inspection-fee-only payment is available only after the latest quotation is rejected");
    }

    if (jobRepository.existsByQuotation_QuotationId(
            quotations.get(0).getQuotationId())) {

        throw conflict(
                "A repair job already exists for this quotation");
    }
}

private InspectionFeePaymentResponse confirmInspectionFeePayment(
        Booking booking,
        OfflinePaymentConfirmationRequest request,
        boolean customerSide) {

    if (request.getPaymentMethod() == null
            || request.getAmount() == null) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Payment amount and payment method are required");
    }

    BigDecimal expectedAmount = booking.getInspectionFee();

    if (expectedAmount == null
            || request.getAmount().compareTo(expectedAmount) != 0) {
        throw conflict(
                "Payment amount must match the inspection fee of "
                        + expectedAmount);
    }

    InspectionFeePayment payment =
            inspectionFeePaymentRepository
                    .findByBooking_BookingId(booking.getBookingId())
                    .orElseGet(() -> {
                        InspectionFeePayment created =
                                new InspectionFeePayment();
                        created.setBooking(booking);
                        created.setAmount(expectedAmount);
                        return created;
                    });

    if (payment.getPaymentStatus()
            == InspectionFeePaymentStatus.CONFIRMED) {
        throw conflict(
                "Inspection fee payment has already been confirmed by both parties");
    }

    boolean otherSideConfirmed = customerSide
            ? Boolean.TRUE.equals(payment.getWorkerConfirmed())
            : Boolean.TRUE.equals(payment.getCustomerConfirmed());

    if (otherSideConfirmed) {

        if (payment.getPaymentMethod() != request.getPaymentMethod()) {
            throw conflict(
                    "Payment method does not match the other party's confirmation");
        }

        if (payment.getAmount().compareTo(expectedAmount) != 0) {
            throw conflict(
                    "Inspection fee amount does not match the other party's confirmation");
        }
    }

    payment.setPaymentMethod(request.getPaymentMethod());
    payment.setAmount(expectedAmount);

    LocalDateTime now = LocalDateTime.now();

    if (customerSide) {
        payment.setCustomerConfirmed(true);
        payment.setCustomerConfirmedAt(now);
    } else {
        payment.setWorkerConfirmed(true);
        payment.setWorkerConfirmedAt(now);
    }

    if (Boolean.TRUE.equals(payment.getCustomerConfirmed())
            && Boolean.TRUE.equals(payment.getWorkerConfirmed())) {

        payment.setPaymentStatus(
                InspectionFeePaymentStatus.CONFIRMED);
    }

    InspectionFeePayment saved =
            inspectionFeePaymentRepository.save(payment);

    return convertInspectionFeePayment(saved);
}

private InspectionFeePaymentResponse convertInspectionFeePayment(
        InspectionFeePayment payment) {

    return new InspectionFeePaymentResponse(
            payment.getPaymentId(),
            payment.getBooking().getBookingId(),
            payment.getAmount(),
            payment.getBooking().getCurrencyCode(),
            payment.getPaymentMethod(),
            payment.getPaymentStatus(),
            payment.getCustomerConfirmed(),
            payment.getWorkerConfirmed(),
            payment.getCustomerConfirmedAt(),
            payment.getWorkerConfirmedAt());
}

}