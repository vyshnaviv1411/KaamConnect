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
import org.springframework.security.web.csrf.DefaultCsrfToken;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

class CustomerTemplatesTest {

    @Test
    void customerFeedbackFragmentsRenderEmptyAndPopulatedStates() {
        SpringTemplateEngine engine = createEngine();

        assertRendered(engine, "customer/my-reviews",
                Map.of("customerReviews", List.of()));
        assertRendered(engine, "customer/my-reviews",
                Map.of("customerReviews", List.of(Map.of(
                                "workerName", "Worker Example",
                                "workerProfession", "Electrician",
                                "rating", 5,
                                "comment", "Excellent work",
                                "jobId", 72,
                                "createdAt", "2026-04-20T12:00:00"))));

        assertRendered(engine, "customer/my-complaints",
                Map.of("customerComplaints", List.of()));
        assertRendered(engine, "customer/my-complaints",
                Map.of("customerComplaints", List.of(Map.of(
                                "subject", "Service concern",
                                "jobId", 72,
                                "status", "IN_REVIEW",
                                "description", "Follow-up required",
                                "resolutionNotes", "Review started",
                                "reviewedByAdminName", "Admin",
                                "createdAt", "2026-04-20T12:00:00"))));

        assertRendered(engine, "customer/worker-responses",
                Map.of("customerJobs", List.of()));
        assertRendered(engine, "customer/worker-responses",
                Map.of("customerJobs", List.of(Map.of(
                                "title", "Electrical repair",
                                "categoryName", "Home services",
                                "status", "OPEN",
                                "interestCount", 2,
                                "opportunityId", 18)),
                        "responseDetails", List.of(Map.of(
                                "job", Map.of(
                                        "title", "Electrical repair",
                                        "categoryName", "Home services",
                                        "status", "OPEN",
                                        "interestCount", 1,
                                        "opportunityId", 18),
                                "interests", List.of(Map.of(
                                        "workerName", "Worker Example",
                                        "workerProfession", "Electrician",
                                        "message", "Available this week",
                                        "status", "PENDING",
                                        "createdAt", "2026-04-20T12:00:00"))))));
        String responseHtml = render(
                engine,
                "customer/worker-responses",
                Map.of("customerJobs", List.of(Map.of(
                                "title", "Electrical repair",
                                "categoryName", "Home services",
                                "status", "OPEN",
                                "interestCount", 1,
                                "opportunityId", 18)),
                        "responseDetails", List.of(Map.of(
                                "job", Map.of(
                                        "title", "Electrical repair",
                                        "categoryName", "Home services",
                                        "status", "OPEN",
                                        "interestCount", 1,
                                        "opportunityId", 18),
                                "interests", List.of(Map.of(
                                        "workerName", "Worker Example",
                                        "workerProfession", "Electrician",
                                        "message", "Available this week",
                                        "status", "PENDING",
                                        "createdAt", "2026-04-20T12:00:00"))))));
        assertTrue(responseHtml.contains("Worker Example"));
        assertTrue(responseHtml.contains("Available this week"));
    }

    @Test
    void repairJobDetailsRenderMaterialBillsAndComplaintStatus() {
        SpringTemplateEngine engine = createEngine();
        Map<String, Object> repairJob = Map.ofEntries(
                Map.entry("jobId", 72),
                Map.entry("bookingId", 24),
                Map.entry("quotationId", 41),
                Map.entry("revisionNumber", 1),
                Map.entry("jobStatus", "COMPLETED"),
                Map.entry("workDescription", "Replace a damaged fitting"),
                Map.entry("currencyCode", "INR"),
                Map.entry("totalAmount", 325.50),
                Map.entry("inspectionFee", 50.00),
                Map.entry("totalPayableAmount", 375.50),
                Map.entry("paymentMethod", "UPI"),
                Map.entry("confirmedPaymentAmount", 375.50),
                Map.entry("customerWorkAccepted", true),
                Map.entry("customerWorkIssue", ""),
                Map.entry("customerPaymentConfirmed", true),
                Map.entry("workerPaymentConfirmed", true),
                Map.entry("startedAt", "2026-04-16T10:00:00"),
                Map.entry("completionSubmittedAt", "2026-04-16T12:00:00"),
                Map.entry("completedAt", "2026-04-16T12:30:00"));
        Map<String, Object> complaint = Map.of(
                "subject", "Service concern",
                "status", "IN_REVIEW",
                "description", "Please follow up",
                "resolutionNotes", "Review started",
                "createdAt", "2026-04-20T12:00:00");
        Map<String, Object> bill = Map.of(
                "materialBillId", 9,
                "originalFileName", "receipt.pdf",
                "description", "Replacement part",
                "uploadedAt", "2026-04-16T11:00:00");

        String html = render(engine, "customer/repair-job-details", Map.ofEntries(
                Map.entry("role", "CUSTOMER"),
                Map.entry("activeNav", "jobs"),
                Map.entry("pageTitle", "Repair Job Details"),
                Map.entry("userName", "Customer Example"),
                Map.entry("userEmail", "customer@example.test"),
                Map.entry("_csrf", new DefaultCsrfToken("X-CSRF-TOKEN", "_csrf", "token")),
                Map.entry("repairJob", repairJob),
                Map.entry("repairJobProgress", List.of()),
                Map.entry("reviewAlreadySubmitted", true),
                Map.entry("reviewHistoryUnavailable", false),
                Map.entry("complaintHistoryUnavailable", false),
                Map.entry("jobComplaint", complaint),
                Map.entry("materialBills", List.of(bill))));

        assertTrue(html.contains("receipt.pdf"));
        assertTrue(html.contains("IN REVIEW"));
        assertTrue(html.contains("/customer/material-bills/9/download"));
    }

