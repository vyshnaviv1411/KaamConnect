package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.databind.ObjectMapper;

class NotificationWorkspaceApiServiceTest {

    @Test
    void recentNotificationsAndUnreadCountUseAuthenticatedBackendEndpoints() {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl("http://backend.test");
        MockRestServiceServer server =
                MockRestServiceServer.bindTo(builder).build();
        NotificationWorkspaceApiService service =
                new NotificationWorkspaceApiService(
                        builder.build(), new ObjectMapper());
        server.expect(requestTo("http://backend.test/api/notifications"))
                .andExpect(org.springframework.test.web.client.match
                        .MockRestRequestMatchers.header(
                                "Authorization", "Bearer user-jwt"))
                .andRespond(withSuccess("""
                        [{"notificationId":5,"title":"Booking accepted"}]
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(
                        "http://backend.test/api/notifications/unread-count"))
                .andRespond(withSuccess("1", MediaType.APPLICATION_JSON));

        var notifications = service.getRecent("user-jwt");
        long unread = service.getUnreadCount("user-jwt");

        assertEquals(1, notifications.size());
        assertEquals("Booking accepted",
                notifications.get(0).path("title").asText());
        assertEquals(1, unread);
        server.verify();
    }

    @Test
    void markingReadUsesThePrivatePatchEndpoint() {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl("http://backend.test");
        MockRestServiceServer server =
                MockRestServiceServer.bindTo(builder).build();
        NotificationWorkspaceApiService service =
                new NotificationWorkspaceApiService(
                        builder.build(), new ObjectMapper());
        server.expect(requestTo(
                        "http://backend.test/api/notifications/5/read"))
                .andExpect(method(HttpMethod.PATCH))
                .andRespond(withSuccess());

        service.markRead("user-jwt", 5L);

        server.verify();
    }
}
