package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;
import java.net.URI;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class AdminWorkspaceApiService {

    private final RestClient backendRestClient;
    private final ObjectMapper objectMapper;

    public AdminWorkspaceApiService(
            RestClient backendRestClient,
            ObjectMapper objectMapper) {
        this.backendRestClient = backendRestClient;
        this.objectMapper = objectMapper;
    }

    public JsonNode get(String jwt, String endpoint) {
        String response = backendRestClient.get()
                .uri(URI.create(endpoint))
                .header(HttpHeaders.AUTHORIZATION, bearer(jwt))
                .retrieve()
                .body(String.class);
        return parse(response);
    }

    public JsonNode request(
            String jwt,
            String endpoint,
            HttpMethod method,
            Object body) {
        RestClient.RequestBodySpec request = backendRestClient.method(method)
                .uri(endpoint)
                .header(HttpHeaders.AUTHORIZATION, bearer(jwt));

        if (body != null) {
            request.contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                    .body(body);
        }

        return parse(request.retrieve().body(String.class));
    }

    public ResponseEntity<byte[]> getDocument(
            String jwt,
            String verificationType,
            Long documentId,
            boolean download) {
        String endpoint = "/api/admin/worker-verification/"
                + verificationType
                + "/documents/" + documentId
                + (download ? "/download" : "/preview");
        return backendRestClient.get()
                .uri(endpoint)
                .header(HttpHeaders.AUTHORIZATION, bearer(jwt))
                .retrieve()
                .toEntity(byte[].class);
    }

    public ResponseEntity<byte[]> getTravelOriginProof(
            String jwt,
            Long documentId) {
        return backendRestClient.get()
                .uri("/api/admin/travel-origin-requests/documents/"
                        + documentId + "/preview")
                .header(HttpHeaders.AUTHORIZATION, bearer(jwt))
                .retrieve()
                .toEntity(byte[].class);
    }

    public ResponseEntity<byte[]> getProfilePhoto(String jwt) {
        return backendRestClient.get()
                .uri("/api/admin/profile/photo")
                .header(HttpHeaders.AUTHORIZATION, bearer(jwt))
                .retrieve()
                .toEntity(byte[].class);
    }

    public JsonNode uploadProfilePhoto(
            String jwt,
            byte[] bytes,
            String filename,
            String contentType) {
        ByteArrayResource resource = new ByteArrayResource(bytes) {
            @Override
            public String getFilename() {
                return filename;
            }
        };
        HttpHeaders fileHeaders = new HttpHeaders();
        fileHeaders.setContentType(MediaType.parseMediaType(contentType));
        HttpEntity<ByteArrayResource> filePart =
                new HttpEntity<>(resource, fileHeaders);
        MultiValueMap<String, Object> parts = new LinkedMultiValueMap<>();
        parts.add("file", filePart);

        String response = backendRestClient.post()
                .uri("/api/admin/profile/photo")
                .header(HttpHeaders.AUTHORIZATION, bearer(jwt))
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(parts)
                .retrieve()
                .body(String.class);
        return parse(response);
    }

    public void deleteProfilePhoto(String jwt) {
        backendRestClient.delete()
                .uri("/api/admin/profile/photo")
                .header(HttpHeaders.AUTHORIZATION, bearer(jwt))
                .retrieve()
                .toBodilessEntity();
    }

    public String buildPageUri(
            String endpoint,
            MultiValueMap<String, String> parameters) {
        UriComponentsBuilder builder =
                UriComponentsBuilder.fromPath(endpoint);
        parameters.forEach((key, values) -> {
            if (values != null) {
                values.stream()
                        .filter(value -> value != null && !value.isBlank())
                        .forEach(value -> builder.queryParam(key, value));
            }
        });
        return builder.build().encode().toUriString();
    }

    public List<JsonNode> list(JsonNode response) {
        if (response == null || !response.isArray()) {
            throw new IllegalStateException(
                    "The Admin API returned an invalid list response.");
        }
        List<JsonNode> values = new ArrayList<>();
        response.forEach(values::add);
        return values;
    }

    private String bearer(String jwt) {
        if (jwt == null || jwt.isBlank()) {
            throw new IllegalStateException(
                    "Your Admin session has expired. Please sign in again.");
        }
        return "Bearer " + jwt;
    }

    private JsonNode parse(String response) {
        if (response == null || response.isBlank()) {
            return objectMapper.createObjectNode();
        }
        try {
            return objectMapper.readTree(response);
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to read the Admin API response.", exception);
        }
    }
}
