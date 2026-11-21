
package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record OpportunityRequest(

        @NotNull
        Long categoryId,

        @NotNull
        Long addressId,

        @NotBlank
        @Size(max = 150)
        String title,

        @NotBlank
        @Size(max = 2000)
        String description,

        @DecimalMin("0.00")
        BigDecimal minimumBudget,

        @DecimalMin("0.00")
        BigDecimal maximumBudget,

        LocalDate preferredDate,

        @Pattern(
            regexp = "^(08:00-10:00|10:00-12:00|12:00-14:00|14:00-16:00|16:00-18:00|18:00-20:00)$",
            message = "Please select a valid preferred time slot"
        )
        String preferredTimeSlot

) {}
