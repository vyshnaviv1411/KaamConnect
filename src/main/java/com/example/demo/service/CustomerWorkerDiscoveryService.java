package com.example.demo.service;

import java.time.LocalDate;
import java.util.List;

import com.example.demo.dto.CustomerWorkerDiscoveryPageResponse;
import com.example.demo.dto.CustomerWorkerDiscoveryResponse;
import com.example.demo.dto.DiscoverySortOption;

public interface CustomerWorkerDiscoveryService {

    // Existing methods
    List<CustomerWorkerDiscoveryResponse> discoverWorkers(
            Long userId,
            Long specialisationId,
            LocalDate date);

    List<CustomerWorkerDiscoveryResponse> discoverWorkersByCategory(
            Long userId,
            Long categoryId,
            LocalDate date);

    // Filtered and sorted discovery
    List<CustomerWorkerDiscoveryResponse> discoverWorkers(
            Long userId,
            Long specialisationId,
            LocalDate date,
            Integer minExperience,
            Integer maxExperience,
            Boolean availableOnly,
            DiscoverySortOption sortBy);

    List<CustomerWorkerDiscoveryResponse> discoverWorkersByCategory(
            Long userId,
            Long categoryId,
            LocalDate date,
            Integer minExperience,
            Integer maxExperience,
            Boolean availableOnly,
            DiscoverySortOption sortBy);
    
    CustomerWorkerDiscoveryPageResponse discoverWorkersPage(
            Long userId,
            Long specialisationId,
            LocalDate date,
            Integer minExperience,
            Integer maxExperience,
            Boolean availableOnly,
            DiscoverySortOption sortBy,
            Integer page,
            Integer size);

    CustomerWorkerDiscoveryPageResponse discoverWorkersByCategoryPage(
            Long userId,
            Long categoryId,
            LocalDate date,
            Integer minExperience,
            Integer maxExperience,
            Boolean availableOnly,
            DiscoverySortOption sortBy,
            Integer page,
            Integer size);
}