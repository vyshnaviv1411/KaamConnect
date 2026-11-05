
package com.example.demo.dto;

import java.time.LocalDateTime;

public class WorkerServiceAreaResponse {

    private Long serviceAreaId;
    private Long workerProfileId;
    private String locality;
    private String city;
    private String state;
    private String pincode;
    private Double latitude;
    private Double longitude;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public WorkerServiceAreaResponse(
            Long serviceAreaId,
            Long workerProfileId,
            String locality,
            String city,
            String state,
            String pincode,
            Double latitude,
            Double longitude,
            Boolean active,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {

        this.serviceAreaId = serviceAreaId;
        this.workerProfileId = workerProfileId;
        this.locality = locality;
        this.city = city;
        this.state = state;
        this.pincode = pincode;
        this.latitude = latitude;
        this.longitude = longitude;
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getServiceAreaId() {
        return serviceAreaId;
    }

    public Long getWorkerProfileId() {
        return workerProfileId;
    }

    public String getLocality() {
        return locality;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public String getPincode() {
        return pincode;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public Boolean getActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
