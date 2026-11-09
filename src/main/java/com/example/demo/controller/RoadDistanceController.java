
package com.example.demo.controller;

import java.math.BigDecimal;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.service.RoadDistanceService;

@RestController
@RequestMapping("/api/test/road-distance")
public class RoadDistanceController {

	private final RoadDistanceService roadDistanceService;

	public RoadDistanceController(RoadDistanceService roadDistanceService) {
		this.roadDistanceService = roadDistanceService;
	}

	@GetMapping
	public ResponseEntity<BigDecimal> calculateDistance(

			@RequestParam Double originLatitude, @RequestParam Double originLongitude,
			@RequestParam Double destinationLatitude, @RequestParam Double destinationLongitude) {

		BigDecimal distance = roadDistanceService.calculateRoadDistanceKm(originLatitude, originLongitude,
				destinationLatitude, destinationLongitude);

		return ResponseEntity.ok(distance);
	}

	@GetMapping("/round-trip")
	public ResponseEntity<BigDecimal> calculateRoundTripDistance(

			@RequestParam Double originLatitude, @RequestParam Double originLongitude,
			@RequestParam Double destinationLatitude, @RequestParam Double destinationLongitude) {

		BigDecimal distance = roadDistanceService.calculateRoundTripDistanceKm(originLatitude, originLongitude,
				destinationLatitude, destinationLongitude);

		return ResponseEntity.ok(distance);
	}

}
