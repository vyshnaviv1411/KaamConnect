package com.example.demo.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import com.example.demo.entity.NotificationType;

@Component
public class NotificationEventPublisher {

    private final ApplicationEventPublisher eventPublisher;

    public NotificationEventPublisher(
            ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    public void publish(
            Long recipientUserId,
            String title,
            String message,
            NotificationType type,
            String relatedType,
            Long relatedId,
            String eventKey) {
        if (recipientUserId == null || eventKey == null || eventKey.isBlank()) {
            throw new IllegalArgumentException(
                    "A recipient and notification event key are required.");
        }
        eventPublisher.publishEvent(new NotificationRequestedEvent(
                recipientUserId,
                title,
                message,
                type,
                relatedType,
                relatedId,
                eventKey));
    }
}
