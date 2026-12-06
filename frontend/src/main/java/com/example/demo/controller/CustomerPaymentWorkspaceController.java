package com.example.demo.controller;

import java.nio.charset.StandardCharsets;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import com.example.demo.service.CustomerWorkspaceApiService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpSession;

@Controller
public class CustomerPaymentWorkspaceController {

    private final CustomerWorkspaceApiService apiService;
    private final ObjectMapper objectMapper;

    public CustomerPaymentWorkspaceController(
            CustomerWorkspaceApiService apiService,
            ObjectMapper objectMapper) {
        this.apiService = apiService;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/customer/api/bookings/{bookingId}/inspection-fee-payment")
    @ResponseBody
    public ResponseEntity<?> getInspectionFeePayment(
            @PathVariable Long bookingId,
            HttpSession session) {
        String jwt = getJwt(session);
        if (jwt == null) {
            return unauthorized();
        }
        if (bookingId == null || bookingId <= 0) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Invalid booking ID."));
        }
        try {
            return ResponseEntity.ok(
                    apiService.getCustomerInspectionFeePayment(jwt, bookingId));
        } catch (RestClientResponseException exception) {
            return ResponseEntity.status(exception.getStatusCode())
                    .body(errorBody(exception));
        } catch (RestClientException exception) {
            return gatewayError();
        }
    }

    @PostMapping("/customer/api/bookings/{bookingId}/inspection-fee-payment")
    @ResponseBody
    public ResponseEntity<?> confirmInspectionFeePayment(
            @PathVariable Long bookingId,
            @RequestBody Map<String, Object> request,
            HttpSession session) {
        String jwt = getJwt(session);
        if (jwt == null) {
            return unauthorized();
        }
        if (bookingId == null || bookingId <= 0 || request == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Invalid inspection-fee payment details."));
        }
        Object methodValue = request.get("paymentMethod");
        Object amountValue = request.get("amount");
        if (!(methodValue instanceof String paymentMethod)
                || !Set.of("CASH", "UPI", "BANK_TRANSFER", "OTHER")
                        .contains(paymentMethod)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Choose a supported offline payment method."));
        }
        BigDecimal amount;
        try {
            amount = new BigDecimal(String.valueOf(amountValue));
        } catch (NumberFormatException exception) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Enter a valid inspection-fee amount."));
        }
        if (amount.signum() <= 0) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Inspection-fee amount must be greater than zero."));
        }
        try {
            JsonNode response = apiService.confirmCustomerInspectionFeePayment(
                    jwt, bookingId, Map.of(
                            "paymentMethod", paymentMethod,
                            "amount", amount));
            return ResponseEntity.ok(response);
        } catch (RestClientResponseException exception) {
            return ResponseEntity.status(exception.getStatusCode())
                    .body(errorBody(exception));
        } catch (RestClientException exception) {
            return gatewayError();
        }
    }

    @GetMapping("/customer/material-bills/{materialBillId}/download")
    @ResponseBody
    public ResponseEntity<byte[]> downloadMaterialBill(
            @PathVariable Long materialBillId,
            HttpSession session) {
        String jwt = getJwt(session);
        if (jwt == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        if (materialBillId == null || materialBillId <= 0) {
            return ResponseEntity.badRequest().build();
        }
        try {
            ResponseEntity<byte[]> response =
                    apiService.downloadCustomerMaterialBill(jwt, materialBillId);
            HttpHeaders headers = new HttpHeaders();
            MediaType contentType = response.getHeaders().getContentType();
            headers.setContentType(contentType == null
                    ? MediaType.APPLICATION_OCTET_STREAM : contentType);

            String disposition = response.getHeaders()
                    .getFirst(HttpHeaders.CONTENT_DISPOSITION);
            String filename = "material-bill";
            if (disposition != null) {
                try {
                    String returnedName =
                            ContentDisposition.parse(disposition).getFilename();
                    if (returnedName != null && !returnedName.isBlank()) {
                        filename = returnedName;
                    }
                } catch (IllegalArgumentException ignored) {
                    filename = "material-bill";
                }
            }
            headers.setContentDisposition(ContentDisposition.attachment()
                    .filename(filename, StandardCharsets.UTF_8)
                    .build());
            headers.setCacheControl("no-store");
            headers.set("X-Content-Type-Options", "nosniff");
            return new ResponseEntity<>(
                    response.getBody(), headers, response.getStatusCode());
        } catch (RestClientResponseException exception) {
            return ResponseEntity.status(exception.getStatusCode()).build();
        } catch (RestClientException exception) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).build();
        }
    }

    private String getJwt(HttpSession session) {
        String jwt = (String) session.getAttribute("KC_JWT");
        return jwt == null || jwt.isBlank() ? null : jwt;
    }

    private ResponseEntity<?> unauthorized() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Your session has expired. Please sign in again."));
    }

    private ResponseEntity<?> gatewayError() {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(Map.of("message", "The KaamConnect service is temporarily unavailable."));
    }

    private Object errorBody(RestClientResponseException exception) {
        try {
            return objectMapper.readTree(exception.getResponseBodyAsString());
        } catch (Exception ignored) {
            return Map.of("message", "The payment request could not be completed.");
        }
    }
}
