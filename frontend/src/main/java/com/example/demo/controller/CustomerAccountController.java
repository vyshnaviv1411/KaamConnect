
package com.example.demo.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.client.RestClientResponseException;

import com.example.demo.service.CustomerWorkspaceApiService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/customer/account")
public class CustomerAccountController {

    private final CustomerWorkspaceApiService api;

    public CustomerAccountController(
            CustomerWorkspaceApiService api) {
        this.api = api;
    }

    private String jwt(HttpSession session) {
        Object token = session.getAttribute("KC_JWT");

        if (token == null || token.toString().isBlank()) {
            throw new IllegalStateException(
                    "Your session has expired. Please log in again."
            );
        }

        return token.toString();
    }

    private String dashboard() {
        return "redirect:/customer/dashboard?tab=account";
    }

    private void success(
            RedirectAttributes redirect,
            String message) {
        redirect.addFlashAttribute("accountSuccess", message);
    }

    private void failure(
            RedirectAttributes redirect,
            Exception exception) {

        String message =
                "We couldn't complete that action. Please try again.";

        if (exception instanceof RestClientResponseException response) {
            String body = response.getResponseBodyAsString();

            if (body != null && !body.isBlank()) {
                message = body;
            }
        } else if (exception.getMessage() != null) {
            message = exception.getMessage();
        }

        redirect.addFlashAttribute("accountError", message);
    }

    @PostMapping("/profile")
    public String updateProfile(
            @RequestParam String fullName,
            @RequestParam String phone,
            HttpSession session,
            RedirectAttributes redirect) {

        try {
            api.updateUserProfile(jwt(session), fullName.trim(), phone.trim());
            session.setAttribute("KC_FULL_NAME", fullName.trim());
            success(redirect, "Your personal details were updated.");
        } catch (Exception exception) {
            failure(redirect, exception);
        }

        return dashboard();
    }

    @PostMapping("/language")
    public String updateLanguage(
            @RequestParam String preferredLanguage,
            HttpSession session,
            RedirectAttributes redirect) {

        try {
            api.updateLanguage(jwt(session), preferredLanguage);
            success(redirect, "Your language preference was saved.");
        } catch (Exception exception) {
            failure(redirect, exception);
        }

        return dashboard();
    }

    @PostMapping("/photo")
    public String uploadPhoto(
            @RequestParam("file") MultipartFile file,
            HttpSession session,
            RedirectAttributes redirect) {

        try {
            if (file.isEmpty()) {
                throw new IllegalArgumentException(
                        "Please choose an image first."
                );
            }

            if (file.getSize() > 5 * 1024 * 1024) {
                throw new IllegalArgumentException(
                        "Profile photo must be 5 MB or smaller."
                );
            }

            String type = file.getContentType();

            if (type == null || !type.startsWith("image/")) {
                throw new IllegalArgumentException(
                        "Please upload a valid image."
                );
            }

            api.uploadProfilePhoto(
                    jwt(session),
                    file.getBytes(),
                    file.getOriginalFilename() == null
                            ? "profile-photo"
                            : file.getOriginalFilename(),
                    type
            );

            success(redirect, "Your profile photo was uploaded.");
        } catch (Exception exception) {
            failure(redirect, exception);
        }

        return dashboard();
    }

    @PostMapping("/photo/delete")
    public String deletePhoto(
            HttpSession session,
            RedirectAttributes redirect) {

        try {
            api.deleteProfilePhoto(jwt(session));
            success(redirect, "Your profile photo was removed.");
        } catch (Exception exception) {
            failure(redirect, exception);
        }

        return dashboard();
    }

    @GetMapping("/photo")
    @ResponseBody
    public ResponseEntity<byte[]> photo(HttpSession session) {

        try {
            ResponseEntity<byte[]> response =
                    api.getProfilePhoto(jwt(session));

            MediaType contentType =
                    response.getHeaders().getContentType();

            return ResponseEntity.ok()
                    .contentType(contentType == null
                            ? MediaType.APPLICATION_OCTET_STREAM
                            : contentType)
                    .header(
                            HttpHeaders.CACHE_CONTROL,
                            "private, max-age=300"
                    )
                    .body(response.getBody());

        } catch (Exception exception) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/addresses")
    public String saveAddress(
            @RequestParam(required = false) Long addressId,
            @RequestParam String addressLabel,
            @RequestParam String addressLine,
            @RequestParam(required = false) String landmark,
            @RequestParam String locality,
            @RequestParam String city,
            @RequestParam String state,
            @RequestParam String pincode,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            HttpSession session,
            RedirectAttributes redirect) {

        try {
            Map<String, Object> address = new LinkedHashMap<>();
            address.put("addressLabel", addressLabel.trim());
            address.put("addressLine", addressLine.trim());
            address.put("landmark", blankToNull(landmark));
            address.put("locality", locality.trim());
            address.put("city", city.trim());
            address.put("state", state.trim());
            address.put("pincode", pincode.trim());
            address.put("latitude", latitude);
            address.put("longitude", longitude);

            if (addressId == null) {
                api.addAddress(jwt(session), address);
                success(redirect, "Your address was added.");
            } else {
                api.updateAddress(jwt(session), addressId, address);
                success(redirect, "Your address was updated.");
            }

        } catch (Exception exception) {
            failure(redirect, exception);
        }

        return dashboard();
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank()
                ? null
                : value.trim();
    }

    @PostMapping("/addresses/{addressId}/delete")
    public String deleteAddress(
            @PathVariable Long addressId,
            HttpSession session,
            RedirectAttributes redirect) {

        try {
            api.deleteAddress(jwt(session), addressId);
            success(redirect, "Address deleted successfully.");
        } catch (Exception exception) {
            failure(redirect, exception);
        }

        return dashboard();
    }

    @PostMapping("/addresses/{addressId}/default")
    public String defaultAddress(
            @PathVariable Long addressId,
            HttpSession session,
            RedirectAttributes redirect) {

        try {
            api.setDefaultAddress(jwt(session), addressId);
            success(redirect, "Default address updated.");
        } catch (Exception exception) {
            failure(redirect, exception);
        }

        return dashboard();
    }

    @PostMapping("/addresses/{addressId}/service-location")
    public String serviceLocation(
            @PathVariable Long addressId,
            HttpSession session,
            RedirectAttributes redirect) {

        try {
            api.selectServiceLocation(jwt(session), addressId);
            success(redirect, "Your service location was updated.");
        } catch (Exception exception) {
            failure(redirect, exception);
        }

        return dashboard();
    }

    @PostMapping("/notifications")
    public String updateNotifications(
            @RequestParam(defaultValue = "false") boolean bookingUpdates,
            @RequestParam(defaultValue = "false") boolean quotationUpdates,
            @RequestParam(defaultValue = "false") boolean promotionalUpdates,
            HttpSession session,
            RedirectAttributes redirect) {

        try {
            api.updateNotificationPreferences(
                    jwt(session),
                    bookingUpdates,
                    quotationUpdates,
                    promotionalUpdates
            );

            success(redirect, "Notification preferences saved.");
        } catch (Exception exception) {
            failure(redirect, exception);
        }

        return dashboard();
    }

    @PostMapping("/deactivate")
    public String deactivateAccount(
            @RequestParam String password,
            HttpSession session,
            RedirectAttributes redirect) {

        try {
            api.deactivateAccount(jwt(session), password);

            session.invalidate();

            return "redirect:/login?deactivated";

        } catch (Exception exception) {
            failure(redirect, exception);
            return dashboard();
        }
    }
}
