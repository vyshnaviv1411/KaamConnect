package com.example.demo.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

class CustomerResponsesDashboardTest {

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
        session.setAttribute("KC_JWT", "customer-token");
    }

    @Test
    void responseTabLoadsWorkerNamesMessagesAndStatuses() throws Exception {
        when(customerApi.getCustomerOpportunities("customer-token"))
                .thenReturn(json("""
                        [{
                          "opportunityId": 18,
                          "title": "Electrical repair",
                          "status": "OPEN",
                          "interestCount": 1
                        }]
                        """));
        when(customerApi.getOpportunityInterests("customer-token", 18L))
                .thenReturn(json("""
                        [{
                          "workerName": "Worker Example",
                          "workerProfession": "Electrician",
                          "message": "Available this week",
                          "status": "PENDING"
                        }]
                        """));
        ExtendedModelMap model = new ExtendedModelMap();

        assertEquals("customer/dashboard",
                controller.customerDashboard(
                        "responses", 0, session, model));

        var details = (java.util.List<?>) model.get("responseDetails");
        assertEquals(1, details.size());
        var detail = (java.util.Map<?, ?>) details.get(0);
        var interests = (java.util.List<?>) detail.get("interests");
        var interest = (java.util.Map<?, ?>) interests.get(0);
        assertEquals("Worker Example", interest.get("workerName"));
        assertEquals("Available this week", interest.get("message"));
        assertEquals("PENDING", interest.get("status"));
        verify(customerApi).getOpportunityInterests("customer-token", 18L);
    }

    private JsonNode json(String body) throws Exception {
        return new ObjectMapper().readTree(body);
    }
}
