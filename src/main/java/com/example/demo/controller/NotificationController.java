package com.example.demo.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.NotificationResponse;
import com.example.demo.entity.User;
import com.example.demo.service.NotificationService;
import com.example.demo.service.UserService;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserService userService;

    public NotificationController(
            NotificationService notificationService,
            UserService userService) {
        this.notificationService = notificationService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> recent(
            Authentication authentication) {
        return ResponseEntity.ok(
                notificationService.getRecent(userId(authentication)));
    }

    @GetMapping("/history")
    public ResponseEntity<List<NotificationResponse>> history(
            Authentication authentication) {
        return ResponseEntity.ok(
                notificationService.getHistory(userId(authentication)));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Long> unreadCount(Authentication authentication) {
        return ResponseEntity.ok(
                notificationService.getUnreadCount(userId(authentication)));
    }

    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<NotificationResponse> markRead(
            Authentication authentication,
            @PathVariable Long notificationId) {
        return ResponseEntity.ok(notificationService.markRead(
                userId(authentication), notificationId));
    }

    @PatchMapping("/read-all")
    public ResponseEntity<Void> markAllRead(Authentication authentication) {
        notificationService.markAllRead(userId(authentication));
        return ResponseEntity.noContent().build();
    }

    private Long userId(Authentication authentication) {
        User user = userService.getUserByEmail(authentication.getName())
                .orElseThrow(() -> new org.springframework.web.server
                        .ResponseStatusException(
                                org.springframework.http.HttpStatus.UNAUTHORIZED,
                                "Authenticated user not found."));
        return user.getUserId();
    }
}
