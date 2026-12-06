package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.example.demo.entity.OpportunityStatus;

public record OpportunityResponse(

        Long opportunityId,
        Long customerProfileId,
        Long categoryId,
        String categoryName,
        Long addressId,
        String title,
        String description,
        BigDecimal minimumBudget,
        BigDecimal maximumBudget,
        LocalDate preferredDate,
        String preferredTimeSlot,
        String addressLine,
        String landmark,
        String locality,
        String city,
        String state,
        String pincode,
        Double latitude,
        Double longitude,
        OpportunityStatus status,
        long interestCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long selectedWorkerProfileId,
        Long bookingId,
        String workflowStatus

) {
}