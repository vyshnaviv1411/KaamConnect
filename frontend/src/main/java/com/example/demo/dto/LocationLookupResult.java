package com.example.demo.dto;

import java.util.Map;

public record LocationLookupResult(
        double latitude,
        double longitude,
        String displayName,
        Map<String, String> address) {
}
