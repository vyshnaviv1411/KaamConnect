package com.example.demo.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Map;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.service.AdminWorkspaceApiService;

@Controller
public class AdminWorkspaceController {

    private final AdminWorkspaceApiService adminApi;

    public AdminWorkspaceController(AdminWorkspaceApiService adminApi) {
        this.adminApi = adminApi;
    }

    @PostMapping("/admin/workspace/users/{type}/{userId}/{action}")
    public String updateUserStatus(
            @PathVariable String type,
            @PathVariable Long userId,
            @PathVariable String action,
            @RequestParam String reason,
            HttpSession session,
            RedirectAttributes redirect) {
        String base = switch (type) {
            case "customer" -> "/api/admin/customers/";
            case "worker" -> "/api/admin/workers/";
            default -> throw new ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND);
        };
        if (!"activate".equals(action)
                && !"deactivate".equals(action)
                && !"block".equals(action)
                && !"unblock".equals(action)) {
            throw new ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND);
        }

        return submit(session, redirect,
                "redirect:/admin/dashboard?tab="
                        + ("customer".equals(type) ? "customers" : "workers"),
                () -> adminApi.request(
                        jwt(session),
                        base + userId + "/" + action,
                        HttpMethod.PATCH,
                        Map.of("reason", reason)),
                "Account status updated.");
    }

    @PostMapping("/admin/workspace/verification/{type}/documents/{documentId}/{decision}")
    public String reviewVerification(
            @PathVariable String type,
            @PathVariable Long documentId,
            @PathVariable String decision,
            @RequestParam String reason,
            HttpSession session,
            RedirectAttributes redirect) {
        if (!"identity".equals(type) && !"skills".equals(type)) {
            throw new ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND);
        }
        if (!"approve".equals(decision) && !"reject".equals(decision)) {
            throw new ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND);
        }
        String endpoint = "/api/admin/worker-verification/" + type
                + "/documents/" + documentId + "/" + decision;

        return submit(session, redirect,
                "redirect:/admin/dashboard?tab=" + type,
                () -> adminApi.request(jwt(session), endpoint,
                        HttpMethod.POST, Map.of("reason", reason)),
                "Verification review saved.");
    }

    @PostMapping("/admin/workspace/verification/{type}/workers/{workerId}/request-reverification")
    public String requestReverification(
            @PathVariable String type,
            @PathVariable Long workerId,
            @RequestParam String reason,
            HttpSession session,
            RedirectAttributes redirect) {
        if (!"identity".equals(type) && !"skills".equals(type)) {
            throw new ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND);
        }
        String endpoint = "/api/admin/worker-verification/" + type
                + "/workers/" + workerId + "/request-reverification";
        return submit(session, redirect,
                "redirect:/admin/dashboard?tab=workers&workerId=" + workerId,
                () -> adminApi.request(jwt(session), endpoint,
                        HttpMethod.POST, Map.of("reason", reason)),
                "Reverification requested.");
    }

    @GetMapping("/admin/workspace/documents/{type}/{documentId}")
    public ResponseEntity<byte[]> previewDocument(
            @PathVariable String type,
            @PathVariable Long documentId,
            HttpSession session) {
        return proxyDocument(type, documentId, false, session);
    }

    @GetMapping("/admin/workspace/documents/{type}/{documentId}/download")
    public ResponseEntity<byte[]> downloadDocument(
            @PathVariable String type,
            @PathVariable Long documentId,
            HttpSession session) {
        return proxyDocument(type, documentId, true, session);
    }

    @PostMapping("/admin/workspace/categories")
    public String createCategory(
            @RequestParam String categoryName,
            @RequestParam(required = false) String description,
            HttpSession session,
            RedirectAttributes redirect) {
        return submit(session, redirect,
                "redirect:/admin/dashboard?tab=categories",
                () -> adminApi.request(jwt(session),
                        "/api/admin/service-categories", HttpMethod.POST,
                        Map.of("categoryName", categoryName,
                                "description", description == null ? "" : description)),
                "Service category created.");
    }

    @PostMapping("/admin/workspace/categories/{categoryId}")
    public String updateCategory(
            @PathVariable Long categoryId,
            @RequestParam String categoryName,
            @RequestParam(required = false) String description,
            HttpSession session,
            RedirectAttributes redirect) {
        return submit(session, redirect,
                "redirect:/admin/dashboard?tab=categories&categoryId=" + categoryId,
                () -> adminApi.request(jwt(session),
                        "/api/admin/service-categories/" + categoryId,
                        HttpMethod.PUT,
                        Map.of("categoryName", categoryName,
                                "description", description == null ? "" : description)),
                "Service category updated.");
    }

    @PostMapping("/admin/workspace/categories/{categoryId}/status")
    public String updateCategoryStatus(
            @PathVariable Long categoryId,
            @RequestParam boolean active,
            HttpSession session,
            RedirectAttributes redirect) {
        String action = active ? "activate" : "deactivate";
        return submit(session, redirect,
                "redirect:/admin/dashboard?tab=categories&categoryId=" + categoryId,
                () -> adminApi.request(jwt(session),
                        "/api/admin/service-categories/" + categoryId + "/" + action,
                        HttpMethod.PATCH, null),
                active ? "Category activated." : "Category deactivated.");
    }

    @PostMapping("/admin/workspace/categories/{categoryId}/specialisations")
    public String createSpecialisation(
            @PathVariable Long categoryId,
            @RequestParam String specialisationName,
            @RequestParam(required = false) String description,
            HttpSession session,
            RedirectAttributes redirect) {
        return submit(session, redirect,
                "redirect:/admin/dashboard?tab=categories&categoryId=" + categoryId,
                () -> adminApi.request(jwt(session),
                        "/api/admin/service-categories/specialisations",
                        HttpMethod.POST,
                        Map.of("categoryId", categoryId,
                                "specialisationName", specialisationName,
                                "description", description == null ? "" : description)),
                "Specialisation created.");
    }

    @PostMapping("/admin/workspace/specialisations/{specialisationId}")
    public String updateSpecialisation(
            @PathVariable Long specialisationId,
            @RequestParam Long categoryId,
            @RequestParam String specialisationName,
            @RequestParam(required = false) String description,
            HttpSession session,
            RedirectAttributes redirect) {
        return submit(session, redirect,
                "redirect:/admin/dashboard?tab=categories&categoryId=" + categoryId,
                () -> adminApi.request(jwt(session),
                        "/api/admin/service-categories/specialisations/"
                                + specialisationId,
                        HttpMethod.PUT,
                        Map.of("categoryId", categoryId,
                                "specialisationName", specialisationName,
                                "description", description == null ? "" : description)),
                "Specialisation updated.");
    }

    @PostMapping("/admin/workspace/specialisations/{specialisationId}/status")
    public String updateSpecialisationStatus(
            @PathVariable Long specialisationId,
            @RequestParam Long categoryId,
            @RequestParam boolean active,
            HttpSession session,
            RedirectAttributes redirect) {
        String action = active ? "activate" : "deactivate";
        return submit(session, redirect,
                "redirect:/admin/dashboard?tab=categories&categoryId=" + categoryId,
                () -> adminApi.request(jwt(session),
                        "/api/admin/service-categories/specialisations/"
                                + specialisationId + "/" + action,
                        HttpMethod.PATCH, null),
                active ? "Specialisation activated." : "Specialisation deactivated.");
    }

    @PostMapping("/admin/workspace/fees/global")
    public String saveGlobalFeeConfiguration(
            @RequestParam String operation,
            @RequestParam BigDecimal baseInspectionFee,
            @RequestParam BigDecimal travelChargePerKm,
            @RequestParam BigDecimal minimumInspectionFee,
            @RequestParam BigDecimal maximumInspectionFee,
            HttpSession session,
            RedirectAttributes redirect) {
        String destination = "redirect:/admin/dashboard?tab=fees";
        if (!validFeeRange(minimumInspectionFee, maximumInspectionFee,
                destination, redirect)) {
            return destination;
        }
        HttpMethod method = feeMethod(operation);
        return submit(session, redirect, destination,
                () -> adminApi.request(jwt(session),
                        "/api/admin/inspection-fees", method,
                        feeBody(baseInspectionFee, travelChargePerKm,
                                minimumInspectionFee, maximumInspectionFee)),
                "Global inspection fees saved.");
    }

    @PostMapping("/admin/workspace/fees/categories/{categoryId}")
    public String saveCategoryFeeConfiguration(
            @PathVariable Long categoryId,
            @RequestParam String operation,
            @RequestParam BigDecimal baseInspectionFee,
            @RequestParam BigDecimal travelChargePerKm,
            @RequestParam BigDecimal minimumInspectionFee,
            @RequestParam BigDecimal maximumInspectionFee,
            @RequestParam(defaultValue = "true") boolean active,
            HttpSession session,
            RedirectAttributes redirect) {
        String destination = "redirect:/admin/dashboard?tab=fees";
        if (!validFeeRange(minimumInspectionFee, maximumInspectionFee,
                destination, redirect)) {
            return destination;
        }
        HttpMethod method = feeMethod(operation);
        Map<String, Object> body = feeBody(baseInspectionFee,
                travelChargePerKm, minimumInspectionFee,
                maximumInspectionFee);
        body.put("active", active);
        String endpoint = "/api/admin/inspection-fee/categories/"
                + categoryId;
        return submit(session, redirect, destination,
                () -> adminApi.request(jwt(session), endpoint, method, body),
                "Category inspection fees saved.");
    }

    @PostMapping("/admin/workspace/fees/categories/{categoryId}/status")
    public String updateCategoryFeeStatus(
            @PathVariable Long categoryId,
            @RequestParam boolean active,
            HttpSession session,
            RedirectAttributes redirect) {
        return submit(session, redirect,
                "redirect:/admin/dashboard?tab=fees",
                () -> adminApi.request(jwt(session),
                        "/api/admin/inspection-fee/categories/" + categoryId
                                + "/status",
                        HttpMethod.PATCH, Map.of("active", active)),
                active ? "Category inspection fee activated."
                        : "Category inspection fee deactivated.");
    }

    @PostMapping("/admin/workspace/complaints/{complaintId}")
    public String updateComplaint(
            @PathVariable Long complaintId,
            @RequestParam String status,
            @RequestParam(required = false) String resolutionNotes,
            HttpSession session,
            RedirectAttributes redirect) {
        return submit(session, redirect,
                "redirect:/admin/dashboard?tab=complaints&complaintId="
                        + complaintId,
                () -> adminApi.request(jwt(session),
                        "/api/admin/complaints/" + complaintId + "/status",
                        HttpMethod.PATCH,
                        Map.of("status", status,
                                "resolutionNotes", resolutionNotes == null
                                        ? "" : resolutionNotes)),
                "Complaint status updated.");
    }

    @PostMapping("/admin/workspace/travel-origin/{requestId}/{decision}")
    public String reviewTravelOrigin(
            @PathVariable Long requestId,
            @PathVariable String decision,
            @RequestParam(required = false) String reason,
            HttpSession session,
            RedirectAttributes redirect) {
        if (!"approve".equals(decision) && !"reject".equals(decision)) {
            throw new ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND);
        }
        if ("reject".equals(decision)
                && (reason == null || reason.isBlank())) {
            redirect.addFlashAttribute(
                    "adminError", "A rejection reason is required.");
            return "redirect:/admin/dashboard?tab=travel-origin";
        }
        return submit(session, redirect,
                "redirect:/admin/dashboard?tab=travel-origin",
                () -> adminApi.request(
                        jwt(session),
                        "/api/admin/travel-origin-requests/"
                                + requestId + "/" + decision,
                        HttpMethod.PATCH,
                        "reject".equals(decision)
                                ? Map.of("reason", reason) : null),
                "Travel-origin request "
                        + ("approve".equals(decision)
                                ? "approved." : "rejected."));
    }

    @GetMapping("/admin/workspace/travel-origin/documents/{documentId}/preview")
    public ResponseEntity<byte[]> previewTravelOriginProof(
            @PathVariable Long documentId,
            HttpSession session) {
        try {
            ResponseEntity<byte[]> upstream =
                    adminApi.getTravelOriginProof(jwt(session), documentId);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(
                    safeContentType(upstream.getHeaders().getContentType()));
            headers.setCacheControl(
                    "private, no-store, no-cache, must-revalidate");
            headers.set("X-Content-Type-Options", "nosniff");
            headers.set("Content-Security-Policy",
                    "default-src 'none'; sandbox");
            headers.setContentDisposition(
                    ContentDisposition.inline()
                            .filename("travel-origin-proof-" + documentId)
                            .build());
            return new ResponseEntity<>(
                    upstream.getBody(), headers, upstream.getStatusCode());
        } catch (RestClientResponseException exception) {
            return new ResponseEntity<>(
                    null, new HttpHeaders(), exception.getStatusCode());
        }
    }

    @PostMapping("/admin/workspace/profile")
    public String updateProfile(
            @RequestParam String fullName,
            @RequestParam String phone,
            HttpSession session,
            RedirectAttributes redirect) {
        return submit(session, redirect,
                "redirect:/admin/dashboard?tab=account",
                () -> adminApi.request(jwt(session), "/api/admin/profile",
                        HttpMethod.PUT,
                        Map.of("fullName", fullName, "phone", phone)),
                "Admin profile updated.");
    }

    @PostMapping("/admin/workspace/profile/photo")
    public String uploadProfilePhoto(
            @RequestPart(value = "file", required = false) MultipartFile file,
            HttpSession session,
            RedirectAttributes redirect) {
        String destination = "redirect:/admin/dashboard?tab=account";
        if (file == null || file.isEmpty()) {
            redirect.addFlashAttribute("adminError",
                    "Please choose a profile photo to upload.");
            return destination;
        }
        if (file.getSize() > 5 * 1024 * 1024) {
            redirect.addFlashAttribute("adminError",
                    "Profile photo must be 5 MB or smaller.");
            return destination;
        }

        String contentType = file.getContentType();
        if (!MediaType.IMAGE_JPEG_VALUE.equalsIgnoreCase(contentType)
                && !MediaType.IMAGE_PNG_VALUE.equalsIgnoreCase(contentType)) {
            redirect.addFlashAttribute("adminError",
                    "Choose a JPEG or PNG profile photo.");
            return destination;
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException exception) {
            redirect.addFlashAttribute("adminError",
                    "The selected profile photo could not be read. "
                            + "Please choose it again.");
            return destination;
        }

        String filename = file.getOriginalFilename();
        if (filename == null || filename.isBlank()) {
            filename = "profile-photo";
        }
        String uploadFilename = filename;
        return submit(session, redirect, destination,
                () -> adminApi.uploadProfilePhoto(
                        jwt(session), bytes, uploadFilename, contentType),
                "Admin profile photo updated.");
    }

    @PostMapping("/admin/workspace/profile/photo/delete")
    public String deleteProfilePhoto(
            HttpSession session,
            RedirectAttributes redirect) {
        return submit(session, redirect,
                "redirect:/admin/dashboard?tab=account",
                () -> adminApi.deleteProfilePhoto(jwt(session)),
                "Admin profile photo removed.");
    }

    @GetMapping("/admin/workspace/profile/photo")
    public ResponseEntity<byte[]> profilePhoto(HttpSession session) {
        try {
            ResponseEntity<byte[]> upstream =
                    adminApi.getProfilePhoto(jwt(session));
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(
                    safeContentType(upstream.getHeaders().getContentType()));
            headers.setCacheControl(
                    "private, no-store, no-cache, must-revalidate");
            headers.set("X-Content-Type-Options", "nosniff");
            headers.setContentDisposition(
                    ContentDisposition.inline()
                            .filename("admin-profile-photo")
                            .build());
            return new ResponseEntity<>(
                    upstream.getBody(), headers, upstream.getStatusCode());
        } catch (RestClientResponseException exception) {
            HttpHeaders headers = new HttpHeaders();
            headers.setCacheControl("private, no-store");
            headers.set("X-Content-Type-Options", "nosniff");
            return new ResponseEntity<>(
                    null, headers, exception.getStatusCode());
        }
    }

    private ResponseEntity<byte[]> proxyDocument(
            String type,
            Long documentId,
            boolean download,
            HttpSession session) {
        if (!"identity".equals(type) && !"skills".equals(type)) {
            throw new ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND);
        }
        try {
            ResponseEntity<byte[]> upstream = adminApi.getDocument(
                    jwt(session), type, documentId, download);
            MediaType contentType = safeContentType(
                    upstream.getHeaders().getContentType());
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(contentType);
            headers.setCacheControl("private, no-store, no-cache, must-revalidate");
            headers.set("X-Content-Type-Options", "nosniff");
            headers.set("Content-Security-Policy", "default-src 'none'; sandbox");
            ContentDisposition.Builder disposition = download
                    ? ContentDisposition.attachment()
                    : ContentDisposition.inline();
            headers.setContentDisposition(disposition
                    .filename("verification-document-" + documentId)
                    .build());
            return new ResponseEntity<>(
                    upstream.getBody(), headers, upstream.getStatusCode());
        } catch (RestClientResponseException exception) {
            HttpHeaders headers = new HttpHeaders();
            headers.setCacheControl("private, no-store");
            headers.set("X-Content-Type-Options", "nosniff");
            HttpStatusCode status = exception.getStatusCode();
            return new ResponseEntity<>(null, headers, status);
        }
    }

    private MediaType safeContentType(MediaType contentType) {
        if (MediaType.APPLICATION_PDF.equals(contentType)
                || MediaType.IMAGE_JPEG.equals(contentType)
                || MediaType.IMAGE_PNG.equals(contentType)
                || MediaType.valueOf("image/webp").equals(contentType)) {
            return contentType;
        }
        return MediaType.APPLICATION_OCTET_STREAM;
    }

    private String submit(
            HttpSession session,
            RedirectAttributes redirect,
            String destination,
            Runnable action,
            String successMessage) {
        try {
            action.run();
            redirect.addFlashAttribute("adminSuccess", successMessage);
        } catch (RestClientResponseException exception) {
            redirect.addFlashAttribute("adminError",
                    "The Admin API rejected the request (HTTP "
                            + exception.getStatusCode().value()
                            + "). Check the submitted values and try again.");
        } catch (RestClientException | IllegalStateException exception) {
            redirect.addFlashAttribute("adminError",
                    "The request could not be completed. "
                            + "Check the backend connection and try again.");
        }
        return destination;
    }

    private HttpMethod feeMethod(String operation) {
        return switch (operation) {
            case "create" -> HttpMethod.POST;
            case "update" -> HttpMethod.PUT;
            default -> throw new ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    "Unsupported fee operation.");
        };
    }

    private Map<String, Object> feeBody(
            BigDecimal baseInspectionFee,
            BigDecimal travelChargePerKm,
            BigDecimal minimumInspectionFee,
            BigDecimal maximumInspectionFee) {
        return new java.util.LinkedHashMap<>(Map.of(
                "baseInspectionFee", baseInspectionFee,
                "travelChargePerKm", travelChargePerKm,
                "minimumInspectionFee", minimumInspectionFee,
                "maximumInspectionFee", maximumInspectionFee));
    }

    private boolean validFeeRange(
            BigDecimal minimum,
            BigDecimal maximum,
            String destination,
            RedirectAttributes redirect) {
        if (minimum == null || maximum == null
                || minimum.signum() < 0
                || maximum.signum() < 0
                || minimum.compareTo(maximum) > 0) {
            redirect.addFlashAttribute("adminError",
                    "Enter non-negative fees and ensure the maximum fee "
                            + "is at least the minimum fee.");
            return false;
        }
        return true;
    }

    private String jwt(HttpSession session) {
        return (String) session.getAttribute("KC_JWT");
    }
}
