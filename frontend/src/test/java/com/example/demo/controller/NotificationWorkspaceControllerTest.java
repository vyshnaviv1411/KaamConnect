package com.example.demo.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.ui.ExtendedModelMap;

import com.example.demo.service.NotificationWorkspaceApiService;
import com.fasterxml.jackson.databind.ObjectMapper;

class NotificationWorkspaceControllerTest {

    private NotificationWorkspaceApiService api;
    private NotificationWorkspaceController controller;
    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        api = org.mockito.Mockito.mock(NotificationWorkspaceApiService.class);
        controller = new NotificationWorkspaceController(
                api, new ObjectMapper());
        session = new MockHttpSession();
        session.setAttribute("KC_JWT", "user-jwt");
        session.setAttribute("KC_ROLE", "CUSTOMER");
    }

    @Test
    void notificationHistoryUsesCurrentSessionJwt() {
        when(api.getHistory("user-jwt"))
                .thenReturn(List.of(new ObjectMapper().createObjectNode()
                        .put("notificationId", 5)
                        .put("title", "Booking accepted")));
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.history(session, model);

        assertEquals("notifications", view);
        assertEquals("CUSTOMER", model.get("role"));
        assertEquals(1, ((List<?>) model.get("notifications")).size());
        verify(api).getHistory("user-jwt");
    }

    @Test
    void expiredSessionDoesNotCallNotificationApi() {
        MockHttpSession expired = new MockHttpSession();
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.history(expired, model);

        assertEquals("redirect:/login", view);
        org.mockito.Mockito.verifyNoInteractions(api);
    }

    @Test
    void notificationReadActionForwardsAuthenticatedSession() {
        var response = controller.markRead(5L, session);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(api).markRead("user-jwt", 5L);
    }
}
