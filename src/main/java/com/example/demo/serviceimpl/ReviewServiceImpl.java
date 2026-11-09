package com.example.demo.serviceimpl;

import com.example.demo.dto.ReviewRequest;
import com.example.demo.dto.ReviewResponse;
import com.example.demo.dto.WorkerReviewSummaryResponse;
import com.example.demo.entity.*;
import com.example.demo.repository.*;
import com.example.demo.service.ReviewService;

import jakarta.transaction.Transactional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@Transactional
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final JobRepository jobRepository;
    private final CustomerProfileRepository customerProfileRepository;
    private final WorkerProfileRepository workerProfileRepository;
    private final UserRepository userRepository;

    public ReviewServiceImpl(
            ReviewRepository reviewRepository,
            JobRepository jobRepository,
            CustomerProfileRepository customerProfileRepository,
            WorkerProfileRepository workerProfileRepository,
            UserRepository userRepository
    ) {
        this.reviewRepository = reviewRepository;
        this.jobRepository = jobRepository;
        this.customerProfileRepository = customerProfileRepository;
        this.workerProfileRepository = workerProfileRepository;
        this.userRepository = userRepository;
    }

    // CUSTOMER VALIDATION

    private User getCustomerUser(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"
                ));

        if (user.getRole() != Role.CUSTOMER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only customers can perform this operation"
            );
        }

        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Your account is not active"
            );
        }

        return user;
    }

    // WORKER VALIDATION

    private User getWorkerUser(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"
                ));

        if (user.getRole() != Role.WORKER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only workers can perform this operation"
            );
        }

        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Your account is not active"
            );
        }

        return user;
    }

    // SUBMIT REVIEW

    @Override
    public ReviewResponse submitReview(
            Long userId,
            Long jobId,
            ReviewRequest request
    ) {

        User customerUser = getCustomerUser(userId);

        CustomerProfile customer = customerProfileRepository
                .findByUserUserId(customerUser.getUserId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer profile not found"
                ));

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Job not found"
                ));

        // A review is allowed only after job completion.

        if (job.getJobStatus() != JobStatus.COMPLETED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You can review a job only after it is completed"
            );
        }

        // Verify the customer owns the job.

        Booking booking = job.getQuotation()
                .getInspection()
                .getBooking();

        if (!booking.getCustomerProfile().getProfileId()
                .equals(customer.getProfileId())) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Job not found for this customer"
            );
        }

        WorkerProfile worker = booking.getWorkerProfile();

        // Prevent duplicate reviews.

        if (reviewRepository.existsByJob_JobId(jobId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This job has already been reviewed"
            );
        }

        Review review = new Review();

        review.setJob(job);
        review.setCustomerProfile(customer);
        review.setWorkerProfile(worker);
        review.setRating(request.rating());

        String comment = request.comment();

        if (comment != null && comment.isBlank()) {
            comment = null;
        }

        review.setComment(comment);

        Review savedReview = reviewRepository.save(review);

        return toResponse(savedReview);
    }

    // CUSTOMER REVIEW HISTORY

    @Override
    @Transactional
    public List<ReviewResponse> getCustomerReviews(Long userId) {

        User user = getCustomerUser(userId);

        CustomerProfile customer = customerProfileRepository
                .findByUserUserId(user.getUserId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer profile not found"
                ));

        return reviewRepository
                .findByCustomerProfile_ProfileIdOrderByCreatedAtDesc(
                        customer.getProfileId()
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // WORKER REVIEW HISTORY

    @Override
    @Transactional
    public List<ReviewResponse> getWorkerReviews(Long userId) {

        User user = getWorkerUser(userId);

        WorkerProfile worker = workerProfileRepository
                .findByUserUserId(user.getUserId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Worker profile not found"
                ));

        return reviewRepository
                .findByWorkerProfile_WorkerProfileIdOrderByCreatedAtDesc(
                        worker.getWorkerProfileId()
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // PUBLIC WORKER REVIEW SUMMARY

    @Override
    @Transactional
    public WorkerReviewSummaryResponse getPublicWorkerReviews(
            Long workerProfileId
    ) {

        WorkerProfile worker = workerProfileRepository
                .findById(workerProfileId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Worker profile not found"
                ));

        List<Review> reviews = reviewRepository
                .findByWorkerProfile_WorkerProfileIdOrderByCreatedAtDesc(
                        workerProfileId
                );

        double averageRating = 0.0;

        if (!reviews.isEmpty()) {

            double average = reviews.stream()
                    .mapToInt(Review::getRating)
                    .average()
                    .orElse(0.0);

            averageRating = BigDecimal.valueOf(average)
                    .setScale(2, RoundingMode.HALF_UP)
                    .doubleValue();
        }

        List<ReviewResponse> responses = reviews.stream()
                .map(this::toResponse)
                .toList();

        return new WorkerReviewSummaryResponse(
                worker.getWorkerProfileId(),
                worker.getUser().getFullName(),
                worker.getProfession(),
                averageRating,
                (long) reviews.size(),
                responses
        );
    }

    // RESPONSE MAPPING

    private ReviewResponse toResponse(Review review) {

        WorkerProfile worker = review.getWorkerProfile();
        CustomerProfile customer = review.getCustomerProfile();

        return new ReviewResponse(
                review.getReviewId(),
                review.getJob().getJobId(),
                worker.getWorkerProfileId(),
                worker.getUser().getFullName(),
                worker.getProfession(),
                customer.getUser().getFullName(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt()
        );
    }
}