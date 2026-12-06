package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class LocationLookupServiceTest {

    @Test
    void searchReturnsCoordinatesAndCachesRepeatedQueries() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server =
                MockRestServiceServer.bindTo(builder).build();
        LocationLookupService service =
                new LocationLookupService(
                        builder, new com.fasterxml.jackson.databind.ObjectMapper());
        server.expect(requestTo(org.hamcrest.Matchers.containsString(
                        "/search?format=jsonv2")))
                .andRespond(withSuccess("""
                        [{
                          "lat":"17.4435",
                          "lon":"78.3772",
                          "display_name":"Hyderabad, Telangana, India",
                          "address":{"city":"Hyderabad","state":"Telangana"}
                        }]
                        """, MediaType.APPLICATION_JSON));

        var first = service.search("Hyderabad");
        var second = service.search("Hyderabad");

        assertEquals(1, first.size());
        assertEquals(17.4435, first.get(0).latitude());
        assertEquals(78.3772, first.get(0).longitude());
        assertEquals("Hyderabad", first.get(0).address().get("city"));
        assertEquals(first, second);
        server.verify();
    }

    @Test
    void reverseLookupReturnsTheResolvedAddress() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server =
                MockRestServiceServer.bindTo(builder).build();
        LocationLookupService service =
                new LocationLookupService(
                        builder, new com.fasterxml.jackson.databind.ObjectMapper());
        server.expect(requestTo(org.hamcrest.Matchers.containsString(
                        "/reverse?format=jsonv2")))
                .andRespond(withSuccess("""
                        {
                          "lat":"17.4435",
                          "lon":"78.3772",
                          "display_name":"Madhapur, Hyderabad, India",
                          "address":{"suburb":"Madhapur","city":"Hyderabad"}
                        }
                        """, MediaType.APPLICATION_JSON));

        var result = service.reverse(17.4435, 78.3772);

        assertTrue(result.isPresent());
        assertEquals("Madhapur, Hyderabad, India",
                result.orElseThrow().displayName());
        server.verify();
    }
}
