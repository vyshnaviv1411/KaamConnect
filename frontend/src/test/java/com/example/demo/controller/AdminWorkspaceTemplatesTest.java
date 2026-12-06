package com.example.demo.controller;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockServletContext;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

class AdminWorkspaceTemplatesTest {

    @Test
    void adminFragmentsRenderWithLiveApiModelShapes() {
        SpringTemplateEngine engine = templateEngine();
        Map<String, Object> customer = Map.of(
                "userId", 1, "fullName", "Customer Example",
                "email", "customer@example.test", "phone", "9876543210",
                "accountStatus", "ACTIVE", "createdAt", "2026-01-01");
        Map<String, Object> worker = Map.ofEntries(
                Map.entry("userId", 2),
                Map.entry("fullName", "Worker Example"),
                Map.entry("email", "worker@example.test"),
                Map.entry("phone", "9876543211"),
                Map.entry("accountStatus", "ACTIVE"),
                Map.entry("profession", "Electrician"),
                Map.entry("specialization", "Repairs"),
                Map.entry("experienceYears", 5),
                Map.entry("identityVerificationStatus", "PENDING"),
                Map.entry("skillVerificationStatus", "PENDING"),
                Map.entry("locality", "Central"),
                Map.entry("city", "Mysuru"),
                Map.entry("professionalDescription", "Home repairs"),
                Map.entry("qualifications", List.of(Map.of(
                        "qualificationName", "Trade certificate"))));
        Map<String, Object> page = Map.of(
                "page", 0, "totalPages", 1, "totalElements", 1,
                "first", true, "last", true);
        Map<String, Object> customerModel = Map.ofEntries(
                Map.entry("adminUsers", List.of(customer)),
                Map.entry("adminPage", page),
                Map.entry("adminKeyword", ""),
                Map.entry("adminStatus", ""),
                Map.entry("adminAccountActions",
                        List.of("activate", "deactivate", "block", "unblock")),
                Map.entry("adminSelectedUser", customer),
                Map.entry("adminAccountHistory", List.of(Map.of(
                        "newStatus", "BLOCKED", "reason", "Policy violation",
                        "actionAt", "2026-01-02"))));
        Map<String, Object> workerModel = Map.ofEntries(
                Map.entry("adminUsers", List.of(worker)),
                Map.entry("adminPage", page),
                Map.entry("adminKeyword", ""),
                Map.entry("adminStatus", ""),
                Map.entry("adminIdentityStatus", ""),
                Map.entry("adminSkillStatus", ""),
                Map.entry("adminAccountActions",
                        List.of("activate", "deactivate", "block", "unblock")),
                Map.entry("adminSelectedUser", worker),
                Map.entry("adminAccountHistory", List.of()),
                Map.entry("adminIdentityHistory", List.of()),
                Map.entry("adminSkillHistory", List.of()));
        Map<String, Object> category = Map.of(
                "categoryId", 3, "categoryName", "Home",
                "description", "Home services", "active", true);
        Map<String, Object> specialisation = Map.of(
                "specialisationId", 4, "categoryId", 3,
                "specialisationName", "Repairs",
                "description", "General repairs", "active", true);
        Map<String, Object> fee = Map.of(
                "categoryId", 3, "categoryName", "Home",
                "baseInspectionFee", 100, "travelChargePerKm", 2,
                "minimumInspectionFee", 100, "maximumInspectionFee", 500,
                "active", true);
        Map<String, Object> complaint = Map.ofEntries(
                Map.entry("complaintId", 5),
                Map.entry("subject", "Service concern"),
                Map.entry("description", "Issue reported"),
                Map.entry("reportedByName", "Customer"),
                Map.entry("againstUserName", "Worker"),
                Map.entry("status", "OPEN"),
                Map.entry("jobId", 7),
                Map.entry("createdAt", "2026-01-01"),
                Map.entry("updatedAt", "2026-01-01"),
                Map.entry("resolutionNotes", ""),
                Map.entry("reviewedByAdminName", "Admin"));

        assertContains(engine, "admin/fragments/customers", customerModel,
                "Customer Example");
        assertContains(engine, "admin/fragments/workers", workerModel,
                "Worker Example");
        assertContains(engine, "admin/fragments/verification", Map.of(
                "activeTab", "identity",
                "adminVerificationDocuments", List.of(Map.of(
                        "documentId", 10, "workerId", 2,
                        "workerName", "Worker Example",
                        "workerEmail", "worker@example.test",
                        "originalFileName", "id.pdf",
                        "contentType", "application/pdf",
                        "uploadedAt", "2026-01-01",
                        "description", "Identity document",
                        "verificationStatus", "PENDING"))),
                "Secure preview");
        assertContains(engine, "admin/fragments/categories", Map.of(
                "adminCategories", List.of(category),
                "adminSelectedCategory", category,
                "adminSpecialisations", List.of(specialisation)),
                "Specialisations");
        assertContains(engine, "admin/fragments/fees", Map.of(
                "adminGlobalFeeConfiguration", Map.of(
                        "baseInspectionFee", 100,
                        "travelChargePerKm", 2,
                        "minimumInspectionFee", 100,
                        "maximumInspectionFee", 500,
                        "currencyCode", "INR",
                        "active", true),
                "adminCategoryFees", List.of(fee),
                "adminCategoriesWithoutFees", List.of()),
                "GLOBAL DEFAULT");
        assertContains(engine, "admin/fragments/complaints", Map.of(
                "adminComplaints", List.of(complaint),
                "adminSelectedComplaint", complaint,
                "adminStatus", ""),
                "Complaint management");
        assertContains(engine, "admin/fragments/account", Map.of(
                "adminProfile", Map.of(
                        "fullName", "Admin Example",
                        "email", "admin@example.test",
                        "phone", "9876543212",
                        "profilePhotoAvailable", false,
                        "role", "ADMIN",
                        "accountStatus", "ACTIVE",
                        "createdAt", "2026-01-01")),
                "Administrator profile");
    }

    @Test
    void emptyAdminQueuesRenderTheirEmptyStates() {
        SpringTemplateEngine engine = templateEngine();
        assertContains(engine, "admin/fragments/verification", Map.of(
                "activeTab", "skills",
                "adminVerificationDocuments", List.of()),
                "No pending documents");
        assertContains(engine, "admin/fragments/complaints", Map.of(
                "adminComplaints", List.of(),
                "adminStatus", ""),
                "No complaints found");
    }

    private SpringTemplateEngine templateEngine() {
        ClassLoaderTemplateResolver resolver =
                new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode(TemplateMode.HTML);
        resolver.setCacheable(false);
        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(resolver);
        return engine;
    }

    private void assertContains(
            SpringTemplateEngine engine,
            String template,
            Map<String, Object> variables,
            String expectedText) {
        MockServletContext servletContext = new MockServletContext();
        MockHttpServletRequest request =
                new MockHttpServletRequest(servletContext);
        MockHttpServletResponse response = new MockHttpServletResponse();
        WebContext context = new WebContext(
                JakartaServletWebApplication.buildApplication(servletContext)
                        .buildExchange(request, response),
                Locale.ENGLISH);
        variables.forEach(context::setVariable);
        String html = engine.process(template, context);
        assertFalse(html.isBlank(), template);
        assertTrue(html.contains(expectedText), template);
    }
}
