package com.example.demo.controller;

import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpSession;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestClientException;

import com.example.demo.service.NotificationWorkspaceApiService;
@Controller
public class NotificationWorkspaceController {

    private final NotificationWorkspaceApiService api;
    private final ObjectMapper objectMapper;

    public NotificationWorkspaceController(
            NotificationWorkspaceApiService api,
            ObjectMapper objectMapper) {
        this.api = api;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/notifications")
    public String history(HttpSession session, Model model) {
        String jwt = jwt(session);
        if (jwt == null) {
            return "redirect:/login";
        }
        model.addAttribute("role", session.getAttribute("KC_ROLE"));
        model.addAttribute("userName",
                session.getAttribute("KC_FULL_NAME"));
        model.addAttribute("userEmail", session.getAttribute("KC_EMAIL"));
        model.addAttribute("pageTitle", "Notifications");
        try {
            model.addAttribute(
                    "notifications",
                    api.getHistory(jwt).stream()
                            .map(this::toMap)
                            .toList());
            model.addAttribute("notificationsError", null);
        } catch (RestClientException | IllegalStateException exception) {
            model.addAttribute("notifications", List.of());
            model.addAttribute(
                    "notificationsError",
                    "Notifications could not be loaded. Please try again.");
        }
        return "notifications";
    }

    @GetMapping("/dashboard/notifications/api")
    @ResponseBody
    public ResponseEntity<?> recent(HttpSession session) {
        String jwt = jwt(session);
        if (jwt == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Your session has expired."));
        }
        try {
            return ResponseEntity.ok(Map.of(
                    "items", api.getRecent(jwt),
                    "unreadCount", api.getUnreadCount(jwt)));
        } catch (RestClientException | IllegalStateException exception) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("message",
                            "Notifications are temporarily unavailable."));
        }
    }

    @PostMapping("/dashboard/notifications/{notificationId}/read")
    @ResponseBody
    public ResponseEntity<?> markRead(
            @PathVariable Long notificationId,
            HttpSession session) {
        String jwt = jwt(session);
        if (jwt == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Your session has expired."));
        }
        try {
            api.markRead(jwt, notificationId);
            return ResponseEntity.noContent().build();
        } catch (RestClientException exception) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("message",
                            "The notification could not be updated."));
        }
    }

    @PostMapping("/dashboard/notifications/read-all")
    @ResponseBody
    public ResponseEntity<?> markAllRead(HttpSession session) {
        String jwt = jwt(session);
        if (jwt == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Your session has expired."));
        }
        try {
            api.markAllRead(jwt);
            return ResponseEntity.noContent().build();
        } catch (RestClientException exception) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("message",
                            "Notifications could not be updated."));
        }
    }

    private String jwt(HttpSession session) {
        Object value = session.getAttribute("KC_JWT");
        return value == null ? null : value.toString();
    }

    private Map<String, Object> toMap(JsonNode notification) {
        return objectMapper.convertValue(
                notification,
                new TypeReference<Map<String, Object>>() { });
    }
}
