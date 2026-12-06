package com.example.demo.dto;

import java.time.LocalDateTime;

import com.example.demo.entity.WorkerTravelOriginRequestStatus;

public record TravelOriginChangeResponse(
        Long requestId,
        Long workerProfileId,
        String workerName,
        String addressLine,
        String landmark,
        String locality,
        String city,
        String state,
        String pincode,
        Double latitude,
        Double longitude,
        Long proofDocumentId,
        String explanation,
        WorkerTravelOriginRequestStatus status,
        String rejectionReason,
        String previousAddressLine,
        String previousLocality,
        String previousCity,
        String previousState,
        String previousPincode,
        Double previousLatitude,
        Double previousLongitude,
        String decidedBy,
        LocalDateTime submittedAt,
        LocalDateTime decidedAt) {
}
