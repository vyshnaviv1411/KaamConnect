
package com.example.demo.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class RoadDistanceService {

	private final RestTemplate restTemplate;
	private final ObjectMapper objectMapper;

	@Value("${app.routing.osrm-base-url:https://router.project-osrm.org}")
	private String osrmBaseUrl;

	public RoadDistanceService(ObjectMapper objectMapper) {

		this.objectMapper = objectMapper;

		SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();

		factory.setConnectTimeout(Duration.ofSeconds(5));
		factory.setReadTimeout(Duration.ofSeconds(10));

		this.restTemplate = new RestTemplate(factory);
	}

	/**
	 * Calculates one-way driving distance using OSRM.
	 *
	 * @return road distance in kilometres, rounded to 3 decimal places.
	 */
	public BigDecimal calculateRoadDistanceKm(Double originLatitude, Double originLongitude, Double destinationLatitude,
			Double destinationLongitude) {

		validateCoordinates(originLatitude, originLongitude);
		validateCoordinates(destinationLatitude, destinationLongitude);

		String url = String.format(Locale.ROOT,
				"%s/route/v1/driving/%s,%s;%s,%s" + "?overview=false&alternatives=false&steps=false", osrmBaseUrl,
				originLongitude, originLatitude, destinationLongitude, destinationLatitude);

		try {

			String response = restTemplate.getForObject(url, String.class);

			if (response == null || response.isBlank()) {
				throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Empty response from road-distance service");
			}

			JsonNode root = objectMapper.readTree(response);

			String status = root.path("code").asText();

			if (!"Ok".equals(status)) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
						"No driving route found between these locations");
			}

			JsonNode routes = root.path("routes");

			if (!routes.isArray() || routes.isEmpty()) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No driving route available");
			}

			JsonNode distanceNode = routes.get(0).path("distance");

			if (!distanceNode.isNumber()) {
				throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
						"Invalid distance received from routing service");
			}

			double distanceInMeters = distanceNode.asDouble();

			if (!Double.isFinite(distanceInMeters) || distanceInMeters < 0) {

				throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Invalid road distance received");
			}

			return BigDecimal.valueOf(distanceInMeters).divide(BigDecimal.valueOf(1000), 3, RoundingMode.HALF_UP);

		} catch (ResourceAccessException e) {

			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
					"Road-distance service is currently unavailable. Please try again later.");

		} catch (RestClientException e) {

			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
					"Unable to communicate with road-distance service");

		} catch (JacksonException e) {

			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Unable to process road-distance response");
		}
	}

	/**
	 * Calculates round-trip driving distance.
	 *
	 * Round-trip distance = one-way distance * 2.
	 *
	 * @return round-trip distance in kilometres, rounded to 3 decimal places.
	 */
	public BigDecimal calculateRoundTripDistanceKm(Double originLatitude, Double originLongitude,
			Double destinationLatitude, Double destinationLongitude) {

		BigDecimal oneWayDistance = calculateRoadDistanceKm(originLatitude, originLongitude, destinationLatitude,
				destinationLongitude);

		return oneWayDistance.multiply(BigDecimal.valueOf(2)).setScale(3, RoundingMode.HALF_UP);
	}

	private void validateCoordinates(Double latitude, Double longitude) {

		if (latitude == null || longitude == null || !Double.isFinite(latitude) || !Double.isFinite(longitude)
				|| latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {

			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valid latitude and longitude are required");
		}
	}
}
