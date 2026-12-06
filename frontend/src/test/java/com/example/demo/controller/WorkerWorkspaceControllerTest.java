package com.example.demo.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import com.example.demo.service.WorkerWorkspaceApiService;
import com.fasterxml.jackson.databind.ObjectMapper;

class WorkerWorkspaceControllerTest {

    private WorkerWorkspaceApiService api;
    private WorkerWorkspaceController controller;
    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        api = org.mockito.Mockito.mock(WorkerWorkspaceApiService.class);
        controller = new WorkerWorkspaceController(api, new ObjectMapper());
        session = new MockHttpSession();
        session.setAttribute("KC_JWT", "worker-jwt");
    }

    @Test
    void acceptingBookingUsesWorkerSessionAndReturnsToRequests() {
        RedirectAttributesModelMap redirect =
                new RedirectAttributesModelMap();

        String result = controller.acceptBooking(91L, session, redirect);

        assertEquals("redirect:/worker/dashboard?tab=requests", result);
        assertEquals("Booking accepted.",
                redirect.getFlashAttributes().get("workerSuccess"));
        verify(api).acceptWorkerBooking("worker-jwt", 91L);
    }

    @Test
    void rejectingBookingSendsRequiredReason() {
        RedirectAttributesModelMap redirect =
                new RedirectAttributesModelMap();

        String result = controller.rejectBooking(
                91L, "  Outside service area  ", session, redirect);

        assertEquals("redirect:/worker/dashboard?tab=requests", result);
        verify(api).rejectWorkerBooking(
                "worker-jwt", 91L, "Outside service area");
    }

    @Test
    void reschedulingProposalUsesBackendRequestFieldNames() {
        RedirectAttributesModelMap redirect =
                new RedirectAttributesModelMap();

        String result = controller.requestBookingReschedule(
                91L,
                "2026-04-15T10:00",
                "2026-04-15T11:00",
                "Schedule change",
                session,
                redirect);

        assertEquals("redirect:/worker/dashboard?tab=requests", result);
        verify(api).requestWorkerBookingReschedule(
                "worker-jwt",
                91L,
                Map.of(
                        "proposedStartDateTime", "2026-04-15T10:00",
                        "proposedEndDateTime", "2026-04-15T11:00",
                        "reason", "Schedule change"));
    }

    @Test
    void blockedPeriodFormUsesBackendPayloadAndReturnsToAvailability() {
        RedirectAttributesModelMap redirect =
                new RedirectAttributesModelMap();

        String result = controller.addBlockedPeriod(
                "2026-03-15T10:00",
                "2026-03-15T11:00",
                "Personal appointment",
                session,
                redirect);

        assertEquals("redirect:/worker/dashboard?tab=availability", result);
        assertEquals("Blocked period added.",
                redirect.getFlashAttributes().get("workerSuccess"));
        verify(api).addBlockedPeriod("worker-jwt", Map.of(
                "startDateTime", "2026-03-15T10:00",
                "endDateTime", "2026-03-15T11:00",
                "reason", "Personal appointment"));
    }

    @Test
    void invalidTravelCoordinatesAreReportedWithoutCallingBackend() {
        RedirectAttributesModelMap redirect =
                new RedirectAttributesModelMap();
        MockMultipartFile proof = new MockMultipartFile(
                "proofFile", "address.pdf", "application/pdf",
                "%PDF-1.4".getBytes());

        String result = controller.saveTravelOrigin(
                "12 Market Road",
                "",
                "Central",
                "Mysuru",
                "Karnataka",
                "570001",
                "not-a-number",
                "76.6",
                "",
                proof,
                session,
                redirect);

        assertEquals("redirect:/worker/dashboard?tab=travel", result);
        assertEquals("Latitude must be a valid number.",
                redirect.getFlashAttributes().get("workerError"));
        verifyNoInteractions(api);
    }

    @Test
    void validTravelOriginUploadsProofAndSubmitsReviewRequest()
            throws Exception {
        RedirectAttributesModelMap redirect =
                new RedirectAttributesModelMap();
        MockMultipartFile proof = new MockMultipartFile(
                "proofFile", "address.pdf", "application/pdf",
                "%PDF-1.4".getBytes());
        when(api.uploadDocument(
                "worker-jwt",
                "ADDRESS_PROOF",
                proof.getBytes(),
                "address.pdf",
                "application/pdf",
                null))
                .thenReturn(new ObjectMapper().readTree(
                        "{\"documentId\":44}"));

        String result = controller.saveTravelOrigin(
                "12 Market Road",
                "",
                "Central",
                "Mysuru",
                "Karnataka",
                "570001",
                "12.3",
                "76.6",
                "",
                proof,
                session,
                redirect);

        Map<String, Object> request = new LinkedHashMap<>();
        request.put("addressLine", "12 Market Road");
        request.put("landmark", null);
        request.put("locality", "Central");
        request.put("city", "Mysuru");
        request.put("state", "Karnataka");
        request.put("pincode", "570001");
        request.put("latitude", 12.3);
        request.put("longitude", 76.6);
        request.put("proofDocumentId", 44L);
        request.put("explanation", null);

        assertEquals("redirect:/worker/dashboard?tab=travel", result);
        assertEquals("Travel-origin change submitted for Admin review.",
                redirect.getFlashAttributes().get("workerSuccess"));
        verify(api).submitTravelOriginRequest("worker-jwt", request);
    }

    @Test
    void unsupportedDocumentTypeIsRejectedBeforeUpload() {
        RedirectAttributesModelMap redirect =
                new RedirectAttributesModelMap();
        MockMultipartFile file = new MockMultipartFile(
                "file", "notes.txt", "text/plain", "notes".getBytes());

        String result = controller.uploadDocument(
                "IDENTITY", file, "proof", session, redirect);

        assertEquals("redirect:/worker/dashboard?tab=verification", result);
        assertEquals("Choose a supported JPEG, PNG, or PDF file.",
                redirect.getFlashAttributes().get("workerError"));
        verify(api, never()).uploadDocument(
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.any());
    }

    @Test
    void completingInspectionUsesBackendRequestFields() {
        RedirectAttributesModelMap redirect =
                new RedirectAttributesModelMap();

        String result = controller.completeInspection(
                17L,
                "Cracked fitting",
                "Worn connector",
                "Replace connector",
                "  Bring spare parts  ",
                session,
                redirect);

        assertEquals("redirect:/worker/dashboard?tab=inspections", result);
        verify(api).completeWorkerInspection("worker-jwt", 17L, Map.of(
                "inspectionFindings", "Cracked fitting",
                "diagnosis", "Worn connector",
                "recommendedWork", "Replace connector",
                "additionalNotes", "Bring spare parts"));
    }

    @Test
    void quotationDraftPreservesDecimalAndChargeItemPayload() {
        RedirectAttributesModelMap redirect =
                new RedirectAttributesModelMap();

        String result = controller.createQuotationDraft(
                17L,
                "125.50",
                "200.00",
                "0.00",
                "Replace the damaged part",
                "Parts subject to inspection",
                List.of("Connector"),
                List.of("45.25"),
                session,
                redirect);

        assertEquals("redirect:/worker/dashboard?tab=quotations", result);
        verify(api).createWorkerQuotationDraft("worker-jwt", 17L,
                Map.of(
                        "labourCharges", new BigDecimal("125.50"),
                        "materialCharges", new BigDecimal("200.00"),
                        "additionalCharges", new BigDecimal("0.00"),
                        "workDescription", "Replace the damaged part",
                        "termsAndConditions", "Parts subject to inspection",
                        "chargeItems", List.of(Map.of(
                                "description", "Connector",
                                "amount", new BigDecimal("45.25")))));
    }

    @Test
    void invalidOtpIsRejectedBeforeCallingBackend() {
        RedirectAttributesModelMap redirect =
                new RedirectAttributesModelMap();

        String result = controller.verifyJobOtp(
                72L, "12345x", session, redirect);

        assertEquals("redirect:/worker/dashboard?tab=active-jobs", result);
        assertEquals(
                "Enter the six-digit OTP shared by the customer.",
                redirect.getFlashAttributes().get("workerError"));
        verifyNoInteractions(api);
    }

    @Test
    void workerPaymentConfirmationUsesBackendAmountAndOfflineMethod() {
        RedirectAttributesModelMap redirect =
                new RedirectAttributesModelMap();

        String result = controller.confirmJobPayment(
                72L, "UPI", "325.75", session, redirect);

        assertEquals("redirect:/worker/dashboard?tab=active-jobs", result);
        assertEquals(
                "Your offline payment confirmation was recorded. This is not gateway settlement.",
                redirect.getFlashAttributes().get("workerSuccess"));
        verify(api).confirmWorkerJobPayment("worker-jwt", 72L, Map.of(
                "paymentMethod", "UPI",
                "amount", new BigDecimal("325.75")));
    }

    @Test
    void invalidOfflinePaymentAmountReturnsAnErrorWithoutCallingBackend() {
        RedirectAttributesModelMap redirect =
                new RedirectAttributesModelMap();

        String result = controller.confirmJobPayment(
                72L, "UPI", "not-an-amount", session, redirect);

        assertEquals("redirect:/worker/dashboard?tab=active-jobs", result);
        assertEquals(
                "Payment amount must be a valid amount.",
                redirect.getFlashAttributes().get("workerError"));
        verifyNoInteractions(api);
    }

    @Test
    void workerComplaintUsesTheOwnedJobRouteAndValidatedFields() {
        RedirectAttributesModelMap redirect =
                new RedirectAttributesModelMap();

        String result = controller.createComplaint(
                72L, "  Service concern  ", "  Follow-up required  ",
                session, redirect);

        assertEquals("redirect:/worker/dashboard?tab=reviews", result);
        verify(api).createWorkerComplaint("worker-jwt", 72L, Map.of(
                "subject", "Service concern",
                "description", "Follow-up required"));
    }
}
