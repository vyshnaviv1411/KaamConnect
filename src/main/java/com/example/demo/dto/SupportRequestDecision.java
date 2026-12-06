package com.example.demo.dto;

import com.example.demo.entity.SupportRequestStatus;

public record SupportRequestDecision(
        SupportRequestStatus status,
        String adminResponse) {
}
