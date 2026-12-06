package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.databind.ObjectMapper;

class CustomerWorkspaceApiServiceTest {

    private MockRestServiceServer server;
    private CustomerWorkspaceApiService api;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl("http://backend.test");
        server = MockRestServiceServer.bindTo(builder).build();
        api = new CustomerWorkspaceApiService(builder.build(), new ObjectMapper());
    }

    @Test
    void inspectionFeePaymentUsesCustomerBookingRouteAndBearerJwt() {
        server.expect(requestTo("http://backend.test/api/customer/jobs/bookings/24/inspection-fee-payment"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer customer-jwt"))
                .andRespond(withSuccess(
                        "{\"paymentStatus\":\"PENDING\"}",
                        MediaType.APPLICATION_JSON));
        server.expect(requestTo("http://backend.test/api/customer/jobs/bookings/24/inspection-fee-payment"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer customer-jwt"))
                .andExpect(content().json(
                        "{\"paymentMethod\":\"UPI\",\"amount\":125.50}"))
                .andRespond(withSuccess(
                        "{\"customerConfirmed\":true}",
                        MediaType.APPLICATION_JSON));

        assertEquals("PENDING",
                api.getCustomerInspectionFeePayment("customer-jwt", 24L)
                        .path("paymentStatus").asText());
        assertEquals(true,
                api.confirmCustomerInspectionFeePayment("customer-jwt", 24L,
                        Map.of("paymentMethod", "UPI",
                                "amount", new BigDecimal("125.50")))
                        .path("customerConfirmed").asBoolean());
        server.verify();
    }

    @Test
    void approvingCustomerQuotationParsesBackendJsonResponse() {
        server.expect(requestTo(
                        "http://backend.test/api/customer/quotations/5/approve"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer customer-jwt"))
                .andRespond(withSuccess(
                        "{\"quotationId\":5,\"quotationStatus\":\"APPROVED\"}",
                        MediaType.APPLICATION_JSON));

        assertEquals("APPROVED",
                api.approveCustomerQuotation("customer-jwt", 5L)
                        .path("quotationStatus").asText());
        server.verify();
    }

    @Test
    void workerReviewsAndCustomerComplaintsUseExistingBackendEndpoints() {
        server.expect(requestTo("http://backend.test/api/workers/9/reviews"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer customer-jwt"))
                .andRespond(withSuccess("{\"averageRating\":4.5}",
                        MediaType.APPLICATION_JSON));
        server.expect(requestTo("http://backend.test/api/customer/complaints"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer customer-jwt"))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));
        server.expect(requestTo("http://backend.test/api/customer/complaints/jobs/72"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer customer-jwt"))
                .andExpect(content().json(
                        "{\"subject\":\"Service concern\",\"description\":\"Follow-up required\"}"))
                .andRespond(withSuccess("{\"complaintId\":5}",
                        MediaType.APPLICATION_JSON));

        assertEquals(4.5, api.getWorkerReviewSummary("customer-jwt", 9L)
                .path("averageRating").asDouble());
        assertEquals(0, api.getCustomerComplaints("customer-jwt").size());
        assertEquals(5, api.createCustomerComplaint("customer-jwt", 72L,
                Map.of("subject", "Service concern",
                        "description", "Follow-up required"))
                .path("complaintId").asLong());
        server.verify();
    }

    @Test
    void customerMaterialBillsCanBeListedAndDownloaded() {
        server.expect(requestTo(
                        "http://backend.test/api/customer/material-bills/jobs/72"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer customer-jwt"))
                .andRespond(withSuccess("[{\"materialBillId\":42}]",
                        MediaType.APPLICATION_JSON));
        server.expect(requestTo(
                        "http://backend.test/api/customer/material-bills/42/download"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer customer-jwt"))
                .andRespond(withSuccess(
                        "receipt".getBytes(StandardCharsets.UTF_8),
                        MediaType.APPLICATION_PDF));

        assertEquals(42, api.getCustomerMaterialBills("customer-jwt", 72L)
                .get(0).path("materialBillId").asLong());
        assertEquals("receipt", new String(
                api.downloadCustomerMaterialBill("customer-jwt", 42L).getBody(),
                StandardCharsets.UTF_8));
        server.verify();
    }
}
