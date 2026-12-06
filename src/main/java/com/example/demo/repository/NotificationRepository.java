package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Notification;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    List<Notification> findTop50ByRecipient_UserIdOrderByCreatedAtDesc(
            Long recipientUserId);

    List<Notification> findByRecipient_UserIdOrderByCreatedAtDesc(
            Long recipientUserId);

    long countByRecipient_UserIdAndReadFalse(Long recipientUserId);

    Optional<Notification> findByNotificationIdAndRecipient_UserId(
            Long notificationId,
            Long recipientUserId);

    boolean existsByEventKey(String eventKey);
}
