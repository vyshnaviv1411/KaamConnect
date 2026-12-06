package com.example.demo.dto;

import java.time.LocalDateTime;

import com.example.demo.entity.NotificationType;

public record NotificationResponse(
        Long notificationId,
        String title,
        String message,
        NotificationType type,
        String relatedType,
        Long relatedId,
        boolean read,
        LocalDateTime createdAt,
        LocalDateTime readAt) {
}
