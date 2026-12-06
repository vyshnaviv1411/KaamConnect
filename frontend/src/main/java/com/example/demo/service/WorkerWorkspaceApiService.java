package com.example.demo.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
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
public class WorkerWorkspaceApiService {

    private final RestClient backendRestClient;
    private final ObjectMapper objectMapper;

    public WorkerWorkspaceApiService(
            RestClient backendRestClient,
            ObjectMapper objectMapper) {
        this.backendRestClient = backendRestClient;
        this.objectMapper = objectMapper;
    }

    private JsonNode get(String jwt, String endpoint) {
        String response = backendRestClient.get()
                .uri(endpoint)
                .header(HttpHeaders.AUTHORIZATION, bearer(jwt))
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
                .header(HttpHeaders.AUTHORIZATION, bearer(jwt))
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(String.class);
        return parse(response);
    }

    private void sendWithoutBody(
            String jwt,
            String endpoint,
            org.springframework.http.HttpMethod method) {
        backendRestClient.method(method)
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
            return objectMapper.createObjectNode();
        }
        try {
            return objectMapper.readTree(response);
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to read the Worker API response.", exception);
        }
    }

    private List<JsonNode> getList(String jwt, String endpoint) {
        JsonNode response = get(jwt, endpoint);
        if (!response.isArray()) {
            throw new IllegalStateException(
                    "The Worker API returned an invalid list response.");
        }
        List<JsonNode> items = new ArrayList<>();
        response.forEach(items::add);
        return items;
    }

    public JsonNode getUserProfile(String jwt) {
        return get(jwt, "/api/users/me");
    }

    public JsonNode updateUserProfile(
            String jwt,
            Map<String, Object> request) {
        return send(jwt, "/api/users/me",
                org.springframework.http.HttpMethod.PUT, request);
    }

    public JsonNode getWorkerProfile(String jwt) {
        return get(jwt, "/api/worker/profile");
    }

    public JsonNode getDashboardStatistics(String jwt) {
        return get(jwt, "/api/worker/dashboard/statistics");
    }

    public JsonNode updateWorkerProfile(
            String jwt,
            Map<String, Object> request) {
        return send(jwt, "/api/worker/profile",
                org.springframework.http.HttpMethod.PUT, request);
    }

    public JsonNode addSkill(String jwt, Map<String, Object> request) {
        return send(jwt, "/api/worker/profile/skills",
                org.springframework.http.HttpMethod.POST, request);
    }

    public JsonNode deleteSkill(String jwt, Long skillId) {
        return send(jwt, "/api/worker/profile/skills/" + skillId,
                org.springframework.http.HttpMethod.DELETE, Map.of());
    }

    public JsonNode addQualification(
            String jwt,
            Map<String, Object> request) {
        return send(jwt, "/api/worker/profile/qualifications",
                org.springframework.http.HttpMethod.POST, request);
    }

    public JsonNode deleteQualification(String jwt, Long qualificationId) {
        return send(jwt,
                "/api/worker/profile/qualifications/" + qualificationId,
                org.springframework.http.HttpMethod.DELETE, Map.of());
    }

    public JsonNode uploadProfilePhoto(
            String jwt,
            byte[] bytes,
            String filename,
            String contentType) {
        MultiValueMap<String, Object> parts = new LinkedMultiValueMap<>();
        parts.add("file", filePart(bytes, filename, contentType));
        return postMultipart(jwt, "/api/worker/profile/photo", parts);
    }

    public ResponseEntity<byte[]> getProfilePhoto(String jwt) {
        return backendRestClient.get()
                .uri("/api/worker/profile/photo")
                .header(HttpHeaders.AUTHORIZATION, bearer(jwt))
                .retrieve()
                .toEntity(byte[].class);
    }

    public void deleteProfilePhoto(String jwt) {
        sendWithoutBody(jwt, "/api/worker/profile/photo",
                org.springframework.http.HttpMethod.DELETE);
    }

    public List<JsonNode> getServiceCategories(String jwt) {
        return getList(jwt, "/api/worker/catalog/categories");
    }

    public List<JsonNode> getServiceSpecialisations(
            String jwt,
            Long categoryId) {
        return getList(jwt, "/api/worker/catalog/categories/"
                + categoryId + "/specialisations");
    }

    public List<JsonNode> getServices(String jwt) {
        return getList(jwt, "/api/worker/services");
    }

    public List<JsonNode> getActiveServices(String jwt) {
        return getList(jwt, "/api/worker/services/active");
    }

    public JsonNode getWorkerBookingRequests(
            String jwt,
            int page,
            int size) {
        String endpoint = UriComponentsBuilder
                .fromPath("/api/worker/bookings/requests")
                .queryParam("page", page)
                .queryParam("size", size)
                .build()
                .encode()
                .toUriString();
        return get(jwt, endpoint);
    }

    public JsonNode getWorkerBookings(
            String jwt,
            int page,
            int size) {
        String endpoint = UriComponentsBuilder
                .fromPath("/api/worker/bookings")
                .queryParam("page", page)
                .queryParam("size", size)
                .build()
                .encode()
                .toUriString();
        return get(jwt, endpoint);
    }

    public JsonNode getWorkerBookingDetails(String jwt, Long bookingId) {
        return get(jwt, "/api/worker/bookings/" + bookingId);
    }

    public JsonNode updateWorkerContactSharingConsent(
            String jwt, Long bookingId, boolean consent) {
        return send(jwt,
                "/api/worker/bookings/" + bookingId
                        + "/contact-sharing-consent",
                org.springframework.http.HttpMethod.PATCH,
                Map.of("consent", consent));
    }

    public JsonNode getWorkerInspections(
            String jwt,
            int page,
            int size) {
        String endpoint = UriComponentsBuilder
                .fromPath("/api/worker/inspections")
                .queryParam("page", page)
                .queryParam("size", size)
                .build()
                .encode()
                .toUriString();
        return get(jwt, endpoint);
    }

    public JsonNode createWorkerInspection(String jwt, Long bookingId) {
        return send(jwt, "/api/worker/inspections/bookings/" + bookingId,
                org.springframework.http.HttpMethod.POST, Map.of());
    }

    public JsonNode getWorkerInspection(String jwt, Long inspectionId) {
        return get(jwt, "/api/worker/inspections/" + inspectionId);
    }

    public JsonNode startWorkerInspection(String jwt, Long inspectionId) {
        return send(jwt, "/api/worker/inspections/" + inspectionId + "/start",
                org.springframework.http.HttpMethod.PATCH, Map.of());
    }

    public JsonNode completeWorkerInspection(
            String jwt,
            Long inspectionId,
            Map<String, Object> request) {
        return send(jwt,
                "/api/worker/inspections/" + inspectionId + "/complete",
                org.springframework.http.HttpMethod.PATCH, request);
    }

    public List<JsonNode> getWorkerQuotations(String jwt) {
        return getList(jwt, "/api/worker/quotations");
    }

    public JsonNode createWorkerQuotationDraft(
            String jwt,
            Long inspectionId,
            Map<String, Object> request) {
        return send(jwt,
                "/api/worker/inspections/" + inspectionId + "/quotations",
                org.springframework.http.HttpMethod.POST, request);
    }

    public JsonNode getWorkerQuotation(String jwt, Long quotationId) {
        return get(jwt, "/api/worker/quotations/" + quotationId);
    }

    public JsonNode updateWorkerQuotationDraft(
            String jwt,
            Long quotationId,
            Map<String, Object> request) {
        return send(jwt, "/api/worker/quotations/" + quotationId,
                org.springframework.http.HttpMethod.PUT, request);
    }

    public JsonNode submitWorkerQuotation(String jwt, Long quotationId) {
        return send(jwt, "/api/worker/quotations/" + quotationId + "/submit",
                org.springframework.http.HttpMethod.POST, Map.of());
    }

    public JsonNode createWorkerQuotationRevision(
            String jwt,
            Long quotationId,
            Map<String, Object> request) {
        return send(jwt,
                "/api/worker/quotations/" + quotationId + "/revisions",
                org.springframework.http.HttpMethod.POST, request);
    }

    public List<JsonNode> getWorkerJobs(String jwt) {
        return getList(jwt, "/api/worker/jobs");
    }

    public JsonNode createWorkerJob(String jwt, Long quotationId) {
        return send(jwt, "/api/worker/jobs/quotations/" + quotationId,
                org.springframework.http.HttpMethod.POST, Map.of());
    }

    public JsonNode getWorkerJob(String jwt, Long jobId) {
        return get(jwt, "/api/worker/jobs/" + jobId);
    }

    public List<JsonNode> getWorkerJobProgress(String jwt, Long jobId) {
        return getList(jwt, "/api/worker/jobs/" + jobId + "/progress");
    }

    public JsonNode startWorkerJob(String jwt, Long jobId) {
        return send(jwt, "/api/worker/jobs/" + jobId + "/start",
                org.springframework.http.HttpMethod.PATCH, Map.of());
    }

    public JsonNode requestWorkerJobCompletion(String jwt, Long jobId) {
        return send(jwt,
                "/api/worker/jobs/" + jobId + "/request-completion",
                org.springframework.http.HttpMethod.PATCH, Map.of());
    }

    public JsonNode verifyWorkerJobOtp(
            String jwt,
            Long jobId,
            String otp) {
        return send(jwt, "/api/worker/jobs/" + jobId + "/verify-otp",
                org.springframework.http.HttpMethod.POST, Map.of("otp", otp));
    }

    public JsonNode confirmWorkerJobPayment(
            String jwt,
            Long jobId,
            Map<String, Object> request) {
        return send(jwt,
                "/api/worker/jobs/" + jobId + "/payment-confirmation",
                org.springframework.http.HttpMethod.POST, request);
    }

    public JsonNode getWorkerInspectionFeePayment(
            String jwt,
            Long bookingId) {
        return get(jwt,
                "/api/worker/jobs/bookings/" + bookingId
                        + "/inspection-fee-payment");
    }

    public JsonNode confirmWorkerInspectionFeePayment(
            String jwt,
            Long bookingId,
            Map<String, Object> request) {
        return send(jwt,
                "/api/worker/jobs/bookings/" + bookingId
                        + "/inspection-fee-payment",
                org.springframework.http.HttpMethod.POST, request);
    }

    public List<JsonNode> getWorkerOpportunities(String jwt) {
        return getList(jwt, "/api/worker/opportunities");
    }

    public JsonNode getWorkerOpportunity(String jwt, Long opportunityId) {
        return get(jwt, "/api/worker/opportunities/" + opportunityId);
    }

    public JsonNode expressWorkerOpportunityInterest(
            String jwt,
            Long opportunityId,
            Map<String, Object> request) {
        return send(jwt,
                "/api/worker/opportunities/" + opportunityId + "/interest",
                org.springframework.http.HttpMethod.POST, request);
    }

    public List<JsonNode> getWorkerInterests(String jwt) {
        return getList(jwt, "/api/worker/opportunities/my-interests");
    }

    public List<JsonNode> getWorkerReviews(String jwt) {
        return getList(jwt, "/api/worker/reviews");
    }

    public List<JsonNode> getWorkerComplaints(String jwt) {
        return getList(jwt, "/api/worker/complaints");
    }

    public JsonNode createWorkerComplaint(
            String jwt,
            Long jobId,
            Map<String, Object> request) {
        return send(jwt, "/api/worker/complaints/jobs/" + jobId,
                org.springframework.http.HttpMethod.POST, request);
    }

    public JsonNode acceptWorkerBooking(String jwt, Long bookingId) {
        String response = backendRestClient.post()
                .uri("/api/worker/bookings/" + bookingId + "/accept")
                .header(HttpHeaders.AUTHORIZATION, bearer(jwt))
                .retrieve()
                .body(String.class);
        return parse(response);
    }

    public JsonNode rejectWorkerBooking(
            String jwt,
            Long bookingId,
            String reason) {
        return send(jwt, "/api/worker/bookings/" + bookingId + "/reject",
                org.springframework.http.HttpMethod.POST,
                Map.of("rejectionReason", reason));
    }

    public JsonNode cancelWorkerBooking(
            String jwt,
            Long bookingId,
            String reason) {
        return send(jwt, "/api/worker/bookings/" + bookingId + "/cancel",
                org.springframework.http.HttpMethod.POST,
                Map.of("cancellationReason", reason));
    }

    public JsonNode requestWorkerBookingReschedule(
            String jwt,
            Long bookingId,
            Map<String, Object> request) {
        return send(jwt, "/api/worker/bookings/" + bookingId + "/reschedule",
                org.springframework.http.HttpMethod.POST, request);
    }

    public JsonNode respondToCustomerBookingReschedule(
            String jwt,
            Long bookingId,
            Map<String, Object> request) {
        return send(jwt,
                "/api/worker/bookings/" + bookingId + "/reschedule/respond",
                org.springframework.http.HttpMethod.PATCH, request);
    }

    public JsonNode addService(String jwt, Long specialisationId) {
        String response = backendRestClient.post()
                .uri("/api/worker/services/" + specialisationId)
                .header(HttpHeaders.AUTHORIZATION, bearer(jwt))
                .retrieve()
                .body(String.class);
        return parse(response);
    }

    public JsonNode deactivateService(String jwt, Long mappingId) {
        return send(jwt, "/api/worker/services/" + mappingId
                        + "/deactivate",
                org.springframework.http.HttpMethod.PATCH, Map.of());
    }

    public JsonNode reactivateService(String jwt, Long mappingId) {
        return send(jwt, "/api/worker/services/" + mappingId
                        + "/reactivate",
                org.springframework.http.HttpMethod.PATCH, Map.of());
    }

    public List<JsonNode> getDocuments(String jwt) {
        return getList(jwt, "/api/worker/documents");
    }

    public JsonNode uploadDocument(
            String jwt,
            String documentType,
            byte[] bytes,
            String filename,
            String contentType,
            String description) {
        MultiValueMap<String, Object> parts = new LinkedMultiValueMap<>();
        parts.add("documentType", documentType);
        parts.add("file", filePart(bytes, filename, contentType));
        if (description != null && !description.isBlank()) {
            parts.add("description", description);
        }
        return postMultipart(jwt, "/api/worker/documents", parts);
    }

    public ResponseEntity<byte[]> downloadDocument(
            String jwt,
            Long documentId) {
        return backendRestClient.get()
                .uri("/api/worker/documents/" + documentId + "/download")
                .header(HttpHeaders.AUTHORIZATION, bearer(jwt))
                .retrieve()
                .toEntity(byte[].class);
    }

    public void deleteDocument(String jwt, Long documentId) {
        sendWithoutBody(jwt, "/api/worker/documents/" + documentId,
                org.springframework.http.HttpMethod.DELETE);
    }

    public List<JsonNode> getServiceAreas(String jwt) {
        return getList(jwt, "/api/worker/service-areas");
    }

    public JsonNode addServiceArea(
            String jwt,
            Map<String, Object> request) {
        return send(jwt, "/api/worker/service-areas",
                org.springframework.http.HttpMethod.POST, request);
    }

    public JsonNode updateServiceArea(
            String jwt,
            Long serviceAreaId,
            Map<String, Object> request) {
        return send(jwt, "/api/worker/service-areas/" + serviceAreaId,
                org.springframework.http.HttpMethod.PUT, request);
    }

    public JsonNode deactivateServiceArea(
            String jwt,
            Long serviceAreaId) {
        return send(jwt, "/api/worker/service-areas/" + serviceAreaId
                        + "/deactivate",
                org.springframework.http.HttpMethod.PATCH, Map.of());
    }

    public JsonNode reactivateServiceArea(
            String jwt,
            Long serviceAreaId) {
        return send(jwt, "/api/worker/service-areas/" + serviceAreaId
                        + "/reactivate",
                org.springframework.http.HttpMethod.PATCH, Map.of());
    }

    public JsonNode getTravelOrigin(String jwt) {
        return get(jwt, "/api/worker/travel-origin");
    }

    public JsonNode saveTravelOrigin(
            String jwt,
            Map<String, Object> request) {
        return send(jwt, "/api/worker/travel-origin",
                org.springframework.http.HttpMethod.PUT, request);
    }

    public JsonNode submitTravelOriginRequest(
            String jwt,
            Map<String, Object> request) {
        return send(jwt, "/api/worker/travel-origin/requests",
                org.springframework.http.HttpMethod.POST, request);
    }

    public List<JsonNode> getTravelOriginRequests(String jwt) {
        return getList(jwt, "/api/worker/travel-origin/requests");
    }

    public JsonNode getAvailabilityStatus(String jwt) {
        return get(jwt, "/api/worker/availability/status");
    }

    public JsonNode updateAvailabilityStatus(
            String jwt,
            boolean availableForWork) {
        return send(jwt, "/api/worker/availability/status",
                org.springframework.http.HttpMethod.PUT,
                Map.of("availableForWork", availableForWork));
    }

    public JsonNode getSlotSettings(String jwt) {
        return get(jwt, "/api/worker/availability/slot-settings");
    }

    public JsonNode updateSlotSettings(String jwt, int durationMinutes) {
        return send(jwt, "/api/worker/availability/slot-settings",
                org.springframework.http.HttpMethod.PUT,
                Map.of("appointmentDurationMinutes", durationMinutes));
    }

    public JsonNode getDailySlots(String jwt, LocalDate date) {
        String endpoint = UriComponentsBuilder
                .fromPath("/api/worker/availability/slots")
                .queryParam("date", date)
                .build()
                .encode()
                .toUriString();
        return get(jwt, endpoint);
    }

    public List<JsonNode> getWeeklySchedules(String jwt) {
        return getList(jwt, "/api/worker/availability/weekly-schedules");
    }

    public JsonNode addWeeklySchedule(
            String jwt,
            Map<String, Object> request) {
        return send(jwt, "/api/worker/availability/weekly-schedules",
                org.springframework.http.HttpMethod.POST, request);
    }

    public JsonNode updateWeeklySchedule(
            String jwt,
            Long scheduleId,
            Map<String, Object> request) {
        return send(jwt, "/api/worker/availability/weekly-schedules/"
                        + scheduleId,
                org.springframework.http.HttpMethod.PUT, request);
    }

    public JsonNode deactivateWeeklySchedule(
            String jwt,
            Long scheduleId) {
        return send(jwt, "/api/worker/availability/weekly-schedules/"
                        + scheduleId + "/deactivate",
                org.springframework.http.HttpMethod.PATCH, Map.of());
    }

    public JsonNode reactivateWeeklySchedule(
            String jwt,
            Long scheduleId) {
        return send(jwt, "/api/worker/availability/weekly-schedules/"
                        + scheduleId + "/reactivate",
                org.springframework.http.HttpMethod.PATCH, Map.of());
    }

    public List<JsonNode> getBlockedPeriods(String jwt) {
        return getList(jwt, "/api/worker/availability/blocked-periods");
    }

    public JsonNode addBlockedPeriod(
            String jwt,
            Map<String, Object> request) {
        return send(jwt, "/api/worker/availability/blocked-periods",
                org.springframework.http.HttpMethod.POST, request);
    }

    public JsonNode updateBlockedPeriod(
            String jwt,
            Long blockedPeriodId,
            Map<String, Object> request) {
        return send(jwt, "/api/worker/availability/blocked-periods/"
                        + blockedPeriodId,
                org.springframework.http.HttpMethod.PUT, request);
    }

    public JsonNode deactivateBlockedPeriod(
            String jwt,
            Long blockedPeriodId) {
        return send(jwt, "/api/worker/availability/blocked-periods/"
                        + blockedPeriodId + "/deactivate",
                org.springframework.http.HttpMethod.PATCH, Map.of());
    }

    private HttpEntity<ByteArrayResource> filePart(
            byte[] bytes,
            String filename,
            String contentType) {
        ByteArrayResource resource = new ByteArrayResource(bytes) {
            @Override
            public String getFilename() {
                return filename;
            }
        };
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(contentType));
        return new HttpEntity<>(resource, headers);
    }

    private JsonNode postMultipart(
            String jwt,
            String endpoint,
            MultiValueMap<String, Object> parts) {
        String response = backendRestClient.post()
                .uri(endpoint)
                .header(HttpHeaders.AUTHORIZATION, bearer(jwt))
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(parts)
                .retrieve()
                .body(String.class);
        return parse(response);
    }
}
