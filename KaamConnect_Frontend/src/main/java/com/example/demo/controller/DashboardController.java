
package com.example.demo.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClientException;

import com.example.demo.dto.AdminDashboardStats;
import com.example.demo.service.AdminDashboardService;

import jakarta.servlet.http.HttpSession;

@Controller
public class DashboardController {

    private final AdminDashboardService adminDashboardService;

    public DashboardController(
            AdminDashboardService adminDashboardService) {
        this.adminDashboardService = adminDashboardService;
    }

    @GetMapping("/customer/dashboard")
    public String customerDashboard(
            @RequestParam(defaultValue = "overview") String tab,
            HttpSession session,
            Model model) {

        return renderDashboard("CUSTOMER", tab, session, model);
    }

    @GetMapping("/worker/dashboard")
    public String workerDashboard(
            @RequestParam(defaultValue = "overview") String tab,
            HttpSession session,
            Model model) {

        return renderDashboard("WORKER", tab, session, model);
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(
            @RequestParam(defaultValue = "overview") String tab,
            HttpSession session,
            Model model) {

        return renderDashboard("ADMIN", tab, session, model);
    }

    private String renderDashboard(
            String role,
            String requestedTab,
            HttpSession session,
            Model model) {

        Map<String, String> tabs = getTabsForRole(role);

        String activeTab = tabs.containsKey(requestedTab)
                ? requestedTab
                : "overview";

        String userName = (String) session.getAttribute("KC_FULL_NAME");
        String userEmail = (String) session.getAttribute("KC_EMAIL");

        if (userName == null || userName.isBlank()) {
            userName = "KaamConnect User";
        }

        if (userEmail == null) {
            userEmail = "";
        }

        model.addAttribute("tabs", tabs);
        model.addAttribute("role", role);
        model.addAttribute("activeNav", activeTab);
        model.addAttribute("activeTab", activeTab);
        model.addAttribute("pageTitle", tabs.get(activeTab));
        model.addAttribute("userName", userName);
        model.addAttribute("userEmail", userEmail);
        model.addAttribute("isOverview", "overview".equals(activeTab));

        /*
         * Load actual Admin dashboard statistics only
         * when the Admin opens the overview.
         */
        if ("ADMIN".equals(role) && "overview".equals(activeTab)) {

            String jwt = (String) session.getAttribute("KC_JWT");

            try {
                AdminDashboardStats stats =
                        adminDashboardService.getDashboardStatistics(jwt);

                model.addAttribute("adminStats", stats);
                model.addAttribute("dashboardError", null);

            } catch (RestClientException | IllegalStateException exception) {

                model.addAttribute("adminStats", null);

                model.addAttribute(
                        "dashboardError",
                        "We couldn't load platform statistics right now. "
                        + "Please check the backend connection and try again."
                );
            }
        }

        switch (role) {

            case "CUSTOMER":
                return "customer/dashboard";

            case "WORKER":
                return "worker/dashboard";

            case "ADMIN":
                return "admin/dashboard";

            default:
                return "redirect:/login";
        }
    }

    private Map<String, String> getTabsForRole(String role) {

        Map<String, String> tabs = new LinkedHashMap<>();

        tabs.put("overview", "Overview");

        switch (role) {

            case "CUSTOMER":
                tabs.put("discover", "Discover Professionals");
                tabs.put("bookings", "My Bookings");
                tabs.put("inspections", "Inspections");
                tabs.put("quotations", "Quotations");
                tabs.put("jobs", "My Jobs");
                tabs.put("post-job", "Post a Job");
                tabs.put("responses", "Worker Responses");
                tabs.put("reviews", "My Reviews");
                tabs.put("complaints", "Complaints");
                tabs.put("account", "My Account");
                break;

            case "WORKER":
                tabs.put("requests", "Service Requests");
                tabs.put("inspections", "Inspections");
                tabs.put("quotations", "Quotations");
                tabs.put("active-jobs", "Active Jobs");
                tabs.put("opportunities", "Job Opportunities");
                tabs.put("interests", "My Interests");
                tabs.put("profile", "My Profile");
                tabs.put("services", "My Services");
                tabs.put("service-areas", "Service Areas");
                tabs.put("availability", "Availability");
                tabs.put("verification", "Verification");
                tabs.put("travel", "Travel Settings");
                tabs.put("reviews", "My Reviews");
                break;

            case "ADMIN":
                tabs.put("customers", "Customers");
                tabs.put("workers", "Workers");
                tabs.put("identity", "Identity Verification");
                tabs.put("skills", "Skill Verification");
                tabs.put("categories", "Service Categories");
                tabs.put("fees", "Inspection Fees");
                tabs.put("complaints", "Complaints");
                tabs.put("account", "Admin Account");
                break;

            default:
                break;
        }

        return tabs;
    }
}
