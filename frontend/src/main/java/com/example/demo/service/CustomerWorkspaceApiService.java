
package com.example.demo.service;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import org.springframework.web.util.UriComponentsBuilder;
@Service
public class CustomerWorkspaceApiService {

    private final RestClient backendRestClient;
    private final ObjectMapper objectMapper;

    public CustomerWorkspaceApiService(
            RestClient backendRestClient,
            ObjectMapper objectMapper) {

        this.backendRestClient = backendRestClient;
        this.objectMapper = objectMapper;
    }

    private RestClient.RequestHeadersSpec<?> authenticatedGet(
            String jwt,
            String endpoint) {

        return backendRestClient.get()
                .uri(endpoint)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt);
    }

    private JsonNode get(String jwt, String endpoint) {

        String response = authenticatedGet(jwt, endpoint)
                .retrieve()
                .body(String.class);

        return parse(response);
    }

    private JsonNode send(
            String jwt,
            String endpoint,
            org.springframework.http.HttpMethod method,
            Object body) {

        String response = backendRestClient.method(method)
                .uri(endpoint)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(String.class);

        return parse(response);
    }

    private JsonNode parse(String response) {

        if (response == null || response.isBlank()) {
            return objectMapper.createObjectNode();
        }

        try {
            return objectMapper.readTree(response);
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to read the response from KaamConnect.",
                    exception
            );
        }
    }

    // ---------------------------------------------------------
    // PROFILE
    // ---------------------------------------------------------

    public JsonNode getUserProfile(String jwt) {
        return get(jwt, "/api/users/me");
    }

    public JsonNode getCustomerProfile(String jwt) {
        return get(jwt, "/api/customer/profile");
    }

    public JsonNode updateUserProfile(
            String jwt,
            String fullName,
            String phone) {

        return send(
                jwt,
                "/api/users/me",
                org.springframework.http.HttpMethod.PUT,
                Map.of(
                        "fullName", fullName,
                        "phone", phone
                )
        );
    }

    public JsonNode updateLanguage(
            String jwt,
            String preferredLanguage) {

        return send(
                jwt,
                "/api/customer/profile",
                org.springframework.http.HttpMethod.PUT,
                Map.of("preferredLanguage", preferredLanguage)
        );
    }

    // ---------------------------------------------------------
    // PROFILE PHOTO
    // ---------------------------------------------------------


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
    fileHeaders.setContentType(
            MediaType.parseMediaType(contentType)
    );

    HttpEntity<ByteArrayResource> filePart =
            new HttpEntity<>(resource, fileHeaders);

    MultiValueMap<String, Object> parts =
            new LinkedMultiValueMap<>();

    parts.add("file", filePart);

    String response = backendRestClient.post()
            .uri("/api/customer/profile/photo")
            .header(
                    HttpHeaders.AUTHORIZATION,
                    "Bearer " + jwt
            )
            .contentType(MediaType.MULTIPART_FORM_DATA)
            .body(parts)
            .retrieve()
            .body(String.class);

    return parse(response);
}

    public ResponseEntity<byte[]> getProfilePhoto(String jwt) {

        return backendRestClient.get()
                .uri("/api/customer/profile/photo")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt)
                .retrieve()
                .toEntity(byte[].class);
    }

    public void deleteProfilePhoto(String jwt) {

        backendRestClient.delete()
                .uri("/api/customer/profile/photo")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt)
                .retrieve()
                .toBodilessEntity();
    }

    // ---------------------------------------------------------
    // SAVED ADDRESSES
    // ---------------------------------------------------------

    public List<JsonNode> getAddresses(String jwt) {

        JsonNode response = get(
                jwt,
                "/api/customer/addresses"
        );

        if (!response.isArray()) {
            return List.of();
        }

        return objectMapper.convertValue(
                response,
                objectMapper.getTypeFactory()
                        .constructCollectionType(
                                List.class,
                                JsonNode.class
                        )
        );
    }

    public JsonNode addAddress(
            String jwt,
            Map<String, Object> address) {

        return send(
                jwt,
                "/api/customer/addresses",
                org.springframework.http.HttpMethod.POST,
                address
        );
    }

    public JsonNode updateAddress(
            String jwt,
            Long addressId,
            Map<String, Object> address) {

        return send(
                jwt,
                "/api/customer/addresses/" + addressId,
                org.springframework.http.HttpMethod.PUT,
                address
        );
    }

    public void deleteAddress(
            String jwt,
            Long addressId) {

        backendRestClient.delete()
                .uri("/api/customer/addresses/" + addressId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt)
                .retrieve()
                .toBodilessEntity();
    }

    public JsonNode setDefaultAddress(
            String jwt,
            Long addressId) {

        return send(
                jwt,
                "/api/customer/addresses/" + addressId + "/default",
                org.springframework.http.HttpMethod.PATCH,
                Map.of()
        );
    }

    // ---------------------------------------------------------
    // SERVICE LOCATION
    // ---------------------------------------------------------

    public JsonNode getServiceLocation(String jwt) {

        return get(
                jwt,
                "/api/customer/service-location"
        );
    }


