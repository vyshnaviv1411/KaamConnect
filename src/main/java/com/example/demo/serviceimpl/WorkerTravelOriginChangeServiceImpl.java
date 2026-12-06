package com.example.demo.serviceimpl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.TravelOriginChangeResponse;
import com.example.demo.dto.WorkerTravelOriginChangeSubmission;
import com.example.demo.entity.AccountStatus;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.entity.WorkerDocument;
import com.example.demo.entity.WorkerDocumentType;
import com.example.demo.entity.WorkerProfile;
import com.example.demo.entity.WorkerTravelOrigin;
import com.example.demo.entity.WorkerTravelOriginChangeRequest;
import com.example.demo.entity.WorkerTravelOriginRequestStatus;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WorkerDocumentRepository;
import com.example.demo.repository.WorkerProfileRepository;
import com.example.demo.repository.WorkerTravelOriginChangeRequestRepository;
import com.example.demo.repository.WorkerTravelOriginRepository;
import com.example.demo.service.WorkerTravelOriginChangeService;
import com.example.demo.service.NotificationEventPublisher;
import com.example.demo.entity.NotificationType;

@Service
@Transactional
public class WorkerTravelOriginChangeServiceImpl
        implements WorkerTravelOriginChangeService {

    private final WorkerTravelOriginChangeRequestRepository requestRepository;
    private final WorkerTravelOriginRepository originRepository;
    private final WorkerProfileRepository workerProfileRepository;
    private final WorkerDocumentRepository documentRepository;
    private final UserRepository userRepository;
    private final NotificationEventPublisher notificationEvents;

    public WorkerTravelOriginChangeServiceImpl(
            WorkerTravelOriginChangeRequestRepository requestRepository,
            WorkerTravelOriginRepository originRepository,
            WorkerProfileRepository workerProfileRepository,
            WorkerDocumentRepository documentRepository,
            UserRepository userRepository,
            NotificationEventPublisher notificationEvents) {
        this.requestRepository = requestRepository;
        this.originRepository = originRepository;
        this.workerProfileRepository = workerProfileRepository;
        this.documentRepository = documentRepository;
        this.userRepository = userRepository;
        this.notificationEvents = notificationEvents;
    }

    @Override
    public TravelOriginChangeResponse submit(
            Long userId,
            WorkerTravelOriginChangeSubmission submission) {
        User workerUser = getActiveUser(userId, Role.WORKER);
        WorkerProfile worker = workerProfileRepository
                .findByUserUserIdForUpdate(userId)
                .orElseThrow(() -> notFound("Worker profile not found"));
        if (requestRepository.existsByWorkerProfile_WorkerProfileIdAndStatus(
                worker.getWorkerProfileId(),
                WorkerTravelOriginRequestStatus.PENDING)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A travel-origin request is already awaiting review.");
        }

        WorkerDocument proof = documentRepository
                .findByDocumentIdAndWorkerProfileWorkerProfileId(
                        submission.getProofDocumentId(),
                        worker.getWorkerProfileId())
                .filter(document -> document.getDocumentType()
                        == WorkerDocumentType.ADDRESS_PROOF)
                .orElseThrow(() -> notFound(
                        "A valid uploaded address-proof document is required."));

        WorkerTravelOriginChangeRequest request =
                new WorkerTravelOriginChangeRequest();
        request.setWorkerProfile(worker);
        request.setProofDocument(proof);
        request.setAddressLine(submission.getAddressLine().trim());
        request.setLandmark(trimToNull(submission.getLandmark()));
        request.setLocality(submission.getLocality().trim());
        request.setCity(submission.getCity().trim());
        request.setState(submission.getState().trim());
        request.setPincode(submission.getPincode().trim());
        request.setLatitude(submission.getLatitude());
        request.setLongitude(submission.getLongitude());
        request.setExplanation(trimToNull(submission.getExplanation()));
        request.setStatus(WorkerTravelOriginRequestStatus.PENDING);
        request.setDecidedBy(null);
        request.setDecidedAt(null);

        WorkerTravelOriginChangeRequest saved =
                requestRepository.saveAndFlush(request);
        for (User admin : userRepository.findAllByRole(Role.ADMIN)) {
            notificationEvents.publish(
                    admin.getUserId(),
                    "Travel-origin request",
                    workerUser.getFullName()
                            + " submitted a new travel-origin request.",
                    NotificationType.TRAVEL_ORIGIN,
                    "TRAVEL_ORIGIN_REQUEST",
                    saved.getRequestId(),
                    "travel-origin:" + saved.getRequestId()
                            + ":submitted:admin:" + admin.getUserId());
        }
        return toResponse(saved, workerUser);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TravelOriginChangeResponse> getWorkerRequests(Long userId) {
        User workerUser = getActiveUser(userId, Role.WORKER);
        WorkerProfile worker = workerProfileRepository
                .findByUserUserId(userId)
                .orElseThrow(() -> notFound("Worker profile not found"));
        return requestRepository
                .findByWorkerProfile_WorkerProfileIdOrderBySubmittedAtDesc(
                        worker.getWorkerProfileId())
                .stream()
                .map(request -> toResponse(request, workerUser))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TravelOriginChangeResponse> getAdminRequests(
            WorkerTravelOriginRequestStatus status) {
        List<WorkerTravelOriginChangeRequest> requests =
                status == null
                        ? requestRepository.findAllByOrderBySubmittedAtDesc()
                        : requestRepository.findByStatusOrderBySubmittedAtAsc(
                                status);
        return requests.stream()
                .map(request -> toResponse(
                        request, request.getWorkerProfile().getUser()))
                .toList();
    }

    @Override
    public TravelOriginChangeResponse approve(
            Long requestId,
            String adminEmail) {
        User admin = getActiveAdmin(adminEmail);
        WorkerTravelOriginChangeRequest request = getPendingRequestForUpdate(
                requestId);
        WorkerProfile worker = workerProfileRepository
                .findByUserUserIdForUpdate(
                        request.getWorkerProfile().getUser().getUserId())
                .orElseThrow(() -> notFound("Worker profile not found"));
        WorkerTravelOrigin origin = originRepository
                .findByWorkerProfile_WorkerProfileId(
                        worker.getWorkerProfileId())
                .orElseGet(WorkerTravelOrigin::new);
        snapshotPreviousOrigin(request, origin);
        copyRequestedOrigin(request, origin, worker);
        originRepository.saveAndFlush(origin);

        request.setStatus(WorkerTravelOriginRequestStatus.APPROVED);
        request.setRejectionReason(null);
        request.setDecidedBy(admin);
        request.setDecidedAt(LocalDateTime.now());
        WorkerTravelOriginChangeRequest saved =
                requestRepository.saveAndFlush(request);
        notificationEvents.publish(
                worker.getUser().getUserId(),
                "Travel origin approved",
                "Your new travel origin is now active.",
                NotificationType.TRAVEL_ORIGIN,
                "TRAVEL_ORIGIN_REQUEST",
                saved.getRequestId(),
                "travel-origin:" + saved.getRequestId() + ":approved");
        return toResponse(saved, worker.getUser());
    }

    @Override
    public TravelOriginChangeResponse reject(
            Long requestId,
            String adminEmail,
            String reason) {
        User admin = getActiveAdmin(adminEmail);
        if (reason == null || reason.isBlank() || reason.trim().length() > 1000) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A rejection reason between 1 and 1000 characters is required.");
        }
        WorkerTravelOriginChangeRequest request = getPendingRequestForUpdate(
                requestId);
        request.setStatus(WorkerTravelOriginRequestStatus.REJECTED);
        request.setRejectionReason(reason.trim());
        request.setDecidedBy(admin);
        request.setDecidedAt(LocalDateTime.now());
        WorkerTravelOriginChangeRequest saved =
                requestRepository.saveAndFlush(request);
        notificationEvents.publish(
                saved.getWorkerProfile().getUser().getUserId(),
                "Travel origin not approved",
                "Your travel-origin request was rejected. Reason: "
                        + saved.getRejectionReason(),
                NotificationType.TRAVEL_ORIGIN,
                "TRAVEL_ORIGIN_REQUEST",
                saved.getRequestId(),
                "travel-origin:" + saved.getRequestId() + ":rejected");
        return toResponse(saved, saved.getWorkerProfile().getUser());
    }

    private WorkerTravelOriginChangeRequest getPendingRequestForUpdate(
            Long requestId) {
        WorkerTravelOriginChangeRequest request = requestRepository
                .findByIdForUpdate(requestId)
                .orElseThrow(() -> notFound(
                        "Travel-origin request not found."));
        if (request.getStatus() != WorkerTravelOriginRequestStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This travel-origin request has already been decided.");
        }
        return request;
    }

    private void snapshotPreviousOrigin(
            WorkerTravelOriginChangeRequest request,
            WorkerTravelOrigin origin) {
        if (origin.getOriginId() == null) {
            return;
        }
        request.setPreviousAddressLine(origin.getAddressLine());
        request.setPreviousLandmark(origin.getLandmark());
        request.setPreviousLocality(origin.getLocality());
        request.setPreviousCity(origin.getCity());
        request.setPreviousState(origin.getState());
        request.setPreviousPincode(origin.getPincode());
        request.setPreviousLatitude(origin.getLatitude());
        request.setPreviousLongitude(origin.getLongitude());
    }

    private void copyRequestedOrigin(
            WorkerTravelOriginChangeRequest request,
            WorkerTravelOrigin origin,
            WorkerProfile worker) {
        origin.setWorkerProfile(worker);
        origin.setAddressLine(request.getAddressLine());
        origin.setLandmark(request.getLandmark());
        origin.setLocality(request.getLocality());
        origin.setCity(request.getCity());
        origin.setState(request.getState());
        origin.setPincode(request.getPincode());
        origin.setLatitude(request.getLatitude());
        origin.setLongitude(request.getLongitude());
    }

    private User getActiveAdmin(String email) {
        User admin = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated administrator not found."));
        if (admin.getRole() != Role.ADMIN
                || admin.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "An active administrator is required.");
        }
        return admin;
    }

    private User getActiveUser(Long userId, Role role) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> notFound("Account not found"));
        if (user.getRole() != role
                || user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "An active " + role.name().toLowerCase()
                            + " account is required.");
        }
        return user;
    }

    private TravelOriginChangeResponse toResponse(
            WorkerTravelOriginChangeRequest request,
            User workerUser) {
        return new TravelOriginChangeResponse(
                request.getRequestId(),
                request.getWorkerProfile().getWorkerProfileId(),
                workerUser.getFullName(),
                request.getAddressLine(),
                request.getLandmark(),
                request.getLocality(),
                request.getCity(),
                request.getState(),
                request.getPincode(),
                request.getLatitude(),
                request.getLongitude(),
                request.getProofDocument().getDocumentId(),
                request.getExplanation(),
                request.getStatus(),
                request.getRejectionReason(),
                request.getPreviousAddressLine(),
                request.getPreviousLocality(),
                request.getPreviousCity(),
                request.getPreviousState(),
                request.getPreviousPincode(),
                request.getPreviousLatitude(),
                request.getPreviousLongitude(),
                request.getDecidedBy() == null
                        ? null : request.getDecidedBy().getFullName(),
                request.getSubmittedAt(),
                request.getDecidedAt());
    }

    private String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
}
