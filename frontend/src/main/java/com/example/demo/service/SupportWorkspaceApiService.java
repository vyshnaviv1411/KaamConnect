package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class SupportWorkspaceApiService {

    private final RestClient backendRestClient;
    private final ObjectMapper objectMapper;

    public SupportWorkspaceApiService(
            RestClient backendRestClient,
            ObjectMapper objectMapper) {
        this.backendRestClient = backendRestClient;
        this.objectMapper = objectMapper;
    }

    public List<JsonNode> getMine(String jwt) {
        return getList(jwt, "/api/support/mine");
    }

    public List<JsonNode> getAdminQueue(String jwt, String status, String role) {
        StringBuilder endpoint = new StringBuilder("/api/support/admin");
        boolean hasQuery = false;
        if (status != null && !status.isBlank()) {
            endpoint.append("?status=").append(status);
            hasQuery = true;
        }
        if (role != null && !role.isBlank()) {
            endpoint.append(hasQuery ? "&" : "?")
                    .append("role=").append(role);
        }
        return getList(jwt, endpoint.toString());
    }

    public void submit(String jwt, Map<String, Object> request) {
        backendRestClient.post()
                .uri("/api/support")
                .header(HttpHeaders.AUTHORIZATION, bearer(jwt))
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }

    public void decide(
            String jwt,
            Long requestId,
            Map<String, Object> decision) {
        backendRestClient.method(HttpMethod.PATCH)
                .uri("/api/support/admin/" + requestId)
                .header(HttpHeaders.AUTHORIZATION, bearer(jwt))
                .contentType(MediaType.APPLICATION_JSON)
                .body(decision)
                .retrieve()
                .toBodilessEntity();
    }

    private List<JsonNode> getList(String jwt, String endpoint) {
        String response = backendRestClient.get()
                .uri(endpoint)
                .header(HttpHeaders.AUTHORIZATION, bearer(jwt))
                .retrieve()
                .body(String.class);
        try {
            JsonNode root = objectMapper.readTree(response);
            if (!root.isArray()) {
                throw new IllegalStateException(
                        "The support API returned an invalid list.");
            }
            List<JsonNode> items = new ArrayList<>();
            root.forEach(items::add);
            return items;
        } catch (java.io.IOException exception) {
            throw new IllegalStateException(
                    "Unable to read the support API response.", exception);
        }
    }

    private String bearer(String jwt) {
        if (jwt == null || jwt.isBlank()) {
            throw new IllegalStateException(
                    "Your session has expired. Please log in again.");
        }
        return "Bearer " + jwt;
    }
}
