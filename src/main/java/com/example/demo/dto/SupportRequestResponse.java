package com.example.demo.dto;

import java.time.LocalDateTime;

import com.example.demo.entity.Role;
import com.example.demo.entity.SupportRequestStatus;

public record SupportRequestResponse(
        Long supportRequestId,
        Long requesterUserId,
        String requesterName,
        Role requesterRole,
        String category,
        String subject,
        String description,
        SupportRequestStatus status,
        String adminResponse,
        String respondedByAdminName,
        LocalDateTime respondedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
