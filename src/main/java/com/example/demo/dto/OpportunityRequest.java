package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.*;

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

        @FutureOrPresent
        LocalDate preferredDate

) {}