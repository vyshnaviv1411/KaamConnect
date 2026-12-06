package com.example.demo.service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

import org.springframework.http.HttpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import com.example.demo.dto.LocationLookupResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

@Service
public class LocationLookupService {

    private static final long CACHE_TTL_NANOS =
            Duration.ofHours(24).toNanos();
    private static final long MIN_REQUEST_INTERVAL_NANOS =
            Duration.ofSeconds(1).toNanos();

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final Map<String, CachedResults> cache =
            new LinkedHashMap<>(128, 0.75f, true) {
                private static final long serialVersionUID = 1L;

                @Override
                protected boolean removeEldestEntry(
                        Map.Entry<String, CachedResults> eldest) {
                    return size() > 512;
                }
            };
    private final Object requestLock = new Object();
    private long lastRequestNanos;

    @Autowired
    public LocationLookupService(ObjectMapper objectMapper) {
        this(createRestClient(), objectMapper);
    }

    LocationLookupService(
            RestClient.Builder builder,
            ObjectMapper objectMapper) {
        this.restClient = builder.clone()
                .baseUrl("https://nominatim.openstreetmap.org")
                .defaultHeader(HttpHeaders.USER_AGENT,
                        "KaamConnect/1.0 (address lookup)")
                .build();
        this.objectMapper = objectMapper;
    }

    private LocationLookupService(
            RestClient restClient,
            ObjectMapper objectMapper) {
        this.restClient = restClient;
        this.objectMapper = objectMapper;
    }

    private static RestClient createRestClient() {
        return RestClient.builder()
                .baseUrl("https://nominatim.openstreetmap.org")
                .defaultHeader(HttpHeaders.USER_AGENT,
                        "KaamConnect/1.0 (address lookup)")
                .build();
    }

    public List<LocationLookupResult> search(String query) {
        String normalized = query == null ? "" : query.trim();
        if (normalized.length() < 3 || normalized.length() > 200) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Search text must be between 3 and 200 characters.");
        }

        String cacheKey = "search:" + normalized.toLowerCase();
        return cached(cacheKey, () -> {
            String body = request(() -> restClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/search")
                            .queryParam("format", "jsonv2")
                            .queryParam("addressdetails", 1)
                            .queryParam("countrycodes", "in")
                            .queryParam("limit", 5)
                            .queryParam("q", normalized)
                            .build())
                    .retrieve()
                    .body(String.class));
            JsonNode response = readJson(body);
            List<LocationLookupResult> results = new ArrayList<>();
            if (response != null && response.isArray()) {
                response.forEach(item -> results.add(toResult(item)));
            }
            return List.copyOf(results);
        });
    }

    public Optional<LocationLookupResult> reverse(
            double latitude,
            double longitude) {
        validateCoordinates(latitude, longitude);
        String cacheKey = "reverse:"
                + Double.toString(latitude) + ":"
                + Double.toString(longitude);
        List<LocationLookupResult> result = cached(cacheKey, () -> {
            String body = request(() -> restClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/reverse")
                            .queryParam("format", "jsonv2")
                            .queryParam("addressdetails", 1)
                            .queryParam("zoom", 18)
                            .queryParam("lat", latitude)
                            .queryParam("lon", longitude)
                            .build())
                    .retrieve()
                    .body(String.class));
            JsonNode response = readJson(body);
            if (response == null
                    || response.path("error").isTextual()
                    || !response.hasNonNull("lat")
                    || !response.hasNonNull("lon")) {
                return List.of();
            }
            return List.of(toResult(response));
        });
        return result.stream().findFirst();
    }

    private synchronized List<LocationLookupResult> cached(
            String key,
            Supplier<List<LocationLookupResult>> loader) {
        CachedResults existing = cache.get(key);
        long now = System.nanoTime();
        if (existing != null
                && now - existing.cachedAtNanos() < CACHE_TTL_NANOS) {
            return existing.results();
        }

        List<LocationLookupResult> loaded = loader.get();
        cache.put(key, new CachedResults(
                loaded, System.nanoTime()));
        return loaded;
    }

    private String request(Supplier<String> request) {
        synchronized (requestLock) {
            long elapsed = System.nanoTime() - lastRequestNanos;
            long remaining = MIN_REQUEST_INTERVAL_NANOS - elapsed;
            if (lastRequestNanos != 0 && remaining > 0) {
                try {
                    long millis = remaining / 1_000_000;
                    int nanos = (int) (remaining % 1_000_000);
                    Thread.sleep(millis, nanos);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    throw new ResponseStatusException(
                            HttpStatus.SERVICE_UNAVAILABLE,
                            "Address lookup was interrupted. Please retry.",
                            exception);
                }
            }
            lastRequestNanos = System.nanoTime();
            return request.get();
        }
    }

    private JsonNode readJson(String response) {
        if (response == null || response.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readTree(response);
        } catch (java.io.IOException exception) {
            throw new IllegalStateException(
                    "The address provider returned invalid response data.",
                    exception);
        }
    }

    private LocationLookupResult toResult(JsonNode item) {
        double latitude = parseCoordinate(item.path("lat").asText(), -90, 90);
        double longitude =
                parseCoordinate(item.path("lon").asText(), -180, 180);
        String displayName = item.path("display_name").asText("");
        if (displayName.isBlank()) {
            throw new IllegalStateException(
                    "The address provider returned a result without an address.");
        }
        Map<String, String> address = new LinkedHashMap<>();
        JsonNode addressNode = item.path("address");
        if (addressNode.isObject()) {
            addressNode.fields().forEachRemaining(entry -> {
                if (entry.getValue().isTextual()) {
                    address.put(entry.getKey(), entry.getValue().asText());
                }
            });
        }
        return new LocationLookupResult(
                latitude, longitude, displayName, Map.copyOf(address));
    }

    private double parseCoordinate(
            String value,
            double minimum,
            double maximum) {
        try {
            double coordinate = Double.parseDouble(value);
            if (!Double.isFinite(coordinate)
                    || coordinate < minimum
                    || coordinate > maximum) {
                throw new NumberFormatException();
            }
            return coordinate;
        } catch (NumberFormatException exception) {
            throw new IllegalStateException(
                    "The address provider returned invalid coordinates.",
                    exception);
        }
    }

    private void validateCoordinates(double latitude, double longitude) {
        if (!Double.isFinite(latitude)
                || latitude < -90 || latitude > 90
                || !Double.isFinite(longitude)
                || longitude < -180 || longitude > 180) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Latitude or longitude is outside the valid range.");
        }
    }

    private record CachedResults(
            List<LocationLookupResult> results,
            long cachedAtNanos) {
    }
}
