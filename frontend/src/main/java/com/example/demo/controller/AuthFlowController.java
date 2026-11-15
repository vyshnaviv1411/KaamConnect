package com.example.demo.controller;

import java.util.Locale;
import java.util.Set;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.service.AuthApiException;
import com.example.demo.service.AuthApiService;
import com.fasterxml.jackson.databind.JsonNode;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class AuthFlowController {

    private final AuthApiService authApiService;

    private static final Set<String> LOGIN_ROLES =
            Set.of("CUSTOMER", "WORKER", "ADMIN");

    private static final Set<String> REGISTER_ROLES =
            Set.of("CUSTOMER", "WORKER");

    public AuthFlowController(AuthApiService authApiService) {
        this.authApiService = authApiService;
    }

    // --------------------------------------------------
    // REGISTER
    // --------------------------------------------------

    @PostMapping("/auth/register")
    public String register(

            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam String phone,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            @RequestParam String role,

            Model model,
            RedirectAttributes redirectAttributes) {

        String normalizedRole =
                role.trim().toUpperCase(Locale.ROOT);

        String normalizedName = fullName.trim();

        String normalizedEmail =
                email.trim().toLowerCase(Locale.ROOT);

        String normalizedPhone = phone.trim();

        model.addAttribute("fullName", normalizedName);
        model.addAttribute("email", normalizedEmail);
        model.addAttribute("phone", normalizedPhone);
        model.addAttribute("selectedRole", normalizedRole);

        if (normalizedName.isBlank()
                || normalizedEmail.isBlank()
                || normalizedPhone.isBlank()
                || password.isBlank()) {

            model.addAttribute(
                    "error",
                    "Please complete all required fields."
            );

            return "register";
        }

        if (!REGISTER_ROLES.contains(normalizedRole)) {

            model.addAttribute(
                    "error",
                    "Choose Customer or Worker to create an account."
            );

            return "register";
        }

        if (password.length() < 8) {

            model.addAttribute(
                    "error",
                    "Password must contain at least 8 characters."
            );

            return "register";
        }

        if (!password.equals(confirmPassword)) {

            model.addAttribute(
                    "error",
                    "Your passwords do not match."
            );

            return "register";
        }

        if (!normalizedPhone.matches("[0-9]{10,15}")) {

            model.addAttribute(
                    "error",
                    "Enter a valid phone number with 10 to 15 digits."
            );

            return "register";
        }

        try {

            authApiService.register(
                    normalizedName,
                    normalizedEmail,
                    normalizedPhone,
                    password,
                    normalizedRole
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Your account was created successfully. You can now sign in."
            );

            return "redirect:/login";

        } catch (AuthApiException exception) {

            model.addAttribute(
                    "error",
                    exception.getMessage()
            );

            return "register";
        }
    }


    // --------------------------------------------------
    // LOGIN
    // --------------------------------------------------

    @PostMapping("/auth/login")
    public String login(

            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String role,

            HttpServletRequest request,
            HttpSession session,
            Model model) {

        String normalizedEmail =
                email.trim().toLowerCase(Locale.ROOT);

        String normalizedRole =
                role.trim().toUpperCase(Locale.ROOT);

        model.addAttribute("email", normalizedEmail);
        model.addAttribute("selectedRole", normalizedRole);

        model.addAttribute(
                "adminMode",
                "ADMIN".equals(normalizedRole)
        );

        if (!LOGIN_ROLES.contains(normalizedRole)) {

            model.addAttribute(
                    "error",
                    "Please select a valid account type."
            );

            return "login";
        }

        if (normalizedEmail.isBlank() || password.isBlank()) {

            model.addAttribute(
                    "error",
                    "Email and password are required."
            );

            return "login";
        }

        try {

            JsonNode response = authApiService.login(
                    normalizedEmail,
                    password
            );

            String actualRole =
                    response.path("role").asText("");

            String token =
                    response.path("token").asText("");

            if (actualRole.isBlank() || token.isBlank()) {

                model.addAttribute(
                        "error",
                        "The authentication service returned an incomplete response."
                );

                return "login";
            }

            if (!normalizedRole.equals(actualRole)) {

                model.addAttribute(
                        "error",
                        "This account belongs to "
                                + actualRole
                                + ". Please choose the correct sign-in option."
                );

                return "login";
            }

            // Rotate the session ID after successful login.
            request.changeSessionId();

            // Store authenticated user details in the server session.
            session.setAttribute(
                    "KC_AUTHENTICATED",
                    Boolean.TRUE
            );

            session.setAttribute(
                    "KC_USER_ID",
                    response.path("userId").asLong()
            );

            session.setAttribute(
                    "KC_FULL_NAME",
                    response.path("fullName").asText("")
            );

            session.setAttribute(
                    "KC_EMAIL",
                    response.path("email").asText(normalizedEmail)
            );

            session.setAttribute(
                    "KC_ROLE",
                    actualRole
            );

            // Keep the JWT on the server, not in browser storage.
            session.setAttribute(
                    "KC_JWT",
                    token
            );

            // Session inactivity timeout: 30 minutes.
            session.setMaxInactiveInterval(30 * 60);

            return "redirect:/welcome";

        } catch (AuthApiException exception) {

            model.addAttribute(
                    "error",
                    exception.getMessage()
            );

            return "login";
        }
    }


    // --------------------------------------------------
    // LOGOUT
    // --------------------------------------------------

    @PostMapping("/auth/logout")
    public String logout(HttpSession session) {

        session.invalidate();

        return "redirect:/";
    }

}