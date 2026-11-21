package com.example.demo.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record OpportunityRepostRequest(

        @NotNull(message = "Please select a new preferred date")
        LocalDate preferredDate,

        @Pattern(
                regexp = "^(08:00-10:00|10:00-12:00|12:00-14:00|14:00-16:00|16:00-18:00|18:00-20:00)$",
                message = "Please select a valid preferred time slot"
        )
        String preferredTimeSlot

) {
}