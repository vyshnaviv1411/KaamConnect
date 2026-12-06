package com.example.demo.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.LocationLookupResult;
import com.example.demo.service.LocationLookupService;

@RestController
@RequestMapping("/location")
public class LocationLookupController {

    private final LocationLookupService locationLookupService;

    public LocationLookupController(
            LocationLookupService locationLookupService) {
        this.locationLookupService = locationLookupService;
    }

    @GetMapping("/search")
    public List<LocationLookupResult> search(
            @RequestParam String query) {
        return locationLookupService.search(query);
    }

    @GetMapping("/reverse")
    public ResponseEntity<LocationLookupResult> reverse(
            @RequestParam double latitude,
            @RequestParam double longitude) {
        return locationLookupService.reverse(latitude, longitude)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }
}
