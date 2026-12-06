package com.example.demo.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.ui.ExtendedModelMap;

import com.example.demo.service.AdminDashboardService;
import com.example.demo.service.AdminWorkspaceApiService;
import com.example.demo.service.CustomerWorkspaceApiService;
import com.example.demo.service.WorkerWorkspaceApiService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

class AdminDashboardControllerTest {

    private AdminWorkspaceApiService adminApi;
    private DashboardController controller;
    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        adminApi = mock(AdminWorkspaceApiService.class);
        controller = new DashboardController(
                mock(AdminDashboardService.class),
                adminApi,
                mock(CustomerWorkspaceApiService.class),
                mock(WorkerWorkspaceApiService.class),
                new ObjectMapper());
        session = new MockHttpSession();
        session.setAttribute("KC_JWT", "admin-token");
    }

    @Test
    void customerTabLoadsPaginatedCustomerSearchFromExistingApi() {
        String pageUri = "/api/admin/customers?page=0&size=10";
        when(adminApi.buildPageUri(eq("/api/admin/customers"), any()))
                .thenReturn(pageUri);
        when(adminApi.get("admin-token", pageUri)).thenReturn(json(
                "{\"content\":[{\"userId\":8,\"fullName\":\"A Customer\"}],"
                        + "\"page\":0,\"totalPages\":1,\"totalElements\":1,"
                        + "\"first\":true,\"last\":true}"));
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.adminDashboard(
                "customers", 0, "customer", "ACTIVE", null, null,
                null, null, null, null, session, model);

        assertEquals("admin/dashboard", view);
        assertEquals("customers", model.get("activeTab"));
        assertEquals(1, ((java.util.List<?>) model.get("adminUsers")).size());
        assertEquals(1L, ((java.util.Map<?, ?>) model.get("adminPage"))
                .get("totalElements"));
        assertEquals(null, model.get("adminWorkspaceError"));
        verify(adminApi).get("admin-token", pageUri);
    }

    @Test
    void categoryTabLoadsExistingCategoryAndSpecialisationRoutes() {
        when(adminApi.get("admin-token", "/api/admin/service-categories"))
                .thenReturn(json("[{\"categoryId\":3,\"categoryName\":\"Home\"}]"));
        when(adminApi.get("admin-token", "/api/admin/service-categories/3"))
                .thenReturn(json("{\"categoryId\":3,\"categoryName\":\"Home\"}"));
        when(adminApi.get("admin-token",
                "/api/admin/service-categories/3/specialisations"))
                .thenReturn(json("[{\"specialisationId\":9,"
                        + "\"specialisationName\":\"Repairs\"}]"));
        ExtendedModelMap model = new ExtendedModelMap();

        controller.adminDashboard(
                "categories", 0, null, null, null, null,
                null, null, 3L, null, session, model);

        assertEquals("Home",
                ((java.util.Map<?, ?>) model.get("adminSelectedCategory"))
                        .get("categoryName"));
        assertEquals(1,
                ((java.util.List<?>) model.get("adminSpecialisations")).size());
    }

    @Test
    void travelOriginTabLoadsPendingRequestsFromExistingApi() {
        when(adminApi.get(
                "admin-token",
                "/api/admin/travel-origin-requests"))
                .thenReturn(json("[]"));
        ExtendedModelMap model = new ExtendedModelMap();

        controller.adminDashboard(
                "travel-origin", 0, null, null, null, null,
                null, null, null, null, session, model);

        assertEquals("travel-origin", model.get("activeTab"));
        assertEquals(0,
                ((java.util.List<?>) model.get("adminTravelOriginRequests"))
                        .size());
        verify(adminApi).get(
                "admin-token",
                "/api/admin/travel-origin-requests");
    }

    @Test
    void backendFailureLeavesAdminWorkspaceInAnExplicitEmptyErrorState() {
        when(adminApi.buildPageUri(eq("/api/admin/customers"), any()))
                .thenReturn("/api/admin/customers?page=0");
        when(adminApi.get(eq("admin-token"), eq("/api/admin/customers?page=0")))
                .thenThrow(new IllegalStateException("Backend unavailable"));
        ExtendedModelMap model = new ExtendedModelMap();

        controller.adminDashboard(
                "customers", 0, null, null, null, null,
                null, null, null, null, session, model);

        assertTrue(model.get("adminWorkspaceError").toString()
                .contains("couldn't load"));
        assertEquals(0, ((java.util.List<?>) model.get("adminUsers")).size());
        assertEquals(0, ((java.util.Map<?, ?>) model.get("adminPage"))
                .get("totalPages"));
    }

    private JsonNode json(String body) {
        try {
            return new ObjectMapper().readTree(body);
        } catch (java.io.IOException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
