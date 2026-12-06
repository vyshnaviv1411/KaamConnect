package com.example.demo.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import jakarta.servlet.http.HttpSession;

class DashboardAccessInterceptorTest {

    private final DashboardAccessInterceptor interceptor =
            new DashboardAccessInterceptor();

    @Test
    void workerCannotAccessAdminWorkspace() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setContextPath("/kc");
        request.setRequestURI("/kc/admin/dashboard");
        HttpSession session = request.getSession();
        session.setAttribute("KC_AUTHENTICATED", true);
        session.setAttribute("KC_ROLE", "WORKER");
        MockHttpServletResponse response = new MockHttpServletResponse();

        assertFalse(interceptor.preHandle(request, response, new Object()));
        assertEquals("/kc/worker/dashboard", response.getRedirectedUrl());
    }

    @Test
    void authenticatedAdminCanAccessAdminWorkspaceRoutes() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/admin/workspace/documents/identity/7");
        HttpSession session = request.getSession();
        session.setAttribute("KC_AUTHENTICATED", true);
        session.setAttribute("KC_ROLE", "ADMIN");

        assertTrue(interceptor.preHandle(
                request, new MockHttpServletResponse(), new Object()));
    }
}
