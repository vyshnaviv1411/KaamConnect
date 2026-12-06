package com.example.demo.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.client.HttpClientErrorException;

import com.example.demo.service.AdminDashboardService;
import com.example.demo.service.AdminWorkspaceApiService;
import com.example.demo.service.CustomerWorkspaceApiService;
import com.example.demo.service.WorkerWorkspaceApiService;
import com.fasterxml.jackson.databind.ObjectMapper;

class WorkerDashboardControllerTest {

    private WorkerWorkspaceApiService workerApi;
    private DashboardController controller;
    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        workerApi = mock(WorkerWorkspaceApiService.class);
        controller = new DashboardController(
                mock(AdminDashboardService.class),
                mock(AdminWorkspaceApiService.class),
                mock(CustomerWorkspaceApiService.class),
                workerApi,
                new ObjectMapper());
        session = new MockHttpSession();
        session.setAttribute("KC_JWT", "worker-jwt");
    }

    @Test
    void availabilityTabLoadsBackendSchedulesAndRequestedSlotPreview() {
        LocalDate date = LocalDate.of(2026, 3, 15);
        when(workerApi.getWeeklySchedules("worker-jwt"))
                .thenReturn(List.of());
        when(workerApi.getBlockedPeriods("worker-jwt"))
                .thenReturn(List.of());
        when(workerApi.getAvailabilityStatus("worker-jwt"))
                .thenReturn(json("{\"availableForWork\":true}"));
        when(workerApi.getSlotSettings("worker-jwt"))
                .thenReturn(json("{\"appointmentDurationMinutes\":60}"));
        when(workerApi.getDailySlots("worker-jwt", date))
                .thenReturn(json("{\"availableForWork\":true,\"slots\":[]}"));
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.workerDashboard(
                "availability", date, 0, 0, 0, session, model);

        assertEquals("worker/dashboard", view);
        assertEquals(date, model.get("availabilityDate"));
        assertEquals(Boolean.TRUE, ((java.util.Map<?, ?>)
                model.get("workerAvailabilityStatus")).get("availableForWork"));
        assertFalse(model.containsAttribute("workerLoadError"));
        verify(workerApi).getDailySlots("worker-jwt", date);
    }

    @Test
    void missingSessionJwtShowsErrorWithoutCallingWorkerApi() {
        session.removeAttribute("KC_JWT");
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.workerDashboard(
                "profile", null, 0, 0, 0, session, model);

        assertEquals("worker/dashboard", view);
        assertTrue(model.containsAttribute("workerLoadError"));
        verifyNoInteractions(workerApi);
    }

    @Test
    void bookingTabLoadsRequestsAndHistoryUsingIndependentPages() {
        when(workerApi.getWorkerBookingRequests("worker-jwt", 1, 10))
                .thenReturn(json(
                        "{\"content\":[{\"bookingId\":11}],"
                                + "\"number\":1,\"totalPages\":2}"));
        when(workerApi.getWorkerBookings("worker-jwt", 2, 10))
                .thenReturn(json(
                        "{\"content\":[{\"bookingId\":22}],"
                                + "\"number\":2,\"totalPages\":3}"));
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.workerDashboard(
                "requests", null, 1, 2, 0, session, model);

        assertEquals("worker/dashboard", view);
        assertEquals(11, ((java.util.Map<?, ?>)
                ((List<?>) model.get("workerBookingRequests")).get(0))
                .get("bookingId"));
        assertEquals(22, ((java.util.Map<?, ?>)
                ((List<?>) model.get("workerBookingHistory")).get(0))
                .get("bookingId"));
        assertEquals(1, ((java.util.Map<?, ?>)
                model.get("workerRequestPage")).get("number"));
        assertEquals(2, ((java.util.Map<?, ?>)
                model.get("workerHistoryPage")).get("number"));
        verify(workerApi).getWorkerBookingRequests("worker-jwt", 1, 10);
        verify(workerApi).getWorkerBookings("worker-jwt", 2, 10);
    }

    @Test
    void inspectionTabLoadsBookingDetailsAndExcludesAlreadyInspectedBookings() {
        when(workerApi.getWorkerInspections("worker-jwt", 1, 10))
                .thenReturn(json(
                        "{\"content\":[{\"inspectionId\":31,"
                                + "\"bookingId\":11,"
                                + "\"inspectionStatus\":\"IN_PROGRESS\"}],"
                                + "\"number\":1,\"totalPages\":2}"));
        when(workerApi.getWorkerBookingDetails("worker-jwt", 11L))
                .thenReturn(json(
                        "{\"bookingId\":11,"
                                + "\"problemDescription\":\"Leaking tap\"}"));
        when(workerApi.getWorkerInspections("worker-jwt", 0, 50))
                .thenReturn(json(
                        "{\"content\":[{\"inspectionId\":31,"
                                + "\"bookingId\":11}]}"));
        when(workerApi.getWorkerBookings("worker-jwt", 0, 50))
                .thenReturn(json(
                        "{\"content\":["
                                + "{\"bookingId\":11,"
                                + "\"bookingStatus\":\"ACCEPTED\"},"
                                + "{\"bookingId\":22,"
                                + "\"bookingStatus\":\"ACCEPTED\"}]}"));
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.workerDashboard(
                "inspections", null, 0, 0, 1, session, model);

        assertEquals("worker/dashboard", view);
        Map<?, ?> inspection = (Map<?, ?>)
                ((List<?>) model.get("workerInspections")).get(0);
        assertEquals(
                "Leaking tap",
                ((Map<?, ?>) inspection.get("booking"))
                        .get("problemDescription"));
        assertEquals(
                22,
                ((Map<?, ?>) ((List<?>) model.get(
                        "workerEligibleBookings")).get(0)).get("bookingId"));
        verify(workerApi).getWorkerInspections("worker-jwt", 1, 10);
        verify(workerApi).getWorkerBookingDetails("worker-jwt", 11L);
    }

    @Test
    void inspection403NamesTheFailedOperationWithoutShowingFalseEmptyState() {
        when(workerApi.getWorkerInspections("worker-jwt", 0, 10))
                .thenThrow(HttpClientErrorException.create(
                        HttpStatus.FORBIDDEN,
                        "Forbidden",
                        HttpHeaders.EMPTY,
                        new byte[0],
                        java.nio.charset.StandardCharsets.UTF_8));
        when(workerApi.getWorkerInspections("worker-jwt", 0, 50))
                .thenReturn(json("{\"content\":[]}"));
        when(workerApi.getWorkerBookings("worker-jwt", 0, 50))
                .thenReturn(json("{\"content\":[]}"));
        ExtendedModelMap model = new ExtendedModelMap();

        controller.workerDashboard(
                "inspections", null, 0, 0, 0, session, model);

        assertTrue(((String) model.get("workerLoadError"))
                .contains("inspection history (HTTP 403)"));
        assertEquals(Boolean.FALSE,
                model.get("workerInspectionHistoryLoaded"));
    }

    @Test
    void quotation403NamesTheFailedOperationWithoutShowingFalseEmptyState() {
        when(workerApi.getWorkerQuotations("worker-jwt"))
                .thenThrow(HttpClientErrorException.create(
                        HttpStatus.FORBIDDEN,
                        "Forbidden",
                        HttpHeaders.EMPTY,
                        new byte[0],
                        java.nio.charset.StandardCharsets.UTF_8));
        ExtendedModelMap model = new ExtendedModelMap();

        controller.workerDashboard(
                "quotations", null, 0, 0, 0, session, model);

        assertTrue(((String) model.get("workerLoadError"))
                .contains("quotation history (HTTP 403)"));
        assertEquals(Boolean.FALSE,
                model.get("workerQuotationHistoryLoaded"));
    }

    @Test
    void activeJobs403DoesNotMarkTheEmptyStateAsLoaded() {
        when(workerApi.getWorkerJobs("worker-jwt"))
                .thenThrow(HttpClientErrorException.create(
                        HttpStatus.FORBIDDEN,
                        "Forbidden",
                        HttpHeaders.EMPTY,
                        new byte[0],
                        java.nio.charset.StandardCharsets.UTF_8));
        ExtendedModelMap model = new ExtendedModelMap();

        controller.workerDashboard(
                "active-jobs", null, 0, 0, 0, session, model);

        assertTrue(((String) model.get("workerLoadError"))
                .contains("active jobs (HTTP 403)"));
        assertEquals(Boolean.FALSE, model.get("workerJobsLoaded"));
    }

    @Test
    void activeJobsErrorIncludesTheBackendAuthorizationReason() {
        when(workerApi.getWorkerJobs("worker-jwt"))
                .thenThrow(HttpClientErrorException.create(
                        HttpStatus.FORBIDDEN,
                        "Forbidden",
                        HttpHeaders.EMPTY,
                        "{\"message\":\"Worker verification is required\"}"
                                .getBytes(java.nio.charset.StandardCharsets.UTF_8),
                        java.nio.charset.StandardCharsets.UTF_8));
        ExtendedModelMap model = new ExtendedModelMap();

        controller.workerDashboard(
                "active-jobs", null, 0, 0, 0, session, model);

        assertTrue(((String) model.get("workerLoadError"))
                .contains("Worker verification is required"));
    }

    @Test
    void activeJobsAreMarkedLoadedOnlyAfterJobsAndProgressLoad() {
        when(workerApi.getWorkerJobs("worker-jwt"))
                .thenReturn(List.of(json("{\"jobId\":41}")));
        when(workerApi.getWorkerJobProgress("worker-jwt", 41L))
                .thenReturn(List.of());
        ExtendedModelMap model = new ExtendedModelMap();

        controller.workerDashboard(
                "active-jobs", null, 0, 0, 0, session, model);

        assertEquals(Boolean.TRUE, model.get("workerJobsLoaded"));
        assertFalse(model.containsAttribute("workerLoadError"));
    }

    @Test
    void missingApprovedTravelOriginAllowsInitialRequestAndLoadsHistory() {
        when(workerApi.getTravelOrigin("worker-jwt"))
                .thenThrow(HttpClientErrorException.create(
                        HttpStatus.NOT_FOUND,
                        "Not Found",
                        HttpHeaders.EMPTY,
                        new byte[0],
                        java.nio.charset.StandardCharsets.UTF_8));
        when(workerApi.getTravelOriginRequests("worker-jwt"))
                .thenReturn(List.of());
        ExtendedModelMap model = new ExtendedModelMap();

        controller.workerDashboard(
                "travel", null, 0, 0, 0, session, model);

        assertEquals(Boolean.FALSE, model.get("workerTravelOriginActive"));
        assertEquals(Boolean.TRUE,
                model.get("workerTravelOriginRequestsLoaded"));
        assertEquals(List.of(), model.get("workerTravelOriginRequests"));
        assertFalse(model.containsAttribute("workerLoadError"));
    }

    @Test
    void opportunityTabMarksExistingInterestToPreventDuplicateForm() {
        when(workerApi.getWorkerOpportunities("worker-jwt"))
                .thenReturn(List.of(
                        json("{\"opportunityId\":15,\"title\":\"Repair\"}"),
                        json("{\"opportunityId\":16,\"title\":\"Install\"}")));
        when(workerApi.getWorkerInterests("worker-jwt"))
                .thenReturn(List.of(json("{\"opportunityId\":15}")));
        ExtendedModelMap model = new ExtendedModelMap();

        controller.workerDashboard(
                "opportunities", null, 0, 0, 0, session, model);

        List<?> opportunities =
                (List<?>) model.get("workerOpportunities");
        assertEquals(Boolean.TRUE, ((Map<?, ?>) opportunities.get(0))
                .get("alreadyInterested"));
        assertEquals(Boolean.FALSE, ((Map<?, ?>) opportunities.get(1))
                .get("alreadyInterested"));
        verify(workerApi).getWorkerOpportunities("worker-jwt");
        verify(workerApi).getWorkerInterests("worker-jwt");
    }

    private com.fasterxml.jackson.databind.JsonNode json(String value) {
        try {
            return new ObjectMapper().readTree(value);
        } catch (java.io.IOException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
