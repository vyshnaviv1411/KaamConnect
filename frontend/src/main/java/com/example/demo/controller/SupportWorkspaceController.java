package com.example.demo.controller;

import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.service.SupportWorkspaceApiService;

@Controller
public class SupportWorkspaceController {

    private final SupportWorkspaceApiService api;
    private final ObjectMapper objectMapper;

    public SupportWorkspaceController(
            SupportWorkspaceApiService api,
            ObjectMapper objectMapper) {
        this.api = api;
        this.objectMapper = objectMapper;
    }

    @GetMapping({"/customer/assistance", "/worker/assistance",
            "/admin/assistance"})
    public String page(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String role,
            HttpServletRequest request,
            HttpSession session,
            Model model) {
        String currentRole = (String) session.getAttribute("KC_ROLE");
        String requestPath = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isEmpty()
                && requestPath.startsWith(contextPath)) {
            requestPath = requestPath.substring(contextPath.length());
        }
        String expectedRole = roleForPath(requestPath);
        if (currentRole == null || expectedRole == null
                || !currentRole.equals(expectedRole)) {
            return "redirect:/login";
        }
        String jwt = jwt(session);
        model.addAttribute("role", currentRole);
        model.addAttribute("userName",
                session.getAttribute("KC_FULL_NAME"));
        model.addAttribute("userEmail", session.getAttribute("KC_EMAIL"));
        model.addAttribute("pageTitle", "Need assistance");
        model.addAttribute("supportStatusFilter",
                status == null ? "" : status);
        model.addAttribute("supportRoleFilter",
                role == null ? "" : role);
        try {
            List<?> requests = currentRole.equals("ADMIN")
                    ? api.getAdminQueue(jwt, status, role).stream()
                            .map(this::toMap).toList()
                    : api.getMine(jwt).stream().map(this::toMap).toList();
            model.addAttribute("supportRequests", requests);
            model.addAttribute("supportError", null);
        } catch (RestClientException | IllegalStateException exception) {
            model.addAttribute("supportRequests", List.of());
            model.addAttribute(
                    "supportError",
                    "Support requests could not be loaded. Please try again.");
        }
        model.addAttribute("supportSuccess", null);
        return "support";
    }

    @PostMapping("/assistance/submit")
    public String submit(
            @RequestParam String category,
            @RequestParam String subject,
            @RequestParam String description,
            HttpSession session,
            RedirectAttributes redirect) {
        String role = (String) session.getAttribute("KC_ROLE");
        if (!"CUSTOMER".equals(role) && !"WORKER".equals(role)) {
            return "redirect:/login";
        }
        try {
            api.submit(jwt(session), Map.of(
                    "category", category,
                    "subject", subject,
                    "description", description));
            redirect.addFlashAttribute(
                    "supportSuccess",
                    "Your assistance request was submitted.");
        } catch (RestClientResponseException exception) {
            redirect.addFlashAttribute(
                    "supportError",
                    "The support service rejected the request (HTTP "
                            + exception.getStatusCode().value() + ").");
        } catch (RestClientException | IllegalStateException exception) {
            redirect.addFlashAttribute(
                    "supportError",
                    "Your request could not be submitted. Try again.");
        }
        return "redirect:/" + role.toLowerCase() + "/assistance";
    }

    @PostMapping("/admin/assistance/{requestId}")
    public String decide(
            @PathVariable Long requestId,
            @RequestParam String status,
            @RequestParam String adminResponse,
            HttpSession session,
            RedirectAttributes redirect) {
        if (!"ADMIN".equals(session.getAttribute("KC_ROLE"))) {
            return "redirect:/login";
        }
        try {
            api.decide(jwt(session), requestId, Map.of(
                    "status", status,
                    "adminResponse", adminResponse));
            redirect.addFlashAttribute(
                    "supportSuccess",
                    "Support request updated.");
        } catch (RestClientResponseException exception) {
            redirect.addFlashAttribute(
                    "supportError",
                    "The support service rejected the update (HTTP "
                            + exception.getStatusCode().value() + ").");
        } catch (RestClientException | IllegalStateException exception) {
            redirect.addFlashAttribute(
                    "supportError",
                    "The support request could not be updated.");
        }
        return "redirect:/admin/assistance";
    }

    private String roleForPath(String requestPath) {
        if (requestPath.startsWith("/customer/")) {
            return "CUSTOMER";
        }
        if (requestPath.startsWith("/worker/")) {
            return "WORKER";
        }
        if (requestPath.startsWith("/admin/")) {
            return "ADMIN";
        }
        return null;
    }

    private String jwt(HttpSession session) {
        Object value = session.getAttribute("KC_JWT");
        return value == null ? null : value.toString();
    }

    private Map<String, Object> toMap(
            com.fasterxml.jackson.databind.JsonNode response) {
        return objectMapper.convertValue(
                response, new TypeReference<Map<String, Object>>() { });
    }
}
