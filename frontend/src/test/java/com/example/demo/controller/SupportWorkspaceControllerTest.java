package com.example.demo.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.ui.ExtendedModelMap;

import com.example.demo.service.SupportWorkspaceApiService;
import com.fasterxml.jackson.databind.ObjectMapper;

class SupportWorkspaceControllerTest {

    private SupportWorkspaceApiService api;
    private SupportWorkspaceController controller;
    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        api = org.mockito.Mockito.mock(SupportWorkspaceApiService.class);
        controller = new SupportWorkspaceController(api, new ObjectMapper());
        session = new MockHttpSession();
        session.setAttribute("KC_JWT", "session-jwt");
        session.setAttribute("KC_ROLE", "CUSTOMER");
    }

    @Test
    void customerGetsOnlyOwnSupportHistory() {
        when(api.getMine("session-jwt")).thenReturn(List.of(
                new ObjectMapper().createObjectNode()
                        .put("subject", "Booking question")));
        ExtendedModelMap model = new ExtendedModelMap();
        MockHttpServletRequest request =
                new MockHttpServletRequest("GET", "/customer/assistance");

        String view = controller.page(null, null, request, session, model);

        assertEquals("support", view);
        assertEquals("CUSTOMER", model.get("role"));
        assertEquals(1, ((List<?>) model.get("supportRequests")).size());
        verify(api).getMine("session-jwt");
    }

    @Test
    void workerCannotOpenCustomerSupportRoute() {
        session.setAttribute("KC_ROLE", "WORKER");
        MockHttpServletRequest request =
                new MockHttpServletRequest("GET", "/customer/assistance");

        String redirect = controller.page(
                null, null, request, session, new ExtendedModelMap());

        assertEquals("redirect:/login", redirect);
        org.mockito.Mockito.verifyNoInteractions(api);
    }

    @Test
    void workerCannotSubmitAdminDecisionsThroughMvcWorkspace() {
        session.setAttribute("KC_ROLE", "WORKER");

        String redirect = controller.decide(
                3L, "RESOLVED", "Done", session,
                new org.springframework.web.servlet
                        .mvc.support.RedirectAttributesModelMap());

        assertEquals("redirect:/login", redirect);
        org.mockito.Mockito.verifyNoInteractions(api);
    }
}
