package com.example.demo.controller;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockServletContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

class WorkerTemplatesTest {

    @Test
    void workerFoundationFragmentsRenderWithTheirExpectedModelData() {
        ClassLoaderTemplateResolver resolver =
                new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode(TemplateMode.HTML);
        resolver.setCacheable(false);

        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(resolver);

        Map<String, Object> skill = Map.of(
                "skillId", 1,
                "skillName", "Wiring",
                "description", "Residential wiring",
                "experienceYears", 4);
        Map<String, Object> qualification = Map.of(
                "qualificationId", 2,
                "qualificationName", "Trade certificate",
                "issuingOrganization", "Technical Institute",
                "yearObtained", 2021);
        Map<String, Object> profile = Map.ofEntries(
                Map.entry("identityVerificationStatus", "PENDING"),
                Map.entry("skillVerificationStatus", "PENDING"),
                Map.entry("profession", "Electrician"),
                Map.entry("specialization", "Wiring"),
                Map.entry("experienceYears", 4),
                Map.entry("professionalDescription", "Residential repairs"),
                Map.entry("residentialAddress", "12 Market Road"),
                Map.entry("city", "Mysuru"),
                Map.entry("locality", "Central"),
                Map.entry("profilePhoto", "stored"),
                Map.entry("skills", List.of(skill)),
                Map.entry("qualifications", List.of(qualification)));
        Map<String, Object> userProfile = Map.of(
                "fullName", "Worker Example",
                "email", "worker@example.test",
                "phone", "9876543210",
                "role", "WORKER",
                "accountStatus", "ACTIVE");
        Map<String, Object> service = Map.of(
                "mappingId", 3,
                "specialisationName", "Electrical repair",
                "categoryName", "Home services",
                "active", true);
        Map<String, Object> document = Map.of(
                "documentId", 4,
                "originalFileName", "certificate.pdf",
                "documentType", "SKILL_CERTIFICATE",
                "contentType", "application/pdf",
                "fileSize", 1024,
                "description", "Trade certificate");
        Map<String, Object> serviceArea = Map.of(
                "serviceAreaId", 5,
                "locality", "Central",
                "city", "Mysuru",
                "state", "Karnataka",
                "pincode", "570001",
                "latitude", 12.3,
                "longitude", 76.6,
                "active", true);
        Map<String, Object> travelOrigin = Map.of(
                "addressLine", "12 Market Road",
                "landmark", "Near the park",
                "locality", "Central",
                "city", "Mysuru",
                "state", "Karnataka",
                "pincode", "570001",
                "latitude", 12.3,
                "longitude", 76.6);
        Map<String, Object> schedule = Map.of(
                "scheduleId", 6,
                "dayOfWeek", "MONDAY",
                "startTime", "09:00:00",
                "endTime", "17:00:00",
                "active", true);
        Map<String, Object> blockedPeriod = Map.of(
                "blockedPeriodId", 7,
                "startDateTime", "2026-03-15T10:00:00",
                "endDateTime", "2026-03-15T11:00:00",
                "reason", "Personal appointment",
                "active", true);
        Map<String, Object> slot = Map.of(
                "startDateTime", "2026-03-15T09:00:00",
                "endDateTime", "2026-03-15T10:00:00");
        Map<String, Object> incomingBooking = Map.ofEntries(
                Map.entry("bookingId", 10),
                Map.entry("specialisationName", "Electrical repair"),
                Map.entry("appointmentStartDateTime", "2026-04-15T10:00:00"),
                Map.entry("bookingStatus", "REQUESTED"),
                Map.entry("problemDescription", "Repair a wall socket"),
                Map.entry("categoryName", "Home services"),
                Map.entry("addressLabel", "Home"),
                Map.entry("addressLine", "12 Market Road"),
                Map.entry("locality", "Central"),
                Map.entry("city", "Mysuru"),
                Map.entry("state", "Karnataka"),
                Map.entry("pincode", "570001"),
                Map.entry("currencyCode", "INR"),
                Map.entry("inspectionFee", 100),
                Map.entry("inspectionFeeAccepted", true));
        Map<String, Object> acceptedBooking = Map.ofEntries(
                Map.entry("bookingId", 11),
                Map.entry("specialisationName", "Electrical repair"),
                Map.entry("appointmentStartDateTime", "2026-04-16T10:00:00"),
                Map.entry("bookingStatus", "ACCEPTED"),
                Map.entry("problemDescription", "Repair a wall socket"),
                Map.entry("locality", "Central"),
                Map.entry("city", "Mysuru"),
                Map.entry("workerResponseReason", ""),
                Map.entry("cancellationReason", ""),
                Map.entry("rescheduleStatus", "APPROVED"));
        Map<String, Object> inspection = Map.ofEntries(
                Map.entry("inspectionId", 31),
                Map.entry("bookingId", 11),
                Map.entry("createdAt", "2026-04-16T10:00:00"),
                Map.entry("inspectionStatus", "IN_PROGRESS"),
                Map.entry("inspectionFindings", "Worn connector"),
                Map.entry("diagnosis", "Connector is damaged"),
                Map.entry("recommendedWork", "Replace connector"),
                Map.entry("additionalNotes", "Bring spare parts"),
                Map.entry("startedAt", "2026-04-16T10:30:00"),
                Map.entry("completedAt", ""),
                Map.entry("latestQuotationStatus", ""),
                Map.entry("booking", Map.of(
                        "problemDescription", "Repair a wall socket",
                        "appointmentStartDateTime", "2026-04-16T10:00:00")));
        Map<String, Object> quotation = Map.ofEntries(
                Map.entry("quotationId", 41),
                Map.entry("inspectionId", 31),
                Map.entry("bookingId", 11),
                Map.entry("revisionNumber", 1),
                Map.entry("quotationStatus", "DRAFT"),
                Map.entry("workDescription", "Replace connector"),
                Map.entry("labourCharges", 125.50),
                Map.entry("materialCharges", 200.00),
                Map.entry("additionalCharges", 0.00),
                Map.entry("currencyCode", "INR"),
                Map.entry("totalAmount", 325.50),
                Map.entry("termsAndConditions", ""),
                Map.entry("customerDecisionNote", ""),
                Map.entry("revisionRequestReason", ""),
                Map.entry("chargeItems", List.of()),
                Map.entry("hasJob", false));
        Map<String, Object> job = Map.ofEntries(
                Map.entry("jobId", 51),
                Map.entry("bookingId", 11),
                Map.entry("quotationId", 41),
                Map.entry("inspectionId", 31),
                Map.entry("jobStatus", "NOT_STARTED"),
                Map.entry("workDescription", "Replace connector"),
                Map.entry("currencyCode", "INR"),
                Map.entry("totalAmount", 325.50),
                Map.entry("inspectionFee", 50.00),
                Map.entry("totalPayableAmount", 375.50),
                Map.entry("paymentMethod", "CASH"),
                Map.entry("confirmedPaymentAmount", 375.50),
                Map.entry("customerWorkAccepted", false),
                Map.entry("customerWorkIssue", ""),
                Map.entry("customerPaymentConfirmed", false),
                Map.entry("workerPaymentConfirmed", false),
                Map.entry("startedAt", ""),
                Map.entry("completionSubmittedAt", ""),
                Map.entry("completedAt", ""),
                Map.entry("progressHistory", List.of()));
        Map<String, Object> opportunity = Map.ofEntries(
                Map.entry("opportunityId", 61),
                Map.entry("title", "Electrical repair"),
                Map.entry("categoryName", "Home services"),
                Map.entry("city", "Mysuru"),
                Map.entry("status", "OPEN"),
                Map.entry("interestCount", 2),
                Map.entry("description", "Repair a damaged socket"),
                Map.entry("minimumBudget", 100),
                Map.entry("maximumBudget", 300),
                Map.entry("preferredDate", "2026-04-20"),
                Map.entry("preferredTimeSlot", "MORNING"),
                Map.entry("addressLine", "12 Market Road"),
                Map.entry("landmark", ""),
                Map.entry("locality", "Central"),
                Map.entry("state", "Karnataka"),
                Map.entry("pincode", ""),
                Map.entry("createdAt", "2026-04-15T10:00:00"),
                Map.entry("alreadyInterested", false));
        Map<String, Object> interest = Map.of(
                "interestId", 71,
                "opportunityId", 61,
                "opportunityTitle", "Electrical repair",
                "createdAt", "2026-04-15T10:00:00",
                "status", "PENDING",
                "message", "Available tomorrow");
        Map<String, Object> review = Map.of(
                "customerName", "Customer Example",
                "jobId", 51,
                "createdAt", "2026-04-20T12:00:00",
                "rating", 5,
                "comment", "Excellent work");
        Map<String, Object> complaint = Map.of(
                "subject", "Service concern",
                "jobId", 51,
                "createdAt", "2026-04-20T12:00:00",
                "status", "OPEN",
                "description", "Follow-up required",
                "resolutionNotes", "");
        Map<String, Map<String, Object>> fragments = Map.of(
                "worker/fragments/profile",
                Map.of("workerProfile", profile,
                        "workerUserProfile", userProfile),
                "worker/fragments/services",
                Map.of("workerProfile", profile,
                "workerServices", List.of(service),
                "workerSpecialisations",
                List.of(Map.of(
                        "specialisationId", 8,
                        "categoryName", "Home services",
                        "specialisationName", "Electrical repair"))),
                "worker/fragments/verification",
                Map.of("workerProfile", profile,
                "workerDocuments", List.of(document)),
                "worker/fragments/service-areas",
                Map.of("workerServiceAreas", List.of(serviceArea)),
                "worker/fragments/travel",
                Map.of("workerTravelOrigin", travelOrigin),
                "worker/fragments/availability",
                Map.of(
                        "workerAvailabilityStatus",
                        Map.of("availableForWork", true),
                        "workerSlotSettings",
                        Map.of("appointmentDurationMinutes", 60),
                        "workerWeeklySchedules", List.of(schedule),
                        "workerBlockedPeriods", List.of(blockedPeriod),
                        "workerDailySlots",
                        Map.of("availableForWork", true, "slots", List.of(slot)),
                        "availabilityDate", LocalDate.of(2026, 3, 15)),
                "worker/fragments/requests",
                Map.of(
                        "workerBookingRequests", List.of(incomingBooking),
                        "workerBookingHistory", List.of(acceptedBooking),
                        "workerRequestPage",
                        Map.of("number", 0, "totalPages", 1),
                        "workerHistoryPage",
                        Map.of("number", 0, "totalPages", 1)));
        Map<String, Map<String, Object>> lifecycleFragments =
                Map.ofEntries(
                        Map.entry("worker/fragments/inspections", Map.of(
                                "workerEligibleBookings",
                                List.of(acceptedBooking),
                                "workerInspections", List.of(inspection),
                                "workerInspectionPage",
                                Map.of("number", 0, "totalPages", 1))),
                        Map.entry("worker/fragments/quotations", Map.of(
                                "workerQuotationInspections", List.of(
                                        Map.of("inspectionId", 31,
                                                "bookingId", 11,
                                                "latestQuotationStatus", "")),
                                "workerQuotationHistory",
                                List.of(quotation))),
                        Map.entry("worker/fragments/jobs", Map.of(
                                "workerJobs", List.of(job))),
                        Map.entry("worker/fragments/opportunities", Map.of(
                                "workerOpportunities", List.of(opportunity))),
                        Map.entry("worker/fragments/interests", Map.of(
                                "workerInterests", List.of(interest))),
                        Map.entry("worker/fragments/reviews", Map.of(
                                "workerReviews", List.of(review),
                                "workerComplaints", List.of(complaint),
                                "workerJobs", List.of(job))));

        for (Map.Entry<String, Map<String, Object>> fragment
                : fragments.entrySet()) {
            assertRendered(engine, fragment.getKey(), fragment.getValue());
        }
        for (Map.Entry<String, Map<String, Object>> fragment
                : lifecycleFragments.entrySet()) {
            assertRendered(engine, fragment.getKey(), fragment.getValue());
        }
        assertRendered(engine, "worker/fragments/travel",
                Map.of("workerTravelOrigin", Map.of()));
    }

