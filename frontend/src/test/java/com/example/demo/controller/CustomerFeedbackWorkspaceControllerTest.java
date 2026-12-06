package com.example.demo.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpSession;

import com.example.demo.service.CustomerWorkspaceApiService;
import com.fasterxml.jackson.databind.ObjectMapper;

class CustomerFeedbackWorkspaceControllerTest {

    private CustomerWorkspaceApiService api;
    private CustomerFeedbackWorkspaceController controller;
    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        api = org.mockito.Mockito.mock(CustomerWorkspaceApiService.class);
        controller = new CustomerFeedbackWorkspaceController(api, new ObjectMapper());
        session = new MockHttpSession();
        session.setAttribute("KC_JWT", "customer-jwt");
    }

    @Test
    void complaintSubmissionUsesCustomerJwtAndTrimmedDetails() throws Exception {
        var responseBody = new ObjectMapper().readTree("{\"complaintId\":5}");
        org.mockito.Mockito.when(api.createCustomerComplaint(
                "customer-jwt", 72L,
                Map.of("subject", "Service concern", "description", "Follow-up required")))
                .thenReturn(responseBody);

        var response = controller.submitComplaint(
                72L,
                Map.of("subject", "  Service concern  ",
                        "description", "  Follow-up required  "),
                session);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(api).createCustomerComplaint("customer-jwt", 72L,
                Map.of("subject", "Service concern", "description", "Follow-up required"));
    }

    @Test
    void invalidComplaintIsRejectedBeforeBackendCall() {
        var response = controller.submitComplaint(
                72L,
                Map.of("subject", " ", "description", "description"),
                session);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verifyNoInteractions(api);
    }
}
