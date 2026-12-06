package com.example.demo.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpSession;

import com.example.demo.service.CustomerWorkspaceApiService;
import com.fasterxml.jackson.databind.ObjectMapper;

class CustomerPaymentWorkspaceControllerTest {

    private CustomerWorkspaceApiService api;
    private CustomerPaymentWorkspaceController controller;
    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        api = org.mockito.Mockito.mock(CustomerWorkspaceApiService.class);
        controller = new CustomerPaymentWorkspaceController(api, new ObjectMapper());
        session = new MockHttpSession();
        session.setAttribute("KC_JWT", "customer-jwt");
    }

    @Test
    void inspectionFeeConfirmationValidatesAndForwardsOfflineDetails() throws Exception {
        var responseBody = new ObjectMapper().readTree("{\"customerConfirmed\":true}");
        when(api.confirmCustomerInspectionFeePayment(
                "customer-jwt", 24L,
                Map.of("paymentMethod", "UPI", "amount", new BigDecimal("125.50"))))
                .thenReturn(responseBody);

        var response = controller.confirmInspectionFeePayment(
                24L,
                Map.of("paymentMethod", "UPI", "amount", "125.50", "ignored", "value"),
                session);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(responseBody, response.getBody());
        verify(api).confirmCustomerInspectionFeePayment(
                "customer-jwt", 24L,
                Map.of("paymentMethod", "UPI", "amount", new BigDecimal("125.50")));
    }

    @Test
    void invalidInspectionFeePaymentIsRejectedBeforeBackendCall() {
        var response = controller.confirmInspectionFeePayment(
                24L, Map.of("paymentMethod", "CARD", "amount", 125), session);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verifyNoInteractions(api);
    }

    @Test
    void missingCustomerSessionCannotConfirmPayment() {
        session.removeAttribute("KC_JWT");

        var response = controller.confirmInspectionFeePayment(
                24L, Map.of("paymentMethod", "CASH", "amount", 125), session);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verifyNoInteractions(api);
    }

    @Test
    void materialBillDownloadForwardsPrivateFileAndSafeHeaders() {
        byte[] file = "bill".getBytes(StandardCharsets.UTF_8);
        HttpHeaders backendHeaders = new HttpHeaders();
        backendHeaders.setContentType(MediaType.APPLICATION_PDF);
        backendHeaders.setContentDisposition(ContentDisposition.attachment()
                .filename("receipt.pdf", StandardCharsets.UTF_8)
                .build());
        when(api.downloadCustomerMaterialBill("customer-jwt", 42L))
                .thenReturn(new ResponseEntity<>(file, backendHeaders, HttpStatus.OK));

        var response = controller.downloadMaterialBill(42L, session);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(file, response.getBody());
        assertEquals(MediaType.APPLICATION_PDF, response.getHeaders().getContentType());
        assertEquals("no-store", response.getHeaders().getCacheControl());
        assertEquals("nosniff", response.getHeaders().getFirst("X-Content-Type-Options"));
        assertEquals("receipt.pdf",
                response.getHeaders().getContentDisposition().getFilename());
        verify(api).downloadCustomerMaterialBill("customer-jwt", 42L);
    }

    @Test
    void invalidMaterialBillIdDoesNotCallBackend() {
        var response = controller.downloadMaterialBill(0L, session);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(api, never()).downloadCustomerMaterialBill(
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.anyLong());
    }
}
