package com.example.demo.service;

import java.util.List;
import java.util.ArrayList;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class NotificationWorkspaceApiService {

    private final RestClient backendRestClient;
    private final ObjectMapper objectMapper;

    public NotificationWorkspaceApiService(
            RestClient backendRestClient,
            ObjectMapper objectMapper) {
        this.backendRestClient = backendRestClient;
        this.objectMapper = objectMapper;
    }

    public List<JsonNode> getRecent(String jwt) {
        return getList(jwt, "/api/notifications");
    }

    public List<JsonNode> getHistory(String jwt) {
        return getList(jwt, "/api/notifications/history");
    }

    public long getUnreadCount(String jwt) {
        JsonNode response = get(jwt, "/api/notifications/unread-count");
        if (!response.isNumber()) {
            throw new IllegalStateException(
                    "The notification API returned an invalid unread count.");
        }
        return response.longValue();
    }

    public void markRead(String jwt, Long notificationId) {
        send(jwt, "/api/notifications/" + notificationId + "/read");
    }

    public void markAllRead(String jwt) {
        send(jwt, "/api/notifications/read-all");
    }

    private List<JsonNode> getList(String jwt, String endpoint) {
        JsonNode response = get(jwt, endpoint);
        if (!response.isArray()) {
            throw new IllegalStateException(
                    "The notification API returned an invalid list.");
        }
        List<JsonNode> items = new ArrayList<>();
        response.forEach(items::add);
        return items;
    }

    private JsonNode get(String jwt, String endpoint) {
        String response = backendRestClient.get()
                .uri(endpoint)
                .header(HttpHeaders.AUTHORIZATION, bearer(jwt))
                .retrieve()
                .body(String.class);
        return parse(response);
    }

    private void send(String jwt, String endpoint) {
        backendRestClient.method(HttpMethod.PATCH)
                .uri(endpoint)
                .header(HttpHeaders.AUTHORIZATION, bearer(jwt))
                .retrieve()
                .toBodilessEntity();
    }

    private String bearer(String jwt) {
        if (jwt == null || jwt.isBlank()) {
            throw new IllegalStateException(
                    "Your session has expired. Please log in again.");
        }
        return "Bearer " + jwt;
    }

    private JsonNode parse(String response) {
        if (response == null || response.isBlank()) {
            return objectMapper.createArrayNode();
        }
        try {
            return objectMapper.readTree(response);
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to read the notification API response.",
                    exception);
        }
    }
}
