package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.time.LocalDate;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.databind.ObjectMapper;

class WorkerWorkspaceApiServiceTest {

    private MockRestServiceServer server;
    private WorkerWorkspaceApiService api;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl("http://backend.test");
        server = MockRestServiceServer.bindTo(builder).build();
        api = new WorkerWorkspaceApiService(builder.build(),
                new ObjectMapper());
    }

    @Test
    void dailySlotPreviewUsesRequestedDateAndWorkerJwt() {
        server.expect(requestTo(
                        "http://backend.test/api/worker/availability/slots"
                                + "?date=2026-03-15"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer worker-jwt"))
                .andRespond(withSuccess(
                        "{\"availableForWork\":true,\"slots\":[]}",
                        MediaType.APPLICATION_JSON));

        var response = api.getDailySlots(
                "worker-jwt", LocalDate.of(2026, 3, 15));

        assertEquals(true, response.path("availableForWork").asBoolean());
        assertEquals(0, response.path("slots").size());
        server.verify();
    }

    @Test
    void travelOriginUpdatePostsTheExistingApiPayload() {
        server.expect(requestTo(
                        "http://backend.test/api/worker/travel-origin"))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(header("Authorization", "Bearer worker-jwt"))
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(content().json(
                        "{\"addressLine\":\"12 Market Road\","
                                + "\"latitude\":12.9}"))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        api.saveTravelOrigin("worker-jwt", Map.of(
                "addressLine", "12 Market Road",
                "latitude", 12.9));

        server.verify();
    }

    @Test
    void workerBookingHistoryUsesWorkerRouteAndRequestedPage() {
        server.expect(requestTo(
                        "http://backend.test/api/worker/bookings"
                                + "?page=2&size=10"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer worker-jwt"))
                .andRespond(withSuccess(
                        "{\"content\":[],\"number\":2,\"totalPages\":0}",
                        MediaType.APPLICATION_JSON));

        var response = api.getWorkerBookings("worker-jwt", 2, 10);

        assertEquals(2, response.path("number").asInt());
        assertEquals(0, response.path("content").size());
        server.verify();
    }

    @Test
    void incomingBookingRequestsUseTheirDedicatedPaginatedRoute() {
        server.expect(requestTo(
                        "http://backend.test/api/worker/bookings/requests"
                                + "?page=1&size=10"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer worker-jwt"))
                .andRespond(withSuccess(
                        "{\"content\":[{\"bookingId\":91}]}",
                        MediaType.APPLICATION_JSON));

        var response = api.getWorkerBookingRequests("worker-jwt", 1, 10);

        assertEquals(91, response.path("content").get(0)
                .path("bookingId").asLong());
        server.verify();
    }

    @Test
    void workerLifecycleReadsUseWorkerEndpointsAndBearerJwt() {
        server.expect(requestTo(
                        "http://backend.test/api/worker/inspections"
                                + "?page=1&size=10"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer worker-jwt"))
                .andRespond(withSuccess(
                        "{\"content\":[],\"number\":1}",
                        MediaType.APPLICATION_JSON));
        server.expect(requestTo(
                        "http://backend.test/api/worker/quotations"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer worker-jwt"))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));
        server.expect(requestTo(
                        "http://backend.test/api/worker/jobs/72/progress"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer worker-jwt"))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));
        server.expect(requestTo(
                        "http://backend.test/api/worker/opportunities"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer worker-jwt"))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));
        server.expect(requestTo(
                        "http://backend.test/api/worker/opportunities/my-interests"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer worker-jwt"))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));
        server.expect(requestTo(
                        "http://backend.test/api/worker/reviews"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer worker-jwt"))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));
        server.expect(requestTo(
                        "http://backend.test/api/worker/complaints"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer worker-jwt"))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        assertEquals(1,
                api.getWorkerInspections("worker-jwt", 1, 10)
                        .path("number").asInt());
        api.getWorkerQuotations("worker-jwt");
        api.getWorkerJobProgress("worker-jwt", 72L);
        api.getWorkerOpportunities("worker-jwt");
        api.getWorkerInterests("worker-jwt");
        api.getWorkerReviews("worker-jwt");
        api.getWorkerComplaints("worker-jwt");
        server.verify();
    }

    @Test
    void workerOtpAndPaymentCallsForwardOnlySubmittedValues() {
        server.expect(requestTo(
                        "http://backend.test/api/worker/jobs/72/verify-otp"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer worker-jwt"))
                .andExpect(content().json("{\"otp\":\"123456\"}"))
                .andRespond(withSuccess(
                        "{\"verified\":true}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(
                        "http://backend.test/api/worker/jobs/72/payment-confirmation"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer worker-jwt"))
                .andExpect(content().json(
                        "{\"paymentMethod\":\"UPI\",\"amount\":250.00}"))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(
                        "http://backend.test/api/worker/opportunities/15/interest"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer worker-jwt"))
                .andExpect(content().json("{\"message\":\"Available tomorrow\"}"))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(
                        "http://backend.test/api/worker/complaints/jobs/72"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer worker-jwt"))
                .andExpect(content().json(
                        "{\"subject\":\"Service issue\","
                                + "\"description\":\"Follow-up required\"}"))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        api.verifyWorkerJobOtp("worker-jwt", 72L, "123456");
        api.confirmWorkerJobPayment("worker-jwt", 72L, Map.of(
                "paymentMethod", "UPI",
                "amount", new java.math.BigDecimal("250.00")));
        api.expressWorkerOpportunityInterest("worker-jwt", 15L,
                Map.of("message", "Available tomorrow"));
        api.createWorkerComplaint("worker-jwt", 72L, Map.of(
                "subject", "Service issue",
                "description", "Follow-up required"));
        server.verify();
    }

    @Test
    void acceptAndRejectBookingUseExistingWorkerEndpoints() {
        server.expect(requestTo(
                        "http://backend.test/api/worker/bookings/91/accept"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer worker-jwt"))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(
                        "http://backend.test/api/worker/bookings/92/reject"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer worker-jwt"))
                .andExpect(content().json(
                        "{\"rejectionReason\":\"Schedule conflict\"}"))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        api.acceptWorkerBooking("worker-jwt", 91L);
        api.rejectWorkerBooking(
                "worker-jwt", 92L, "Schedule conflict");

        server.verify();
    }

    @Test
    void workerRescheduleResponseUsesPatchAndExistingRequestFields() {
        server.expect(requestTo(
                        "http://backend.test/api/worker/bookings/91"
                                + "/reschedule/respond"))
                .andExpect(method(HttpMethod.PATCH))
                .andExpect(header("Authorization", "Bearer worker-jwt"))
                .andExpect(content().json(
                        "{\"approved\":true,"
                                + "\"responseReason\":\"Schedule works\"}"))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        api.respondToCustomerBookingReschedule("worker-jwt", 91L, Map.of(
                "approved", true,
                "responseReason", "Schedule works"));

        server.verify();
    }

    @Test
    void apiCallsRejectMissingSessionJwt() {
        assertThrows(IllegalStateException.class,
                () -> api.getUserProfile(" "));
    }
}
