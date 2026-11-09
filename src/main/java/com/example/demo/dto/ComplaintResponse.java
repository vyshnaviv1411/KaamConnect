package com.example.demo.dto;

import com.example.demo.entity.ComplaintStatus;
import java.time.LocalDateTime;

public record ComplaintResponse(
        Long complaintId,
        Long jobId,
        Long reportedByUserId,
        String reportedByName,
        String againstUserName,
        String subject,
        String description,
        ComplaintStatus status,
        String resolutionNotes,
        String reviewedByAdminName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}