package com.example.demo.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.math.BigDecimal;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import com.example.demo.service.AdminWorkspaceApiService;

class AdminWorkspaceControllerTest {

    private AdminWorkspaceApiService api;
    private AdminWorkspaceController controller;
    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        api = mock(AdminWorkspaceApiService.class);
        controller = new AdminWorkspaceController(api);
        session = new MockHttpSession();
        session.setAttribute("KC_JWT", "admin-token");
    }

    @Test
    void customerStatusActionUsesFixedBackendRouteAndReason() {
        RedirectAttributesModelMap flash = new RedirectAttributesModelMap();

        String redirect = controller.updateUserStatus(
                "customer", 12L, "block", "Repeated policy violations",
                session, flash);

        assertEquals("redirect:/admin/dashboard?tab=customers", redirect);
        verify(api).request(
                eq("admin-token"),
                eq("/api/admin/customers/12/block"),
                eq(HttpMethod.PATCH),
                eq(Map.of("reason", "Repeated policy violations")));
        assertEquals("Account status updated.", flash.getFlashAttributes()
                .get("adminSuccess"));
    }

    @Test
    void documentPreviewIsProxiedWithoutCachingOrStoragePath() {
        byte[] file = new byte[] {1, 2, 3};
        HttpHeaders upstreamHeaders = new HttpHeaders();
        upstreamHeaders.setContentType(MediaType.APPLICATION_PDF);
        org.mockito.Mockito.when(api.getDocument(
                "admin-token", "identity", 4L, false))
                .thenReturn(new ResponseEntity<>(
                        file, upstreamHeaders, org.springframework.http.HttpStatus.OK));

        ResponseEntity<byte[]> response = controller.previewDocument(
                "identity", 4L, session);

        assertEquals(file.length, response.getBody().length);
        assertEquals(MediaType.APPLICATION_PDF, response.getHeaders().getContentType());
        assertTrue(response.getHeaders().getCacheControl().contains("no-store"));
        assertEquals("nosniff",
                response.getHeaders().getFirst("X-Content-Type-Options"));
        assertTrue(response.getHeaders().getContentDisposition().getFilename()
                .contains("verification-document-4"));
        verify(api).getDocument("admin-token", "identity", 4L, false);
    }

    @Test
    void invalidFeeRangeIsRejectedBeforeBackendCall() {
        RedirectAttributesModelMap flash = new RedirectAttributesModelMap();

        String redirect = controller.saveGlobalFeeConfiguration(
                "create",
                new BigDecimal("10.00"),
                new BigDecimal("2.00"),
                new BigDecimal("30.00"),
                new BigDecimal("20.00"),
                session,
                flash);

        assertEquals("redirect:/admin/dashboard?tab=fees", redirect);
        assertTrue(flash.getFlashAttributes().containsKey("adminError"));
        verifyNoInteractions(api);
    }

    @Test
    void categoryCreationUsesExistingCategoryApi() {
        RedirectAttributesModelMap flash = new RedirectAttributesModelMap();

        String redirect = controller.createCategory(
                "Home services", "Repairs and maintenance", session, flash);

        assertEquals("redirect:/admin/dashboard?tab=categories", redirect);
        verify(api).request(
                eq("admin-token"),
                eq("/api/admin/service-categories"),
                eq(HttpMethod.POST),
                eq(Map.of("categoryName", "Home services",
                        "description", "Repairs and maintenance")));
    }

    @Test
    void complaintResolutionUsesExistingAdminEndpoint() {
        RedirectAttributesModelMap flash = new RedirectAttributesModelMap();

        String redirect = controller.updateComplaint(
                19L, "RESOLVED", "Issue was reviewed",
                session, flash);

        assertEquals(
                "redirect:/admin/dashboard?tab=complaints&complaintId=19",
                redirect);
        verify(api).request(
                eq("admin-token"),
                eq("/api/admin/complaints/19/status"),
                eq(HttpMethod.PATCH),
                eq(Map.of("status", "RESOLVED",
                        "resolutionNotes", "Issue was reviewed")));
    }

    @Test
    void verificationDecisionUsesTheExistingWorkerReviewApi() {
        RedirectAttributesModelMap flash = new RedirectAttributesModelMap();

        String redirect = controller.reviewVerification(
                "skills", 44L, "approve", "Certificate matches",
                session, flash);

        assertEquals("redirect:/admin/dashboard?tab=skills", redirect);
        verify(api).request(
                eq("admin-token"),
                eq("/api/admin/worker-verification/skills/"
                        + "documents/44/approve"),
                eq(HttpMethod.POST),
                eq(Map.of("reason", "Certificate matches")));
    }

    @Test
    void adminProfilePhotoUploadUsesAuthenticatedBackendProxy() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "admin.png", "image/png", new byte[] {1, 2, 3});
        RedirectAttributesModelMap flash = new RedirectAttributesModelMap();

        String redirect = controller.uploadProfilePhoto(
                file, session, flash);

        assertEquals(
                "redirect:/admin/dashboard?tab=account",
                redirect);
        verify(api).uploadProfilePhoto("admin-token", file);
        assertEquals("Admin profile photo updated.",
                flash.getFlashAttributes().get("adminSuccess"));
    }

    @Test
    void adminProfilePhotoPreviewIsPrivateAndNotCached() {
        HttpHeaders upstreamHeaders = new HttpHeaders();
        upstreamHeaders.setContentType(MediaType.IMAGE_PNG);
        org.mockito.Mockito.when(api.getProfilePhoto("admin-token"))
                .thenReturn(new ResponseEntity<>(
                        new byte[] {1, 2, 3},
                        upstreamHeaders,
                        org.springframework.http.HttpStatus.OK));

        ResponseEntity<byte[]> response =
                controller.profilePhoto(session);

        assertEquals(MediaType.IMAGE_PNG, response.getHeaders().getContentType());
        assertTrue(response.getHeaders().getCacheControl().contains("no-store"));
        assertEquals("nosniff",
                response.getHeaders().getFirst("X-Content-Type-Options"));
        verify(api).getProfilePhoto("admin-token");
    }

    @Test
    void validGlobalFeeUpdateUsesBackendValidationAndExistingApiContract() {
        RedirectAttributesModelMap flash = new RedirectAttributesModelMap();
        Map<String, Object> feeRequest = Map.of(
                "baseInspectionFee", new BigDecimal("100.00"),
                "travelChargePerKm", new BigDecimal("2.50"),
                "minimumInspectionFee", new BigDecimal("100.00"),
                "maximumInspectionFee", new BigDecimal("500.00"));

        String redirect = controller.saveGlobalFeeConfiguration(
                "update",
                new BigDecimal("100.00"),
                new BigDecimal("2.50"),
                new BigDecimal("100.00"),
                new BigDecimal("500.00"),
                session,
                flash);

        assertEquals("redirect:/admin/dashboard?tab=fees", redirect);
        verify(api).request(
                eq("admin-token"),
                eq("/api/admin/inspection-fees"),
                eq(HttpMethod.PUT),
                eq(feeRequest));
    }

    @Test
    void specialisationCreationPreservesSelectedCategoryMapping() {
        RedirectAttributesModelMap flash = new RedirectAttributesModelMap();

        String redirect = controller.createSpecialisation(
                3L, "Electrical repair", "Small electrical repairs",
                session, flash);

        assertEquals(
                "redirect:/admin/dashboard?tab=categories&categoryId=3",
                redirect);
        verify(api).request(
                eq("admin-token"),
                eq("/api/admin/service-categories/specialisations"),
                eq(HttpMethod.POST),
                eq(Map.of("categoryId", 3L,
                        "specialisationName", "Electrical repair",
                        "description", "Small electrical repairs")));
    }
}
