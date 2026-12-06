package com.example.demo.dto;

import java.time.LocalDateTime;

import com.example.demo.entity.OpportunityInterestStatus;

public record OpportunityInterestResponse(
        Long interestId,
        Long opportunityId,
        String opportunityTitle,
        Long workerProfileId,
        String workerName,
        String workerProfession,
        String message,
        OpportunityInterestStatus status,
        LocalDateTime createdAt,
        Long bookingId,
        String workflowStatus
) {}