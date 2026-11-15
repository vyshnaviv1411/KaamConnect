package com.example.demo.service;

import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class AuthApiService {

    private final RestClient backendRestClient;
    private final ObjectMapper objectMapper;

    public AuthApiService(
            RestClient backendRestClient,
            ObjectMapper objectMapper) {

        this.backendRestClient = backendRestClient;
        this.objectMapper = objectMapper;
    }

    public JsonNode register(
            String fullName,
            String email,
            String phone,
            String password,
            String role) {

        Map<String, Object> request = Map.of(
                "fullName", fullName,
                "email", email,
                "phone", phone,
                "password", password,
                "role", role
        );

        return post("/api/auth/register", request);
    }

    public JsonNode login(String email, String password) {

        Map<String, Object> request = Map.of(
                "email", email,
                "password", password
        );

        return post("/api/auth/login", request);
    }

    private JsonNode post(
            String endpoint,
            Map<String, Object> requestBody) {

        try {

            String responseBody = backendRestClient.post()
                    .uri(endpoint)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);

            return parseResponse(responseBody);

        } catch (RestClientResponseException exception) {

            String message = extractErrorMessage(
                    exception.getResponseBodyAsString()
            );

            throw new AuthApiException(
                    message,
                    exception.getStatusCode().value()
            );

        } catch (ResourceAccessException exception) {

            throw new AuthApiException(
                    "Unable to connect to KaamConnect services. Please try again.",
                    503
            );

        }
    }

    private JsonNode parseResponse(String responseBody) {

        if (responseBody == null || responseBody.isBlank()) {
            return objectMapper.createObjectNode();
        }

        try {

            return objectMapper.readTree(responseBody);

        } catch (Exception exception) {

            return objectMapper.getNodeFactory()
                    .textNode(responseBody);

        }
    }

    private String extractErrorMessage(String responseBody) {

        if (responseBody == null || responseBody.isBlank()) {
            return "Something went wrong. Please try again.";
        }

        try {

            JsonNode error = objectMapper.readTree(responseBody);

            if (error.isTextual()) {
                return error.asText();
            }

            String[] possibleFields = {
                    "detail",
                    "message",
                    "error",
                    "title"
            };

            for (String field : possibleFields) {

                JsonNode value = error.get(field);

                if (value != null && value.isTextual()) {
                    return value.asText();
                }
            }

            JsonNode errors = error.get("errors");

            if (errors != null && errors.isArray()
                    && !errors.isEmpty()) {

                JsonNode firstError = errors.get(0);

                if (firstError.isTextual()) {
                    return firstError.asText();
                }

                if (firstError.has("defaultMessage")) {
                    return firstError.get("defaultMessage").asText();
                }

                if (firstError.has("message")) {
                    return firstError.get("message").asText();
                }
            }

        } catch (Exception ignored) {

            // The backend may return plain text instead of JSON.

        }

        return responseBody;
    }
}