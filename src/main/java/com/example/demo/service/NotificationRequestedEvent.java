package com.example.demo.service;

import com.example.demo.entity.NotificationType;

public record NotificationRequestedEvent(
        Long recipientUserId,
        String title,
        String message,
        NotificationType type,
        String relatedType,
        Long relatedId,
        String eventKey) {
}
