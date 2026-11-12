
package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthPageController {

    @GetMapping("/login")
    public String loginPage(Model model) {

        model.addAttribute("adminMode", false);
        model.addAttribute("selectedRole", "CUSTOMER");

        return "login";
    }

    @GetMapping("/admin/login")
    public String adminLoginPage(Model model) {

        model.addAttribute("adminMode", true);
        model.addAttribute("selectedRole", "ADMIN");

        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {

        model.addAttribute("selectedRole", "CUSTOMER");

        return "register";
    }

    @GetMapping("/welcome")
    public String welcomePage(HttpSession session) {

        String role = (String) session.getAttribute("KC_ROLE");

        if (role == null) {
            return "redirect:/login";
        }

        return switch (role) {
            case "CUSTOMER" -> "redirect:/customer/dashboard";
            case "WORKER" -> "redirect:/worker/dashboard";
            case "ADMIN" -> "redirect:/admin/dashboard";
            default -> "redirect:/login";
        };
    }
}