    @Test
    void travelFragmentAllowsInitialOriginRequestWithoutAnActiveOrigin() {
        String html = render(
                "worker/fragments/travel",
                Map.of(
                        "workerTravelOrigin", Map.of(),
                        "workerTravelOriginActive", false,
                        "workerTravelOriginRequests", List.of(),
                        "workerTravelOriginRequestsLoaded", true));

        assertTrue(html.contains("id=\"workerOriginForm\""));
        assertTrue(html.contains("No approved travel origin is active yet."));
    }

    @Test
    void workerAssistanceCardRemainsAValidNavigationLink() {
        String html = render(
                "fragments/dashboard-sidebar",
                Map.of("role", "WORKER", "activeNav", "overview"));

        assertTrue(html.matches(
                "(?s).*<a[^>]*class=\"kc-sidebar-help\"[^>]*>.*?</a>.*"));
    }

    private void assertRendered(
            SpringTemplateEngine engine,
            String template,
            Map<String, Object> variables) {
        assertFalse(render(engine, template, variables).isBlank(), template);
    }

    private String render(
            String template,
            Map<String, Object> variables) {
        ClassLoaderTemplateResolver resolver =
                new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode(TemplateMode.HTML);
        resolver.setCacheable(false);

        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(resolver);
        return render(engine, template, variables);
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