public JsonNode selectServiceLocation(
        String jwt,
        Long addressId) {

    String response = backendRestClient.patch()
            .uri("/api/customer/service-location/" + addressId)
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt)
            .retrieve()
            .body(String.class);

    return parse(response);
}

    

    // ---------------------------------------------------------
    // SERVICE CATALOGUE
    // ---------------------------------------------------------

    public List<JsonNode> getServiceCategories(String jwt) {

        JsonNode response = get(
                jwt,
                "/api/customer/catalog/categories"
        );

        if (!response.isArray()) {
            return List.of();
        }

        return objectMapper.convertValue(
                response,
                objectMapper.getTypeFactory()
                        .constructCollectionType(
                                List.class,
                                JsonNode.class
                        )
        );
    }

    public List<JsonNode> getServiceSpecialisations(
            String jwt,
            Long categoryId) {

        JsonNode response = get(
                jwt,
                "/api/customer/catalog/categories/"
                        + categoryId
                        + "/specialisations"
        );

        if (!response.isArray()) {
            return List.of();
        }

        return objectMapper.convertValue(
                response,
                objectMapper.getTypeFactory()
                        .constructCollectionType(
                                List.class,
                                JsonNode.class
                        )
        );
    }
    
    public JsonNode getServiceSpecialisationById(
            String jwt,
            Long specialisationId) {

        return get(
                jwt,
                "/api/customer/catalog/specialisations/" + specialisationId
        );
    }

    public JsonNode discoverProfessionals(
            String jwt,
            Long specialisationId,
            LocalDate date,
            Integer minExperience,
            Integer maxExperience,
            Boolean availableOnly,
            String sortBy,
            Integer page,
            Integer size) {

        UriComponentsBuilder builder = UriComponentsBuilder
                .fromPath("/api/customer/discovery/workers")
                .queryParam("specialisationId", specialisationId)
                .queryParam("date", date)
                .queryParam("sortBy", sortBy)
                .queryParam("page", page)
                .queryParam("size", size);

        if (minExperience != null) {
            builder.queryParam("minExperience", minExperience);
        }

        if (maxExperience != null) {
            builder.queryParam("maxExperience", maxExperience);
        }

        if (availableOnly != null) {
            builder.queryParam("availableOnly", availableOnly);
        }

        String endpoint = builder.build()
                .encode()
                .toUriString();

        String response = backendRestClient.get()
                .uri(endpoint)
                .header(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer " + jwt
                )
                .retrieve()
                .body(String.class);

        return parse(response);
        }
    
    // ---------------------------------------------------------
    // NOTIFICATION PREFERENCES
    // ---------------------------------------------------------

    public JsonNode getNotificationPreferences(String jwt) {

        return get(
                jwt,
                "/api/customer/notification-preferences"
        );
    }

    public JsonNode updateNotificationPreferences(
            String jwt,
            boolean bookingUpdates,
            boolean quotationUpdates,
            boolean promotionalUpdates) {

        return send(
                jwt,
                "/api/customer/notification-preferences",
                org.springframework.http.HttpMethod.PUT,
                Map.of(
                        "bookingUpdates", bookingUpdates,
                        "quotationUpdates", quotationUpdates,
                        "promotionalUpdates", promotionalUpdates
                )
        );
    }

    // ---------------------------------------------------------
    // ACCOUNT
    // ---------------------------------------------------------

    public JsonNode getAccount(String jwt) {

        return get(jwt, "/api/customer/account");
    }

    public JsonNode deactivateAccount(
            String jwt,
            String password) {

        return send(
                jwt,
                "/api/customer/account/deactivate",
                org.springframework.http.HttpMethod.PATCH,
                Map.of("password", password)
        );
    }
}
