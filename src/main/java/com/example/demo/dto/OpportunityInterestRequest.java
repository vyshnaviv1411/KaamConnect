package com.example.demo.dto;

import jakarta.validation.constraints.Size;

public record OpportunityInterestRequest(

        @Size(max = 1000)
        String message

) {}