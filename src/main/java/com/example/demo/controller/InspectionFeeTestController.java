
package com.example.demo.controller;

import java.math.BigDecimal;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.InspectionFeeCalculationResponse;
import com.example.demo.service.InspectionFeeCalculationService;

@RestController
@RequestMapping("/api/test/inspection-fee")
public class InspectionFeeTestController {

    private final InspectionFeeCalculationService calculationService;

    public InspectionFeeTestController(
            InspectionFeeCalculationService calculationService) {
        this.calculationService = calculationService;
    }

    @GetMapping("/calculate")
    public ResponseEntity<InspectionFeeCalculationResponse> calculateFee(
            @RequestParam BigDecimal roundTripDistanceKm) {

        InspectionFeeCalculationResponse response =
                calculationService.calculateInspectionFeeBreakdown(
                        roundTripDistanceKm
                );

        return ResponseEntity.ok(response);
    }

@GetMapping("/calculate-by-category")
public ResponseEntity<InspectionFeeCalculationResponse> calculateByCategory(
        @RequestParam BigDecimal roundTripDistanceKm,
        @RequestParam Long categoryId) {

    InspectionFeeCalculationResponse response =
            calculationService.calculateInspectionFeeBreakdown(
                    roundTripDistanceKm,
                    categoryId
            );

    return ResponseEntity.ok(response);
}

}
