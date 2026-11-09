package com.example.demo.dto;

import com.example.demo.entity.ComplaintStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ComplaintResolutionRequest(

        @NotNull(message = "Complaint status is required")
        ComplaintStatus status,

        @Size(max = 2000, message = "Resolution notes cannot exceed 2000 characters")
        String resolutionNotes

) {
}