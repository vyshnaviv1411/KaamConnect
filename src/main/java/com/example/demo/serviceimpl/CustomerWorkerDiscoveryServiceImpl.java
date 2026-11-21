package com.example.demo.serviceimpl;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import com.example.demo.dto.CustomerWorkerDiscoveryPageResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.AppointmentSlotResponse;
import com.example.demo.dto.CustomerWorkerDiscoveryResponse;
import com.example.demo.dto.DiscoverySortOption;
import com.example.demo.dto.WorkerDailySlotsResponse;
import com.example.demo.entity.AccountStatus;
import com.example.demo.entity.CustomerAddress;
import com.example.demo.entity.CustomerProfile;
import com.example.demo.entity.IdentityVerificationStatus;
import com.example.demo.entity.Role;
import com.example.demo.entity.ServiceCategory;
import com.example.demo.entity.ServiceSpecialisation;
import com.example.demo.entity.SkillVerificationStatus;
import com.example.demo.entity.User;
import com.example.demo.entity.WorkerAvailabilitySettings;
import com.example.demo.entity.WorkerProfile;
import com.example.demo.entity.WorkerServiceArea;
import com.example.demo.entity.WorkerServiceMapping;
import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.CustomerProfileRepository;
import com.example.demo.repository.ServiceCategoryRepository;
import com.example.demo.repository.ServiceSpecialisationRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WorkerAvailabilitySettingsRepository;
import com.example.demo.repository.WorkerServiceAreaRepository;
import com.example.demo.repository.WorkerServiceMappingRepository;
import com.example.demo.service.CustomerWorkerDiscoveryService;
import com.example.demo.service.WorkerService;
import java.math.BigDecimal;
import java.util.Optional;
import com.example.demo.service.WorkerTravelEligibilityService;
@Service
@Transactional(readOnly = true)
public class CustomerWorkerDiscoveryServiceImpl
        implements CustomerWorkerDiscoveryService {

    private static final ZoneId BUSINESS_ZONE =
            ZoneId.of("Asia/Kolkata");

    private final UserRepository userRepository;
    private final CustomerProfileRepository customerProfileRepository;
    private final WorkerServiceAreaRepository workerServiceAreaRepository;
    private final WorkerServiceMappingRepository workerServiceMappingRepository;
    private final ServiceSpecialisationRepository serviceSpecialisationRepository;
    private final WorkerAvailabilitySettingsRepository availabilitySettingsRepository;
    private final WorkerService workerService;
    private final ServiceCategoryRepository serviceCategoryRepository;
    private final WorkerTravelEligibilityService travelEligibilityService;
    public CustomerWorkerDiscoveryServiceImpl(
            UserRepository userRepository,
            CustomerProfileRepository customerProfileRepository,
            WorkerServiceAreaRepository workerServiceAreaRepository,
            WorkerServiceMappingRepository workerServiceMappingRepository,
            ServiceSpecialisationRepository serviceSpecialisationRepository,
            WorkerAvailabilitySettingsRepository availabilitySettingsRepository,
            WorkerService workerService,
            ServiceCategoryRepository serviceCategoryRepository,WorkerTravelEligibilityService travelEligibilityService) {

        this.userRepository = userRepository;
        this.customerProfileRepository = customerProfileRepository;
        this.workerServiceAreaRepository = workerServiceAreaRepository;
        this.workerServiceMappingRepository = workerServiceMappingRepository;
        this.serviceSpecialisationRepository = serviceSpecialisationRepository;
        this.availabilitySettingsRepository = availabilitySettingsRepository;
        this.workerService = workerService;
        this.serviceCategoryRepository = serviceCategoryRepository;
        this.travelEligibilityService = travelEligibilityService;
    }

    // --------------------------------------------------
    // SPECIALISATION DISCOVERY
    // --------------------------------------------------

    @Override
    public List<CustomerWorkerDiscoveryResponse> discoverWorkers(
            Long userId,
            Long specialisationId,
            LocalDate date) {

        return discoverWorkers(
                userId,
                specialisationId,
                date,
                null,
                null,
                false,
                DiscoverySortOption.LOCATION_RELEVANCE);
    }

    @Override
    public List<CustomerWorkerDiscoveryResponse> discoverWorkers(
            Long userId,
            Long specialisationId,
            LocalDate date,
            Integer minExperience,
            Integer maxExperience,
            Boolean availableOnly,
            DiscoverySortOption sortBy) {

        validateSearchInputs(date, minExperience, maxExperience);

        if (specialisationId == null || specialisationId <= 0) {
            throw new BadRequestException(
                    "Invalid service specialisation ID");
        }

        ServiceSpecialisation specialisation =
                serviceSpecialisationRepository.findById(specialisationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Service specialisation not found"));

        ServiceCategory category = specialisation.getCategory();

        if (!Boolean.TRUE.equals(specialisation.getActive())
                || category == null
                || !Boolean.TRUE.equals(category.getActive())) {

            throw new BadRequestException(
                    "This service specialisation is currently unavailable");
        }

        CustomerProfile customerProfile = getValidatedCustomerProfile(userId);

        List<CustomerWorkerDiscoveryResponse> results =
                discoverForSpecialisation(
                        customerProfile,
                        specialisation,
                        date,
                        minExperience,
                        maxExperience,
                        availableOnly);

        sortResults(
                results,
                customerProfile.getSelectedServiceAddress().getPincode(),
                sortBy);

        return results;
    }

    // --------------------------------------------------
    // CATEGORY DISCOVERY
    // --------------------------------------------------

    @Override
    public List<CustomerWorkerDiscoveryResponse> discoverWorkersByCategory(
            Long userId,
            Long categoryId,
            LocalDate date) {

        return discoverWorkersByCategory(
                userId,
                categoryId,
                date,
                null,
                null,
                false,
                DiscoverySortOption.LOCATION_RELEVANCE);
    }

    @Override
    public List<CustomerWorkerDiscoveryResponse> discoverWorkersByCategory(
            Long userId,
            Long categoryId,
            LocalDate date,
            Integer minExperience,
            Integer maxExperience,
            Boolean availableOnly,
            DiscoverySortOption sortBy) {

        validateSearchInputs(date, minExperience, maxExperience);

        if (categoryId == null || categoryId <= 0) {
            throw new BadRequestException(
                    "Invalid service category ID");
        }

        ServiceCategory category =
                serviceCategoryRepository.findById(categoryId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Service category not found"));

        if (!Boolean.TRUE.equals(category.getActive())) {
            throw new BadRequestException(
                    "This service category is currently unavailable");
        }

        CustomerProfile customerProfile =
                getValidatedCustomerProfile(userId);

        List<ServiceSpecialisation> specialisations =
                serviceSpecialisationRepository
                        .findByCategory_CategoryIdAndActiveTrueOrderBySpecialisationNameAsc(
                                categoryId);

        LinkedHashMap<Long, CustomerWorkerDiscoveryResponse> uniqueWorkers =
                new LinkedHashMap<>();

        for (ServiceSpecialisation specialisation : specialisations) {

            List<CustomerWorkerDiscoveryResponse> matchingWorkers =
                    discoverForSpecialisation(
                            customerProfile,
                            specialisation,
                            date,
                            minExperience,
                            maxExperience,
                            availableOnly);

            for (CustomerWorkerDiscoveryResponse worker : matchingWorkers) {
                uniqueWorkers.putIfAbsent(
                        worker.getWorkerProfileId(),
                        worker);
            }
        }

        List<CustomerWorkerDiscoveryResponse> results =
                new ArrayList<>(uniqueWorkers.values());

        sortResults(
                results,
                customerProfile.getSelectedServiceAddress().getPincode(),
                sortBy);

        return results;
    }

    // --------------------------------------------------
    // CORE DISCOVERY LOGIC
    // --------------------------------------------------

private List<CustomerWorkerDiscoveryResponse> discoverForSpecialisation(
        CustomerProfile customerProfile,
        ServiceSpecialisation specialisation,
        LocalDate date,
        Integer minExperience,
        Integer maxExperience,
        Boolean availableOnly) {

    CustomerAddress address =
            customerProfile.getSelectedServiceAddress();

    if (address == null
            || address.getLatitude() == null
            || address.getLongitude() == null
            || address.getState() == null
            || address.getState().isBlank()) {

        throw new BadRequestException(
                "Please update your selected address with valid map coordinates and state");
    }

    String state = address.getState().trim();

    // Retrieve active service areas across the customer's state.
    // OSRM will determine the actual eligible road distance.
    List<WorkerServiceArea> orderedAreas =
            workerServiceAreaRepository
                    .findByStateIgnoreCaseAndActiveTrue(state);

    orderedAreas.sort(
            Comparator.comparing(
                    WorkerServiceArea::getServiceAreaId,
                    Comparator.nullsLast(Long::compareTo)));

    List<CustomerWorkerDiscoveryResponse> results =
            new ArrayList<>();

    Set<Long> processedWorkerIds = new HashSet<>();

    for (WorkerServiceArea area : orderedAreas) {

        WorkerProfile workerProfile = area.getWorkerProfile();

        if (workerProfile == null) {
            continue;
        }

        Long workerProfileId =
                workerProfile.getWorkerProfileId();

        if (workerProfileId == null
                || !processedWorkerIds.add(workerProfileId)) {
            continue;
        }

        // Validate worker account.
        User workerUser = workerProfile.getUser();

        if (workerUser == null
                || workerUser.getRole() != Role.WORKER
                || workerUser.getAccountStatus() != AccountStatus.ACTIVE) {
            continue;
        }

        // Validate identity and skill verification.
        if (workerProfile.getIdentityVerificationStatus()
                != IdentityVerificationStatus.VERIFIED
                || workerProfile.getSkillVerificationStatus()
                != SkillVerificationStatus.VERIFIED) {
            continue;
        }

        // Experience filters.
        Integer experience = workerProfile.getExperienceYears();

        if (minExperience != null
                && (experience == null || experience < minExperience)) {
            continue;
        }

        if (maxExperience != null
                && (experience == null || experience > maxExperience)) {
            continue;
        }

        // Validate selected service mapping.
        WorkerServiceMapping mapping =
                workerServiceMappingRepository
                        .findByWorkerProfile_WorkerProfileIdAndSpecialisation_SpecialisationId(
                                workerProfileId,
                                specialisation.getSpecialisationId())
                        .orElse(null);

        if (mapping == null
                || !Boolean.TRUE.equals(mapping.getActive())) {
            continue;
        }

        ServiceSpecialisation mappedSpecialisation =
                mapping.getSpecialisation();

        if (mappedSpecialisation == null
                || !Boolean.TRUE.equals(mappedSpecialisation.getActive())
                || mappedSpecialisation.getCategory() == null
                || !Boolean.TRUE.equals(
                        mappedSpecialisation.getCategory().getActive())) {
            continue;
        }

        // Validate overall worker availability.
        WorkerAvailabilitySettings settings =
                availabilitySettingsRepository
                        .findByWorkerProfile_WorkerProfileId(workerProfileId)
                        .orElse(null);

        if (settings != null
                && !Boolean.TRUE.equals(settings.getAvailableForWork())) {
            continue;
        }

        // Calculate actual one-way OSRM driving distance.
        Optional<BigDecimal> optionalDistance =
                travelEligibilityService.findOneWayDistanceKm(
                        workerProfileId,
                        address);

        if (optionalDistance.isEmpty()) {
            continue;
        }

        BigDecimal roadDistanceKm = optionalDistance.get();

        // Exclude workers outside the 10 km road-distance limit.
        if (!travelEligibilityService.isWithinServiceRadius(
                roadDistanceKm)) {
            continue;
        }

        String distanceCategory =
                travelEligibilityService.getDistanceCategory(
                        roadDistanceKm);

        // Retrieve daily appointment slots.
        WorkerDailySlotsResponse dailyAvailability =
                workerService.getMyDailySlots(
                        workerUser.getUserId(),
                        date);

        if (Boolean.TRUE.equals(availableOnly)
                && (dailyAvailability == null
                || !Boolean.TRUE.equals(
                        dailyAvailability.getAvailableForWork())
                || dailyAvailability.getSlots() == null
                || dailyAvailability.getSlots().isEmpty())) {
            continue;
        }

        // Build professional response.
        CustomerWorkerDiscoveryResponse response =
                new CustomerWorkerDiscoveryResponse(
                        workerProfileId,
                        workerUser.getFullName(),
                        workerProfile.getProfession(),
                        workerProfile.getSpecialization(),
                        experience,
                        workerProfile.getProfessionalDescription(),
                        workerProfile.getProfilePhoto(),
                        workerProfile.getIdentityVerificationStatus(),
                        workerProfile.getSkillVerificationStatus(),
                        mappedSpecialisation.getCategory().getCategoryId(),
                        mappedSpecialisation.getCategory().getCategoryName(),
                        mappedSpecialisation.getSpecialisationId(),
                        mappedSpecialisation.getSpecialisationName(),
                        area.getLocality(),
                        area.getCity(),
                        area.getState(),
                        area.getPincode(),
                        dailyAvailability,
                        roadDistanceKm,
                        distanceCategory);

        results.add(response);
    }

    return results;
}

    // --------------------------------------------------
    // CUSTOMER VALIDATION
    // --------------------------------------------------

    private CustomerProfile getValidatedCustomerProfile(Long userId) {

        User customerUser = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Customer account not found"));

        if (customerUser.getRole() != Role.CUSTOMER
                || customerUser.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new ResourceNotFoundException(
                    "Customer account not found");
        }

        CustomerProfile profile =
                customerProfileRepository.findByUserUserId(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Customer profile not found"));

        if (profile.getSelectedServiceAddress() == null) {
            throw new BadRequestException(
                    "Please select a service address before searching");
        }

        return profile;
    }

    // --------------------------------------------------
    // INPUT VALIDATION
    // --------------------------------------------------

    private void validateSearchInputs(
            LocalDate date,
            Integer minExperience,
            Integer maxExperience) {

        if (date == null) {
            throw new BadRequestException(
                    "Appointment date is required");
        }

        if (date.isBefore(LocalDate.now(BUSINESS_ZONE))) {
            throw new BadRequestException(
                    "Cannot search for workers on a past date");
        }

        if (minExperience != null && minExperience < 0) {
            throw new BadRequestException(
                    "Minimum experience cannot be negative");
        }

        if (maxExperience != null && maxExperience < 0) {
            throw new BadRequestException(
                    "Maximum experience cannot be negative");
        }

        if (minExperience != null
                && maxExperience != null
                && maxExperience < minExperience) {
            throw new BadRequestException(
                    "Maximum experience cannot be less than minimum experience");
        }
    }

    // --------------------------------------------------
    // SORTING
    // --------------------------------------------------

    private void sortResults(
            List<CustomerWorkerDiscoveryResponse> results,
            String customerPincode,
            DiscoverySortOption sortBy) {

        DiscoverySortOption selectedSort =
                sortBy == null
                        ? DiscoverySortOption.LOCATION_RELEVANCE
                        : sortBy;

        Comparator<CustomerWorkerDiscoveryResponse> nameComparator =
                Comparator.comparing(
                        CustomerWorkerDiscoveryResponse::getWorkerName,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));

        Comparator<CustomerWorkerDiscoveryResponse> locationComparator =
                Comparator.comparing(
                        CustomerWorkerDiscoveryResponse::getRoadDistanceKm,
                        Comparator.nullsLast(BigDecimal::compareTo))
                .thenComparingInt(
                        worker -> normalizePincode(customerPincode)
                                .equals(normalizePincode(worker.getMatchedPincode()))
                                ? 0 : 1);
        Comparator<CustomerWorkerDiscoveryResponse> experienceAscending =
                Comparator.comparing(
                        CustomerWorkerDiscoveryResponse::getExperienceYears,
                        Comparator.nullsLast(Integer::compareTo));

        Comparator<CustomerWorkerDiscoveryResponse> earliestSlotComparator =
                Comparator.comparing(
                        this::getEarliestSlot,
                        Comparator.nullsLast(LocalDateTime::compareTo));

        Comparator<CustomerWorkerDiscoveryResponse> comparator;

        switch (selectedSort) {

            case NAME_ASC:
                comparator = nameComparator;
                break;

            case EXPERIENCE_ASC:
                comparator = experienceAscending
                        .thenComparing(nameComparator);
                break;

            case EXPERIENCE_DESC:
                comparator = Comparator.comparing(
                        CustomerWorkerDiscoveryResponse::getExperienceYears,
                        Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(nameComparator);
                break;

            case EARLIEST_SLOT:
                comparator = earliestSlotComparator
                        .thenComparing(locationComparator)
                        .thenComparing(nameComparator);
                break;

            case LOCATION_RELEVANCE:
            default:
                comparator = locationComparator
                        .thenComparing(nameComparator);
                break;
        }

        results.sort(comparator);
    }

    private LocalDateTime getEarliestSlot(
            CustomerWorkerDiscoveryResponse worker) {

        WorkerDailySlotsResponse dailyAvailability =
                worker.getDailyAvailability();

        if (dailyAvailability == null
                || dailyAvailability.getSlots() == null
                || dailyAvailability.getSlots().isEmpty()) {
            return null;
        }

        return dailyAvailability.getSlots()
                .stream()
                .map(AppointmentSlotResponse::getStartDateTime)
                .filter(slot -> slot != null)
                .min(LocalDateTime::compareTo)
                .orElse(null);
    }

    private String normalizePincode(String pincode) {
        return pincode == null
                ? ""
                : pincode.trim();
    }
    
 // --------------------------------------------------
 // BATCH 5 - PAGINATION
 // --------------------------------------------------

 @Override
 public CustomerWorkerDiscoveryPageResponse discoverWorkersPage(
         Long userId,
         Long specialisationId,
         LocalDate date,
         Integer minExperience,
         Integer maxExperience,
         Boolean availableOnly,
         DiscoverySortOption sortBy,
         Integer page,
         Integer size) {

     validatePagination(page, size);

     // Existing Batch 3 and 4 logic runs first.
     List<CustomerWorkerDiscoveryResponse> allWorkers =
             discoverWorkers(
                     userId,
                     specialisationId,
                     date,
                     minExperience,
                     maxExperience,
                     availableOnly,
                     sortBy);

     return createPageResponse(allWorkers, page, size);
 }

 @Override
 public CustomerWorkerDiscoveryPageResponse discoverWorkersByCategoryPage(
         Long userId,
         Long categoryId,
         LocalDate date,
         Integer minExperience,
         Integer maxExperience,
         Boolean availableOnly,
         DiscoverySortOption sortBy,
         Integer page,
         Integer size) {

     validatePagination(page, size);

     // Existing category discovery and sorting run first.
     List<CustomerWorkerDiscoveryResponse> allWorkers =
             discoverWorkersByCategory(
                     userId,
                     categoryId,
                     date,
                     minExperience,
                     maxExperience,
                     availableOnly,
                     sortBy);

     return createPageResponse(allWorkers, page, size);
 }

 // Validate pagination parameters.
 private void validatePagination(Integer page, Integer size) {

     if (page == null || page < 0) {
         throw new BadRequestException(
                 "Page number cannot be negative");
     }

     if (size == null || size < 1 || size > 50) {
         throw new BadRequestException(
                 "Page size must be between 1 and 50");
     }
 }

 // Build a predictable pagination response.
 private CustomerWorkerDiscoveryPageResponse createPageResponse(
         List<CustomerWorkerDiscoveryResponse> allWorkers,
         int page,
         int size) {

     long totalElements = allWorkers.size();

     int totalPages = (int) Math.ceil(
             (double) totalElements / size);

     long startLong = (long) page * size;

     List<CustomerWorkerDiscoveryResponse> content;

     if (startLong >= totalElements) {
         content = new ArrayList<>();
     } else {
         int start = (int) startLong;
         int end = (int) Math.min(startLong + size, totalElements);

         content = new ArrayList<>(
                 allWorkers.subList(start, end));
     }

     boolean first = page == 0;
     boolean last = totalPages == 0 || page >= totalPages - 1;

     return new CustomerWorkerDiscoveryPageResponse(
             content,
             page,
             size,
             totalElements,
             totalPages,
             first,
             last);
 }
}