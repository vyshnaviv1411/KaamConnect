package com.example.demo.service;

import java.util.List;

import com.example.demo.dto.NotificationResponse;

public interface NotificationService {

    List<NotificationResponse> getRecent(Long userId);

    List<NotificationResponse> getHistory(Long userId);

    long getUnreadCount(Long userId);

    NotificationResponse markRead(Long userId, Long notificationId);

    void markAllRead(Long userId);

    void createFromEvent(NotificationRequestedEvent event);
}
