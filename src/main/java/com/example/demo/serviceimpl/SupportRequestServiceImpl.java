package com.example.demo.serviceimpl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.SupportRequestDecision;
import com.example.demo.dto.SupportRequestResponse;
import com.example.demo.dto.SupportRequestSubmission;
import com.example.demo.entity.AccountStatus;
import com.example.demo.entity.NotificationType;
import com.example.demo.entity.Role;
import com.example.demo.entity.SupportRequest;
import com.example.demo.entity.SupportRequestStatus;
import com.example.demo.entity.User;
import com.example.demo.repository.SupportRequestRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.NotificationEventPublisher;
import com.example.demo.service.SupportRequestService;

@Service
@Transactional
public class SupportRequestServiceImpl implements SupportRequestService {

    private static final Set<String> CATEGORIES = Set.of(
            "ACCOUNT", "BOOKING", "PAYMENT", "VERIFICATION",
            "TECHNICAL", "OTHER");

    private final SupportRequestRepository supportRepository;
    private final UserRepository userRepository;
    private final NotificationEventPublisher notificationEvents;

    public SupportRequestServiceImpl(
            SupportRequestRepository supportRepository,
            UserRepository userRepository,
            NotificationEventPublisher notificationEvents) {
        this.supportRepository = supportRepository;
        this.userRepository = userRepository;
        this.notificationEvents = notificationEvents;
    }

    @Override
    public SupportRequestResponse submit(
            Long userId,
            SupportRequestSubmission submission) {
        User user = activeUser(userId);
        if (user.getRole() != Role.CUSTOMER
                && user.getRole() != Role.WORKER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only Customers and Workers can submit support requests.");
        }
        if (submission == null
                || submission.category() == null
                || !CATEGORIES.contains(submission.category().trim().toUpperCase())
                || blankOrLong(submission.subject(), 150)
                || blankOrLong(submission.description(), 3000)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Choose a support category and provide a subject and description.");
        }

        SupportRequest request = new SupportRequest();
        request.setRequester(user);
        request.setCategory(submission.category().trim().toUpperCase());
        request.setSubject(submission.subject().trim());
        request.setDescription(submission.description().trim());
        SupportRequest saved = supportRepository.saveAndFlush(request);

        for (User admin : userRepository.findAllByRole(Role.ADMIN)) {
            notificationEvents.publish(
                    admin.getUserId(),
                    "New assistance request",
                    user.getFullName() + " opened a "
                            + saved.getCategory().toLowerCase()
                            + " support request.",
                    NotificationType.ACCOUNT,
                    "SUPPORT_REQUEST",
                    saved.getSupportRequestId(),
                    "support:" + saved.getSupportRequestId()
                            + ":created:admin:" + admin.getUserId());
        }
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupportRequestResponse> getMine(Long userId) {
        activeUser(userId);
        return supportRepository
                .findByRequester_UserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupportRequestResponse> getAdminQueue(
            SupportRequestStatus status,
            Role requesterRole) {
        if (requesterRole != null
                && requesterRole != Role.CUSTOMER
                && requesterRole != Role.WORKER) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Support requests can be filtered by Customer or Worker.");
        }
        List<SupportRequest> requests = status == null
                ? supportRepository.findAllByOrderByCreatedAtDesc()
                : supportRepository.findByStatusOrderByCreatedAtDesc(status);
        if (requesterRole != null) {
            requests = requests.stream()
                    .filter(request -> request.getRequester().getRole()
                            == requesterRole)
                    .toList();
        }
        return requests.stream().map(this::toResponse).toList();
    }

    @Override
    public SupportRequestResponse decide(
            Long adminUserId,
            Long supportRequestId,
            SupportRequestDecision decision) {
        User admin = activeUser(adminUserId);
        if (admin.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Admin access is required.");
        }
        if (decision == null
                || decision.status() == null
                || decision.status() == SupportRequestStatus.OPEN
                || blankOrLong(decision.adminResponse(), 3000)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Choose a valid status and provide an Admin response.");
        }
        SupportRequest request = supportRepository.findById(supportRequestId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Support request not found."));
        if (request.getStatus() == SupportRequestStatus.RESOLVED
                || request.getStatus() == SupportRequestStatus.CLOSED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This support request is already closed.");
        }
        request.setStatus(decision.status());
        request.setAdminResponse(decision.adminResponse().trim());
        request.setRespondedBy(admin);
        request.setRespondedAt(LocalDateTime.now());
        SupportRequest saved = supportRepository.saveAndFlush(request);
        notificationEvents.publish(
                saved.getRequester().getUserId(),
                "Assistance request updated",
                "Your support request #" + saved.getSupportRequestId()
                        + " is now " + saved.getStatus().name().toLowerCase()
                        + ".",
                NotificationType.ACCOUNT,
                "SUPPORT_REQUEST",
                saved.getSupportRequestId(),
                "support:" + saved.getSupportRequestId() + ":"
                        + saved.getStatus().name().toLowerCase());
        return toResponse(saved);
    }

    private User activeUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated user no longer exists."));
        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "An active account is required.");
        }
        return user;
    }

    private boolean blankOrLong(String value, int maxLength) {
        return value == null || value.isBlank()
                || value.trim().length() > maxLength;
    }

    private SupportRequestResponse toResponse(SupportRequest request) {
        User user = request.getRequester();
        return new SupportRequestResponse(
                request.getSupportRequestId(),
                user.getUserId(),
                user.getFullName(),
                user.getRole(),
                request.getCategory(),
                request.getSubject(),
                request.getDescription(),
                request.getStatus(),
                request.getAdminResponse(),
                request.getRespondedBy() == null
                        ? null : request.getRespondedBy().getFullName(),
                request.getRespondedAt(),
                request.getCreatedAt(),
                request.getUpdatedAt());
    }
}
