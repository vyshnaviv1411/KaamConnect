package com.example.demo.serviceimpl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import com.example.demo.dto.NotificationResponse;
import com.example.demo.entity.Notification;
import com.example.demo.entity.User;
import com.example.demo.repository.NotificationRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.NotificationRequestedEvent;
import com.example.demo.service.NotificationService;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationServiceImpl(
            NotificationRepository notificationRepository,
            UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> getRecent(Long userId) {
        requireUser(userId);
        return notificationRepository
                .findTop50ByRecipient_UserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> getHistory(Long userId) {
        requireUser(userId);
        return notificationRepository
                .findByRecipient_UserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        requireUser(userId);
        return notificationRepository.countByRecipient_UserIdAndReadFalse(userId);
    }

    @Override
    @Transactional
    public NotificationResponse markRead(Long userId, Long notificationId) {
        Notification notification = notificationRepository
                .findByNotificationIdAndRecipient_UserId(
                        notificationId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Notification not found."));
        if (!notification.isRead()) {
            notification.setRead(true);
            notification.setReadAt(LocalDateTime.now());
        }
        return toResponse(notificationRepository.save(notification));
    }

    @Override
    @Transactional
    public void markAllRead(Long userId) {
        requireUser(userId);
        notificationRepository
                .findByRecipient_UserIdOrderByCreatedAtDesc(userId)
                .stream()
                .filter(notification -> !notification.isRead())
                .forEach(notification -> {
                    notification.setRead(true);
                    notification.setReadAt(LocalDateTime.now());
                });
    }

    @Override
    @Transactional
    public void createFromEvent(NotificationRequestedEvent event) {
        if (notificationRepository.existsByEventKey(event.eventKey())) {
            return;
        }
        User recipient = userRepository.findById(event.recipientUserId())
                .orElseThrow(() -> new IllegalStateException(
                        "Notification recipient no longer exists."));
        Notification notification = new Notification();
        notification.setRecipient(recipient);
        notification.setTitle(event.title());
        notification.setMessage(event.message());
        notification.setType(event.type());
        notification.setRelatedType(event.relatedType());
        notification.setRelatedId(event.relatedId());
        notification.setEventKey(event.eventKey());
        notificationRepository.save(notification);
    }

    private User requireUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated user no longer exists."));
    }

    private NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(
                notification.getNotificationId(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getType(),
                notification.getRelatedType(),
                notification.getRelatedId(),
                notification.isRead(),
                notification.getCreatedAt(),
                notification.getReadAt());
    }
}
