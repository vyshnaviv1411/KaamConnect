package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.hamcrest.Matchers.containsString;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.databind.ObjectMapper;

class AdminWorkspaceApiServiceTest {

    @Test
    void forwardsAdminJwtAndReadsExistingBackendResponse() {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl("http://backend.test");
        MockRestServiceServer server =
                MockRestServiceServer.bindTo(builder).build();
        AdminWorkspaceApiService service = new AdminWorkspaceApiService(
                builder.build(), new ObjectMapper());
        server.expect(requestTo("http://backend.test/api/admin/dashboard"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer admin-token"))
                .andRespond(withSuccess(
                        "{\"totalUsers\":4}", MediaType.APPLICATION_JSON));

        assertEquals(4, service.get(
                "admin-token", "/api/admin/dashboard")
                .path("totalUsers").asInt());
        server.verify();
    }

    @Test
    void refusesRequestsWithoutSessionJwt() {
        AdminWorkspaceApiService service = new AdminWorkspaceApiService(
                RestClient.builder().baseUrl("http://backend.test").build(),
                new ObjectMapper());

        assertThrows(IllegalStateException.class,
                () -> service.get(" ", "/api/admin/dashboard"));
    }

    @Test
    void rejectsNonArrayListResponses() throws Exception {
        AdminWorkspaceApiService service = new AdminWorkspaceApiService(
                RestClient.builder().baseUrl("http://backend.test").build(),
                new ObjectMapper());

        assertThrows(IllegalStateException.class,
                () -> service.list(new ObjectMapper().readTree("{}")));
    }

    @Test
    void buildsEncodedFilterUrisWithoutLosingSearchText() {
        AdminWorkspaceApiService service = new AdminWorkspaceApiService(
                RestClient.builder().baseUrl("http://backend.test").build(),
                new ObjectMapper());
        LinkedMultiValueMap<String, String> parameters =
                new LinkedMultiValueMap<>();
        parameters.add("keyword", "John Smith & Sons");
        parameters.add("page", "0");

        assertEquals(
                "/api/admin/customers?keyword=John%20Smith%20%26%20Sons&page=0",
                service.buildPageUri("/api/admin/customers", parameters));
    }

    @Test
    void uploadsAdminPhotoAsAuthenticatedMultipartRequest() {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl("http://backend.test");
        MockRestServiceServer server =
                MockRestServiceServer.bindTo(builder).build();
        AdminWorkspaceApiService service = new AdminWorkspaceApiService(
                builder.build(), new ObjectMapper());
        server.expect(requestTo(
                        "http://backend.test/api/admin/profile/photo"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer admin-token"))
                .andExpect(header("Content-Type",
                        containsString("multipart/form-data")))
                .andExpect(content().string(
                        containsString("name=\"file\"")))
                .andRespond(withSuccess("", MediaType.APPLICATION_JSON));

        service.uploadProfilePhoto(
                "admin-token",
                new MockMultipartFile(
                        "file", "admin.png", "image/png",
                        new byte[] {1, 2, 3}));

        server.verify();
    }

    @Test
    void readsAdminPhotoThroughThePrivateAuthenticatedRoute() {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl("http://backend.test");
        MockRestServiceServer server =
                MockRestServiceServer.bindTo(builder).build();
        AdminWorkspaceApiService service = new AdminWorkspaceApiService(
                builder.build(), new ObjectMapper());
        server.expect(requestTo(
                        "http://backend.test/api/admin/profile/photo"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer admin-token"))
                .andRespond(withSuccess(
                        new byte[] {1, 2, 3}, MediaType.IMAGE_PNG));

        assertEquals(3, service.getProfilePhoto("admin-token")
                .getBody().length);
        server.verify();
    }
}
