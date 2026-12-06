
package com.example.demo.serviceimpl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.AdminSkillDocumentResponse;
import com.example.demo.dto.AdminSkillVerificationHistoryResponse;
import com.example.demo.dto.AdminSkillVerificationRequest;

import com.example.demo.entity.SkillVerificationReview;
import com.example.demo.entity.SkillVerificationStatus;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.entity.WorkerDocument;
import com.example.demo.entity.WorkerDocumentType;
import com.example.demo.entity.WorkerProfile;

import com.example.demo.repository.SkillVerificationReviewRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WorkerDocumentRepository;
import com.example.demo.repository.WorkerProfileRepository;

import com.example.demo.service.AdminSkillVerificationService;
import com.example.demo.service.NotificationEventPublisher;
import com.example.demo.entity.NotificationType;

@Service
@Transactional(readOnly = true)
public class AdminSkillVerificationServiceImpl
        implements AdminSkillVerificationService {

    private final WorkerDocumentRepository documentRepository;
    private final SkillVerificationReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final WorkerProfileRepository workerProfileRepository;
    private final NotificationEventPublisher notificationEvents;

    public AdminSkillVerificationServiceImpl(
            WorkerDocumentRepository documentRepository,
            SkillVerificationReviewRepository reviewRepository,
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
    // 1. GET PENDING SKILL CERTIFICATES
    // --------------------------------------------------

    @Override
    public List<AdminSkillDocumentResponse> getPendingSkillDocuments() {

        List<WorkerDocument> documents =
                documentRepository.findPendingSkillDocuments(
                        WorkerDocumentType.SKILL_CERTIFICATE,
                        SkillVerificationStatus.PENDING
                );

        return documents.stream()
                .map(document -> new AdminSkillDocumentResponse(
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
                                .getSkillVerificationStatus()
                ))
                .collect(Collectors.toList());
    }

    // --------------------------------------------------
    // 2. COMMON SKILL DOCUMENT REVIEW METHOD
    // --------------------------------------------------

    private AdminSkillVerificationHistoryResponse reviewSkillDocument(
            Long documentId,
            String adminEmail,
            AdminSkillVerificationRequest request,
            SkillVerificationStatus newStatus) {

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
                    "Only admins can review skill certificates"
            );
        }

        // Only skill certificates can be reviewed here.
        WorkerDocument document = documentRepository
                .findByDocumentIdAndDocumentType(
                        documentId,
                        WorkerDocumentType.SKILL_CERTIFICATE
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Skill certificate not found"
                ));

        WorkerProfile profile = document.getWorkerProfile();

        if (profile.getSkillVerificationStatus()
                != SkillVerificationStatus.PENDING) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This skill verification is not pending review"
            );
        }

        SkillVerificationStatus previousStatus =
                profile.getSkillVerificationStatus();

        profile.setSkillVerificationStatus(newStatus);

        SkillVerificationReview review =
                new SkillVerificationReview();

        review.setWorkerProfile(profile);
        review.setAdmin(admin);
        review.setDocumentId(document.getDocumentId());
        review.setPreviousStatus(previousStatus);
        review.setNewStatus(newStatus);
        review.setReason(request.getReason().trim());

        review = reviewRepository.saveAndFlush(review);
        notificationEvents.publish(
                profile.getUser().getUserId(),
                newStatus == SkillVerificationStatus.VERIFIED
                        ? "Skill verification approved"
                        : "Skill verification rejected",
                "Your skill verification was "
                        + newStatus.name().toLowerCase()
                        + ". Review note: " + request.getReason().trim(),
                NotificationType.VERIFICATION,
                "WORKER_DOCUMENT",
                document.getDocumentId(),
                "skill-review:" + review.getReviewId()
                        + ":worker:" + profile.getUser().getUserId());

        return new AdminSkillVerificationHistoryResponse(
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
    // 3. APPROVE SKILL CERTIFICATE
    // --------------------------------------------------

    @Override
    @Transactional
    public AdminSkillVerificationHistoryResponse approveSkillDocument(
            Long documentId,
            String adminEmail,
            AdminSkillVerificationRequest request) {

        return reviewSkillDocument(
                documentId,
                adminEmail,
                request,
                SkillVerificationStatus.VERIFIED
        );
    }

    // --------------------------------------------------
    // 4. REJECT SKILL CERTIFICATE
    // --------------------------------------------------

    @Override
    @Transactional
    public AdminSkillVerificationHistoryResponse rejectSkillDocument(
            Long documentId,
            String adminEmail,
            AdminSkillVerificationRequest request) {

        return reviewSkillDocument(
                documentId,
                adminEmail,
                request,
                SkillVerificationStatus.REJECTED
        );
    }

    // --------------------------------------------------
    // 5. GET WORKER SKILL VERIFICATION HISTORY
    // --------------------------------------------------

    @Override
    public List<AdminSkillVerificationHistoryResponse> getVerificationHistory(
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
                .map(review -> new AdminSkillVerificationHistoryResponse(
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
    // 6. REQUEST SKILL REVERIFICATION
    // --------------------------------------------------

    @Override
    @Transactional
    public AdminSkillVerificationHistoryResponse requestReverification(
            Long workerId,
            String adminEmail,
            AdminSkillVerificationRequest request) {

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
                    "Only admins can request skill reverification"
            );
        }

        WorkerProfile profile = workerProfileRepository
                .findByUserUserId(workerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Worker profile not found"
                ));

        SkillVerificationStatus previousStatus =
                profile.getSkillVerificationStatus();

        if (previousStatus != SkillVerificationStatus.VERIFIED
                && previousStatus != SkillVerificationStatus.REJECTED) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Reverification can only be requested for verified or rejected workers"
            );
        }

        WorkerDocument document = documentRepository
                .findTopByWorkerProfileWorkerProfileIdAndDocumentTypeOrderByUploadedAtDesc(
                        profile.getWorkerProfileId(),
                        WorkerDocumentType.SKILL_CERTIFICATE
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Worker skill certificate not found"
                ));

        profile.setSkillVerificationStatus(
                SkillVerificationStatus.PENDING
        );

        SkillVerificationReview review =
                new SkillVerificationReview();

        review.setWorkerProfile(profile);
        review.setAdmin(admin);
        review.setDocumentId(document.getDocumentId());
        review.setPreviousStatus(previousStatus);
        review.setNewStatus(SkillVerificationStatus.PENDING);
        review.setReason(request.getReason().trim());

        review = reviewRepository.saveAndFlush(review);

        return new AdminSkillVerificationHistoryResponse(
                review.getReviewId(),
                review.getDocumentId(),
                profile.getUser().getUserId(),
                profile.getUser().getFullName(),
                admin.getFullName(),
                previousStatus,
                SkillVerificationStatus.PENDING,
                review.getReason(),
                review.getReviewedAt()
        );
    }
}
