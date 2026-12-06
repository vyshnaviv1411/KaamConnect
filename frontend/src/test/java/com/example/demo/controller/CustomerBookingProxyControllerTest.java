package com.example.demo.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.web.client.HttpClientErrorException;

import com.example.demo.service.AdminDashboardService;
import com.example.demo.service.AdminWorkspaceApiService;
import com.example.demo.service.CustomerWorkspaceApiService;
import com.example.demo.service.WorkerWorkspaceApiService;
import com.fasterxml.jackson.databind.ObjectMapper;

class CustomerBookingProxyControllerTest {

    private CustomerWorkspaceApiService customerApi;
    private DashboardController controller;
    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        customerApi = mock(CustomerWorkspaceApiService.class);
        controller = new DashboardController(
                mock(AdminDashboardService.class),
                mock(AdminWorkspaceApiService.class),
                customerApi,
                mock(WorkerWorkspaceApiService.class),
                new ObjectMapper());
        session = new MockHttpSession();
        session.setAttribute("KC_JWT", "customer-jwt");
    }

    @Test
    void inspectionFeeProxyPreservesBackendEligibilityFailure() {
        when(customerApi.getInspectionFeeQuote(
                "customer-jwt", 12L, 3L))
                .thenThrow(backendError(
                        HttpStatus.BAD_REQUEST,
                        "This professional has not configured a valid travel origin"));

        var response = controller.getCustomerInspectionFeeQuote(
                Map.of("workerProfileId", 12, "specialisationId", 3),
                session);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(
                "This professional has not configured a valid travel origin",
                ((Map<?, ?>) response.getBody()).get("message"));
    }

    @Test
    void bookingProxyPreservesBackendAvailabilityFailure() {
        Map<String, Object> request = Map.of(
                "workerProfileId", 12,
                "specialisationId", 3);
        when(customerApi.createCustomerBooking("customer-jwt", request))
                .thenThrow(backendError(
                        HttpStatus.CONFLICT,
                        "Worker already has a booking during the requested time slot."));

        var response = controller.createCustomerBooking(request, session);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(
                "Worker already has a booking during the requested time slot.",
                ((Map<?, ?>) response.getBody()).get("message"));
    }

    @Test
    void discoveryProxyPreservesBackendFailure() {
        LocalDate date = LocalDate.of(2026, 12, 4);
        when(customerApi.discoverProfessionals(
                "customer-jwt",
                5L,
                date,
                null,
                null,
                false,
                "LOCATION_RELEVANCE",
                0,
                6))
                .thenThrow(backendError(
                        HttpStatus.BAD_REQUEST,
                        "A service location is required for discovery."));

        var response = controller.discoverCustomerProfessionals(
                5L,
                date,
                null,
                null,
                false,
                "LOCATION_RELEVANCE",
                0,
                6,
                session);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(
                "A service location is required for discovery.",
                ((Map<?, ?>) response.getBody()).get("message"));
    }

    private HttpClientErrorException backendError(
            HttpStatus status,
            String message) {
        byte[] body = ("{\"status\":" + status.value()
                + ",\"message\":\"" + message + "\"}")
                .getBytes(StandardCharsets.UTF_8);
        return HttpClientErrorException.create(
                status,
                status.getReasonPhrase(),
                HttpHeaders.EMPTY,
                body,
                StandardCharsets.UTF_8);
    }
}
