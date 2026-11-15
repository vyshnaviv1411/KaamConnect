
package com.example.demo.service;

import com.example.demo.dto.AdminDashboardStats;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class AdminDashboardService {

    private final RestClient backendRestClient;

    public AdminDashboardService(RestClient backendRestClient) {
        this.backendRestClient = backendRestClient;
    }

    public AdminDashboardStats getDashboardStatistics(String jwt) {

        if (jwt == null || jwt.isBlank()) {
            throw new IllegalStateException(
                    "Your login session has expired. Please sign in again."
            );
        }

        AdminDashboardStats response = backendRestClient.get()
                .uri("/api/admin/dashboard")
                .header(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer " + jwt
                )
                .retrieve()
                .body(AdminDashboardStats.class);

        if (response == null) {
            throw new IllegalStateException(
                    "The dashboard service returned an empty response."
            );
        }

        return response;
    }
}
