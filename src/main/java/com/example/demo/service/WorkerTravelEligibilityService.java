
package com.example.demo.service;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.demo.entity.CustomerAddress;
import com.example.demo.entity.WorkerTravelOrigin;
import com.example.demo.exception.BadRequestException;
import com.example.demo.repository.WorkerTravelOriginRepository;

@Service
public class WorkerTravelEligibilityService {

    private static final BigDecimal MAX_DISTANCE_KM =
            BigDecimal.TEN;

    private static final BigDecimal PREFERRED_DISTANCE_KM =
            BigDecimal.valueOf(5);

    private final WorkerTravelOriginRepository travelOriginRepository;
    private final RoadDistanceService roadDistanceService;

    public WorkerTravelEligibilityService(
            WorkerTravelOriginRepository travelOriginRepository,
            RoadDistanceService roadDistanceService) {

        this.travelOriginRepository = travelOriginRepository;
        this.roadDistanceService = roadDistanceService;
    }

    /**
     * Returns the one-way OSRM driving distance.
     * Empty means the worker has not configured usable travel coordinates.
     */
    public Optional<BigDecimal> findOneWayDistanceKm(
            Long workerProfileId,
            CustomerAddress customerAddress) {

        if (customerAddress == null
                || customerAddress.getLatitude() == null
                || customerAddress.getLongitude() == null) {

            throw new BadRequestException(
                    "Your selected service address must have valid coordinates");
        }

        Optional<WorkerTravelOrigin> optionalOrigin =
                travelOriginRepository
                        .findByWorkerProfile_WorkerProfileId(workerProfileId);

        if (optionalOrigin.isEmpty()) {
            return Optional.empty();
        }

        WorkerTravelOrigin origin = optionalOrigin.get();

        if (origin.getLatitude() == null
                || origin.getLongitude() == null) {
            return Optional.empty();
        }

        BigDecimal distanceKm =
                roadDistanceService.calculateRoadDistanceKm(
                        origin.getLatitude(),
                        origin.getLongitude(),
                        customerAddress.getLatitude(),
                        customerAddress.getLongitude());

        return Optional.of(distanceKm);
    }

    /**
     * Booking and quotation must reject workers outside the 10 km
     * one-way road-distance service radius.
     */
    public BigDecimal requireEligibleDistanceKm(
            Long workerProfileId,
            CustomerAddress customerAddress) {

        BigDecimal distanceKm =
                findOneWayDistanceKm(workerProfileId, customerAddress)
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "This professional has not configured a valid travel origin"));

        if (distanceKm.compareTo(MAX_DISTANCE_KM) > 0) {
            throw new BadRequestException(
                    "This professional is outside the 10 km service radius for your selected address");
        }

        return distanceKm;
    }

    public boolean isWithinServiceRadius(BigDecimal oneWayDistanceKm) {
        return oneWayDistanceKm != null
                && oneWayDistanceKm.compareTo(MAX_DISTANCE_KM) <= 0;
    }

    public String getDistanceCategory(BigDecimal oneWayDistanceKm) {

        if (oneWayDistanceKm == null
                || oneWayDistanceKm.compareTo(MAX_DISTANCE_KM) > 0) {
            return "OUT_OF_RANGE";
        }

        if (oneWayDistanceKm.compareTo(PREFERRED_DISTANCE_KM) <= 0) {
            return "PREFERRED";
        }

        return "EXTENDED";
    }
}
