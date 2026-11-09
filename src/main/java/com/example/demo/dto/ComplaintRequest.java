package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ComplaintRequest(

        @NotBlank(message = "Complaint subject is required")
        @Size(max = 150, message = "Subject cannot exceed 150 characters")
        String subject,

        @NotBlank(message = "Complaint description is required")
        @Size(max = 2000, message = "Description cannot exceed 2000 characters")
        String description

) {
}
