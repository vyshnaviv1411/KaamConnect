package com.example.demo.dto;

import jakarta.validation.constraints.NotNull;

public record ContactSharingConsentRequest(
        @NotNull Boolean consent) {
}