    @Test
    void rejectedLatestQuotationShowsServerCalculatedInspectionFeeConfirmation() {
        SpringTemplateEngine engine = createEngine();
        Map<String, Object> quotation = Map.ofEntries(
                Map.entry("quotationId", 41),
                Map.entry("bookingId", 24),
                Map.entry("inspectionId", 31),
                Map.entry("revisionNumber", 2),
                Map.entry("quotationStatus", "REJECTED"),
                Map.entry("submittedAt", "2026-04-16T10:00:00"),
                Map.entry("updatedAt", "2026-04-16T12:00:00"),
                Map.entry("workDescription", "Replace a damaged fitting"),
                Map.entry("currencyCode", "INR"),
                Map.entry("labourCharges", 100.00),
                Map.entry("materialCharges", 200.00),
                Map.entry("additionalCharges", 0.00),
                Map.entry("totalAmount", 300.00),
                Map.entry("termsAndConditions", ""),
                Map.entry("materialBills", List.of()),
                Map.entry("customerDecisionNote", "Not proceeding"),
                Map.entry("chargeItems", List.of()));
        Map<String, Object> booking = Map.of(
                "bookingId", 24,
                "baseInspectionFee", 50.00,
                "travelCharge", 10.00,
                "inspectionFee", 60.00,
                "currencyCode", "INR");

        String html = render(engine, "customer/quotation-details", Map.ofEntries(
                Map.entry("role", "CUSTOMER"),
                Map.entry("activeNav", "quotations"),
                Map.entry("pageTitle", "Quotation Details"),
                Map.entry("userName", "Customer Example"),
                Map.entry("userEmail", "customer@example.test"),
                Map.entry("_csrf", new DefaultCsrfToken("X-CSRF-TOKEN", "_csrf", "token")),
                Map.entry("quotation", quotation),
                Map.entry("quotationHistory", List.of(Map.of(
                        "quotationId", 41,
                        "revisionNumber", 2,
                        "quotationStatus", "REJECTED",
                        "totalAmount", 300.00))),
                Map.entry("booking", booking),
                Map.entry("inspectionFeePaymentEligible", true)));

        assertTrue(html.contains("inspectionFeePaymentForm"));
        assertTrue(html.contains("data-amount=\"60.0\""));
        assertTrue(html.contains("KaamConnect does not process or settle this payment."));
    }

    @Test
    void dashboardTopbarUsesPrivateRoleSpecificPhotoRoutesAndFallbacks() {
        SpringTemplateEngine engine = createEngine();
        String customer = render(engine, "fragments/dashboard-topbar",
                topbarVariables("Customer", "customer@example.test", "CUSTOMER"));
        String worker = render(engine, "fragments/dashboard-topbar",
                topbarVariables("Worker", "worker@example.test", "WORKER"));
        String admin = render(engine, "fragments/dashboard-topbar",
                topbarVariables("Admin", "admin@example.test", "ADMIN"));

        assertTrue(customer.contains("/customer/account/photo"));
        assertTrue(worker.contains("/worker/profile/photo"));
        assertTrue(customer.contains("kc-profile-avatar-fallback"));
        assertTrue(worker.contains("kc-profile-avatar-fallback"));
        assertTrue(admin.contains("/admin/workspace/profile/photo"));
        assertTrue(admin.contains("kc-profile-avatar-fallback"));
    }

    private Map<String, Object> topbarVariables(
            String userName,
            String userEmail,
            String role) {
        return Map.of(
                "pageTitle", "Overview",
                "userName", userName,
                "userEmail", userEmail,
                "role", role);
    }

    private SpringTemplateEngine createEngine() {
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

    private void assertRendered(
            SpringTemplateEngine engine,
            String template,
            Map<String, Object> variables) {
        assertFalse(render(engine, template, variables).isBlank(), template);
    }

    private String render(
            SpringTemplateEngine engine,
            String template,
            Map<String, Object> variables) {
        MockServletContext servletContext = new MockServletContext();
        MockHttpServletRequest request =
                new MockHttpServletRequest(servletContext);
        MockHttpServletResponse response = new MockHttpServletResponse();
        JakartaServletWebApplication webApplication =
                JakartaServletWebApplication.buildApplication(servletContext);
        WebContext context = new WebContext(
                webApplication.buildExchange(request, response),
                Locale.ENGLISH);
        variables.forEach(context::setVariable);
        return engine.process(template, context);
    }
}
