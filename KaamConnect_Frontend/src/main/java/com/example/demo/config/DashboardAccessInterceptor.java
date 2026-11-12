
package com.example.demo.config;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Component
public class DashboardAccessInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws Exception {

        HttpSession session = request.getSession(false);

        String contextPath = request.getContextPath();

        // Check whether a session exists.
        if (session == null) {
            response.sendRedirect(contextPath + "/login");
            return false;
        }

        Boolean authenticated =
                (Boolean) session.getAttribute("KC_AUTHENTICATED");

        String actualRole =
                (String) session.getAttribute("KC_ROLE");

        // Reject unauthenticated sessions.
        if (!Boolean.TRUE.equals(authenticated)
                || actualRole == null) {

            response.sendRedirect(contextPath + "/login");
            return false;
        }

        String requestPath = request.getRequestURI()
                .substring(contextPath.length());

        String requiredRole = null;

        if (requestPath.startsWith("/customer/")) {
            requiredRole = "CUSTOMER";
        } else if (requestPath.startsWith("/worker/")) {
            requiredRole = "WORKER";
        } else if (requestPath.startsWith("/admin/")) {
            requiredRole = "ADMIN";
        }

        // Check whether the logged-in role matches the URL.
        if (requiredRole != null
                && !requiredRole.equals(actualRole)) {

            String correctDashboard =
                    "/" + actualRole.toLowerCase() + "/dashboard";

            response.sendRedirect(contextPath + correctDashboard);
            return false;
        }

        return true;
    }
}
