
package com.example.demo.serviceimpl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.AdminIdentityDocumentResponse;
import com.example.demo.dto.AdminIdentityVerificationHistoryResponse;
import com.example.demo.dto.AdminIdentityVerificationRequest;

import com.example.demo.entity.IdentityVerificationReview;
import com.example.demo.entity.IdentityVerificationStatus;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.entity.WorkerDocument;
import com.example.demo.entity.WorkerDocumentType;
import com.example.demo.entity.WorkerProfile;

import com.example.demo.repository.IdentityVerificationReviewRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WorkerDocumentRepository;
import com.example.demo.repository.WorkerProfileRepository;

import com.example.demo.service.AdminIdentityVerificationService;
import com.example.demo.service.NotificationEventPublisher;
import com.example.demo.entity.NotificationType;

@Service
@Transactional(readOnly = true)
public class AdminIdentityVerificationServiceImpl
        implements AdminIdentityVerificationService {

    private final WorkerDocumentRepository documentRepository;
    private final IdentityVerificationReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final WorkerProfileRepository workerProfileRepository;
    private final NotificationEventPublisher notificationEvents;

    public AdminIdentityVerificationServiceImpl(
            WorkerDocumentRepository documentRepository,
            IdentityVerificationReviewRepository reviewRepository,
            UserRepository userRepository,
            WorkerProfileRepository workerProfileRepository,
            NotificationEventPublisher notificationEvents) {

        this.documentRepository = documentRepository;
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.workerProfileRepository = workerProfileRepository;
        this.notificationEvents = notificationEvents;
    }

    // --------------------------------------------------
    // 1. GET PENDING IDENTITY DOCUMENTS
    // --------------------------------------------------

    @Override
    public List<AdminIdentityDocumentResponse> getPendingIdentityDocuments() {

        List<WorkerDocument> documents =
                documentRepository.findPendingIdentityDocuments(
                        WorkerDocumentType.AADHAAR,
                        IdentityVerificationStatus.PENDING
                );

        return documents.stream()
                .map(document -> new AdminIdentityDocumentResponse(
                        document.getDocumentId(),
                        document.getWorkerProfile().getUser().getUserId(),
                        document.getWorkerProfile().getUser().getFullName(),
                        document.getWorkerProfile().getUser().getEmail(),
                        document.getOriginalFileName(),
                        document.getContentType(),
                        document.getFileSize(),
                        document.getDescription(),
                        document.getUploadedAt(),
                        document.getWorkerProfile()
                                .getIdentityVerificationStatus()
                ))
                .collect(Collectors.toList());
    }

    // --------------------------------------------------
    // 2. COMMON IDENTITY DOCUMENT REVIEW METHOD
    // --------------------------------------------------

    private AdminIdentityVerificationHistoryResponse reviewIdentityDocument(
            Long documentId,
            String adminEmail,
            AdminIdentityVerificationRequest request,
            IdentityVerificationStatus newStatus) {

        if (request == null
                || request.getReason() == null
                || request.getReason().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A review reason is required"
            );
        }

        if (documentId == null || documentId <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid document ID"
            );
        }

        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Admin account not found"
                ));

        if (admin.getRole() != Role.ADMIN) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only admins can review identity documents"
            );
        }

        // Only Aadhaar documents can be reviewed here.
        WorkerDocument document = documentRepository
                .findByDocumentIdAndDocumentType(
                        documentId,
                        WorkerDocumentType.AADHAAR
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Identity document not found"
                ));

        WorkerProfile profile = document.getWorkerProfile();

        if (profile.getIdentityVerificationStatus()
                != IdentityVerificationStatus.PENDING) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This identity document is not pending review"
            );
        }

        IdentityVerificationStatus previousStatus =
                profile.getIdentityVerificationStatus();

        profile.setIdentityVerificationStatus(newStatus);

        IdentityVerificationReview review =
                new IdentityVerificationReview();

        review.setWorkerProfile(profile);
        review.setAdmin(admin);
        review.setDocumentId(document.getDocumentId());
        review.setPreviousStatus(previousStatus);
        review.setNewStatus(newStatus);
        review.setReason(request.getReason().trim());

        // Save and flush to generate review ID and timestamp.
        review = reviewRepository.saveAndFlush(review);
        notificationEvents.publish(
                profile.getUser().getUserId(),
                newStatus == IdentityVerificationStatus.VERIFIED
                        ? "Identity verification approved"
                        : "Identity verification rejected",
                "Your identity verification was "
                        + newStatus.name().toLowerCase()
                        + ". Review note: " + request.getReason().trim(),
                NotificationType.VERIFICATION,
                "WORKER_DOCUMENT",
                document.getDocumentId(),
                "identity-review:" + review.getReviewId()
                        + ":worker:" + profile.getUser().getUserId());

        return new AdminIdentityVerificationHistoryResponse(
                review.getReviewId(),
                review.getDocumentId(),
                profile.getUser().getUserId(),
                profile.getUser().getFullName(),
                admin.getFullName(),
                previousStatus,
                newStatus,
                review.getReason(),
                review.getReviewedAt()
        );
    }

    // --------------------------------------------------
    // 3. APPROVE IDENTITY DOCUMENT
    // --------------------------------------------------

    @Override
    @Transactional
    public AdminIdentityVerificationHistoryResponse approveIdentityDocument(
            Long documentId,
            String adminEmail,
            AdminIdentityVerificationRequest request) {

        return reviewIdentityDocument(
                documentId,
                adminEmail,
                request,
                IdentityVerificationStatus.VERIFIED
        );
    }

    // --------------------------------------------------
    // 4. REJECT IDENTITY DOCUMENT
    // --------------------------------------------------

    @Override
    @Transactional
    public AdminIdentityVerificationHistoryResponse rejectIdentityDocument(
            Long documentId,
            String adminEmail,
            AdminIdentityVerificationRequest request) {

        return reviewIdentityDocument(
                documentId,
                adminEmail,
                request,
                IdentityVerificationStatus.REJECTED
        );
    }

    // --------------------------------------------------
    // 5. GET WORKER VERIFICATION HISTORY
    // --------------------------------------------------

    @Override
    public List<AdminIdentityVerificationHistoryResponse> getVerificationHistory(
            Long workerId) {

        WorkerProfile profile = workerProfileRepository
                .findByUserUserId(workerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Worker profile not found"
                ));

        return reviewRepository
                .findByWorkerProfileWorkerProfileIdOrderByReviewedAtDesc(
                        profile.getWorkerProfileId()
                )
                .stream()
                .map(review -> new AdminIdentityVerificationHistoryResponse(
                        review.getReviewId(),
                        review.getDocumentId(),
                        profile.getUser().getUserId(),
                        profile.getUser().getFullName(),
                        review.getAdmin().getFullName(),
                        review.getPreviousStatus(),
                        review.getNewStatus(),
                        review.getReason(),
                        review.getReviewedAt()
                ))
                .collect(Collectors.toList());
    }

    // --------------------------------------------------
    // 6. REQUEST IDENTITY REVERIFICATION
    // --------------------------------------------------

    @Override
    @Transactional
    public AdminIdentityVerificationHistoryResponse requestReverification(
            Long workerId,
            String adminEmail,
            AdminIdentityVerificationRequest request) {

        if (request == null
                || request.getReason() == null
                || request.getReason().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A reverification reason is required"
            );
        }

        if (workerId == null || workerId <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid worker ID"
            );
        }

        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Admin account not found"
                ));

        if (admin.getRole() != Role.ADMIN) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only admins can request reverification"
            );
        }

        WorkerProfile profile = workerProfileRepository
                .findByUserUserId(workerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Worker profile not found"
                ));

        IdentityVerificationStatus previousStatus =
                profile.getIdentityVerificationStatus();

        if (previousStatus != IdentityVerificationStatus.VERIFIED
                && previousStatus != IdentityVerificationStatus.REJECTED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Reverification can only be requested for verified or rejected workers"
            );
        }

        WorkerDocument document = documentRepository
                .findTopByWorkerProfileWorkerProfileIdAndDocumentTypeOrderByUploadedAtDesc(
                        profile.getWorkerProfileId(),
                        WorkerDocumentType.AADHAAR
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Worker Aadhaar document not found"
                ));

        profile.setIdentityVerificationStatus(
                IdentityVerificationStatus.PENDING
        );

        IdentityVerificationReview review =
                new IdentityVerificationReview();

        review.setWorkerProfile(profile);
        review.setAdmin(admin);
        review.setDocumentId(document.getDocumentId());
        review.setPreviousStatus(previousStatus);
        review.setNewStatus(IdentityVerificationStatus.PENDING);
        review.setReason(request.getReason().trim());

        review = reviewRepository.saveAndFlush(review);

        return new AdminIdentityVerificationHistoryResponse(
                review.getReviewId(),
                review.getDocumentId(),
                profile.getUser().getUserId(),
                profile.getUser().getFullName(),
                admin.getFullName(),
                previousStatus,
                IdentityVerificationStatus.PENDING,
                review.getReason(),
                review.getReviewedAt()
        );
    }
}
