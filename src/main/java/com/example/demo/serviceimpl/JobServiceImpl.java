package com.example.demo.serviceimpl;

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

    private final BCryptPasswordEncoder otpEncoder =
            new BCryptPasswordEncoder();

    private static final SecureRandom SECURE_RANDOM =
            new SecureRandom();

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
            JobProgressRepository jobProgressRepository) {

        this.jobRepository = jobRepository;
        this.quotationRepository = quotationRepository;
        this.userRepository = userRepository;
        this.workerProfileRepository = workerProfileRepository;
        this.customerProfileRepository = customerProfileRepository;
        this.otpRepository = otpRepository;
        this.jobProgressRepository = jobProgressRepository;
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

        WorkerProfile worker = getActiveWorker(userId);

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

        WorkerProfile worker = getActiveWorker(userId);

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

        // Invalidate any previous OTP
        otpRepository.findByJob_JobId(jobId)
                .ifPresent(otpRepository::delete);

        Job updatedJob = jobRepository.save(job);

        saveProgress(
                updatedJob,
                userId,
                "WORKER",
                "Worker submitted the job for completion confirmation");

        return convertToResponse(updatedJob);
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

        return convertToResponse(completedJob);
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

        return new JobResponse(
                job.getJobId(),
                quotation.getQuotationId(),
                inspection.getInspectionId(),
                booking.getBookingId(),
                quotation.getRevisionNumber(),
                quotation.getTotalAmount(),
                quotation.getCurrencyCode(),
                quotation.getWorkDescription(),
                job.getJobStatus(),
                job.getStartedAt(),
                job.getCompletionSubmittedAt(),
                job.getCompletedAt(),
                job.getCreatedAt(),
                job.getUpdatedAt());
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
}