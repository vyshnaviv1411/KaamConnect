package com.example.demo.serviceimpl;
import com.example.demo.repository.WorkerServiceAreaRepository;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Objects;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;

import com.example.demo.repository.WorkerAppointmentSlotSettingsRepository;
import com.example.demo.repository.WorkerWeeklyAvailabilityRepository;
import com.example.demo.repository.WorkerBlockedPeriodRepository;
import com.example.demo.repository.WorkerAvailabilitySettingsRepository;
import com.example.demo.repository.WorkerServiceAreaRepository;
import java.nio.file.Path;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.*;
import com.example.demo.entity.*;
import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WorkerProfileRepository;
import com.example.demo.repository.ServiceSpecialisationRepository;
import com.example.demo.repository.WorkerServiceMappingRepository;
import com.example.demo.service.WorkerService;
import com.example.demo.service.WorkerProfilePhotoStorageService;
import com.example.demo.dto.WorkerServiceMappingOperationResult;
@Service
@Transactional
public class WorkerServiceImpl implements WorkerService {

    private final UserRepository userRepository;
    private final WorkerProfileRepository workerProfileRepository;
    private final WorkerServiceMappingRepository workerServiceMappingRepository;
    private final ServiceSpecialisationRepository serviceSpecialisationRepository;
    private final WorkerProfilePhotoStorageService photoStorageService;
    private final WorkerServiceAreaRepository workerServiceAreaRepository;
    private final BookingRepository bookingRepository;
    private final WorkerWeeklyAvailabilityRepository weeklyAvailabilityRepository;
    private final WorkerBlockedPeriodRepository blockedPeriodRepository;
    private final WorkerAvailabilitySettingsRepository availabilitySettingsRepository;
    private final WorkerAppointmentSlotSettingsRepository
    appointmentSlotSettingsRepository;
    
    public WorkerServiceImpl(
            UserRepository userRepository,
            WorkerProfileRepository workerProfileRepository,
            WorkerServiceMappingRepository workerServiceMappingRepository,
            ServiceSpecialisationRepository serviceSpecialisationRepository,
            WorkerProfilePhotoStorageService photoStorageService,
            WorkerServiceAreaRepository workerServiceAreaRepository,
            BookingRepository bookingRepository,
            WorkerWeeklyAvailabilityRepository weeklyAvailabilityRepository,
            WorkerBlockedPeriodRepository blockedPeriodRepository,
            WorkerAvailabilitySettingsRepository availabilitySettingsRepository,
            WorkerAppointmentSlotSettingsRepository appointmentSlotSettingsRepository) {

        this.userRepository = userRepository;
        this.workerProfileRepository = workerProfileRepository;
        this.workerServiceMappingRepository = workerServiceMappingRepository;
        this.serviceSpecialisationRepository = serviceSpecialisationRepository;
        this.photoStorageService = photoStorageService;
        this.workerServiceAreaRepository = workerServiceAreaRepository;
        this.bookingRepository = bookingRepository;
        this.weeklyAvailabilityRepository = weeklyAvailabilityRepository;
        this.blockedPeriodRepository = blockedPeriodRepository;
        this.availabilitySettingsRepository = availabilitySettingsRepository;
        this.appointmentSlotSettingsRepository =
                appointmentSlotSettingsRepository;
    }

    // --------------------------------------------------
    // COMMON WORKER PROFILE RETRIEVAL
    // --------------------------------------------------

    private WorkerProfile getWorkerProfile(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        if (user.getRole() != Role.WORKER) {
            throw new BadRequestException(
                    "Only workers can access worker profiles");
        }

        return workerProfileRepository.findByUserUserId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Worker profile not found"));
    }

    private WorkerProfile getWorkerProfileForUpdate(Long userId) {
        WorkerProfile profile = workerProfileRepository
                .findByUserUserIdForUpdate(userId)
                .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Worker profile not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                                new ResourceNotFoundException("User not found"));

        if (user.getRole() != Role.WORKER) {
            throw new BadRequestException(
                    "Only workers can access worker profiles");
        }

        return profile;
    }

    // --------------------------------------------------
    // WORKER PROFILE
    // --------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public WorkerProfileResponse getMyProfile(Long userId) {
        return convertToResponse(getWorkerProfile(userId));
    }

    @Override
    public WorkerProfileResponse updateMyProfile(
            Long userId,
            WorkerProfileUpdateRequest request) {

        WorkerProfile profile = getWorkerProfile(userId);

        if (request.getProfession() != null) {
            profile.setProfession(request.getProfession().trim());
        }

        if (request.getSpecialization() != null) {
            profile.setSpecialization(
                    request.getSpecialization().trim());
        }

        if (request.getExperienceYears() != null) {
            profile.setExperienceYears(request.getExperienceYears());
        }

        if (request.getProfessionalDescription() != null) {
            profile.setProfessionalDescription(
                    request.getProfessionalDescription().trim());
        }

        if (request.getResidentialAddress() != null) {
            profile.setResidentialAddress(
                    request.getResidentialAddress().trim());
        }

        if (request.getCity() != null) {
            profile.setCity(request.getCity().trim());
        }

        if (request.getLocality() != null) {
            profile.setLocality(request.getLocality().trim());
        }

        return convertToResponse(
                workerProfileRepository.save(profile));
    }

    // --------------------------------------------------
    // WORKER SKILLS
    // --------------------------------------------------

    @Override
    public WorkerProfileResponse addSkill(
            Long userId,
            WorkerSkillRequest request) {

        WorkerProfile profile = getWorkerProfile(userId);

        boolean duplicate = profile.getSkills().stream()
                .anyMatch(skill ->
                        skill.getSkillName().equalsIgnoreCase(
                                request.getSkillName().trim()));

        if (duplicate) {
            throw new BadRequestException(
                    "This skill is already added to your profile");
        }

        WorkerSkill skill = new WorkerSkill();
        skill.setSkillName(request.getSkillName().trim());
        skill.setDescription(
                request.getDescription() == null
                        ? null : request.getDescription().trim());
        skill.setExperienceYears(
                request.getExperienceYears() == null
                        ? 0 : request.getExperienceYears());

        profile.addSkill(skill);

        workerProfileRepository.save(profile);

        return convertToResponse(profile);
    }

    @Override
    public WorkerProfileResponse deleteSkill(
            Long userId,
            Long skillId) {

        WorkerProfile profile = getWorkerProfile(userId);

        WorkerSkill skill = profile.getSkills().stream()
                .filter(item -> item.getSkillId().equals(skillId))
                .findFirst()
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Skill not found in your profile"));

        profile.getSkills().remove(skill);
        workerProfileRepository.save(profile);

        return convertToResponse(profile);
    }

    // --------------------------------------------------
    // WORKER QUALIFICATIONS
    // --------------------------------------------------

    @Override
    public WorkerProfileResponse addQualification(
            Long userId,
            WorkerQualificationRequest request) {

        WorkerProfile profile = getWorkerProfile(userId);

        WorkerQualification qualification =
                new WorkerQualification();

        qualification.setQualificationName(
                request.getQualificationName().trim());

        qualification.setIssuingOrganization(
                request.getIssuingOrganization() == null
                        ? null : request.getIssuingOrganization().trim());

        qualification.setYearObtained(request.getYearObtained());

        qualification.setCertificateReference(
                request.getCertificateReference() == null
                        ? null : request.getCertificateReference().trim());

        profile.addQualification(qualification);

        workerProfileRepository.save(profile);

        return convertToResponse(profile);
    }

    @Override
    public WorkerProfileResponse deleteQualification(
            Long userId,
            Long qualificationId) {

        WorkerProfile profile = getWorkerProfile(userId);

        WorkerQualification qualification =
                profile.getQualifications().stream()
                .filter(item ->
                        item.getQualificationId().equals(qualificationId))
                .findFirst()
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Qualification not found in your profile"));

        profile.getQualifications().remove(qualification);
        workerProfileRepository.save(profile);

        return convertToResponse(profile);
    }

    // --------------------------------------------------
    // WORKER SERVICE MANAGEMENT
    // --------------------------------------------------


@Override
public WorkerServiceMappingOperationResult addService(
        Long userId,
        Long specialisationId) {

    WorkerProfile profile = getWorkerProfile(userId);

    ServiceSpecialisation specialisation =
            getActiveSpecialisation(specialisationId);

    Long workerProfileId = profile.getWorkerProfileId();

    var existingMapping =
            workerServiceMappingRepository
                    .findByWorkerProfile_WorkerProfileIdAndSpecialisation_SpecialisationId(
                            workerProfileId,
                            specialisationId
                    );

    if (existingMapping.isPresent()) {

        WorkerServiceMapping mapping = existingMapping.get();

        if (Boolean.TRUE.equals(mapping.getActive())) {
            throw new BadRequestException(
                    "This service is already added to your profile"
            );
        }

        // Reactivate existing mapping
        mapping.setActive(true);

        WorkerServiceMappingResponse response =
                saveServiceMapping(mapping);

        return new WorkerServiceMappingOperationResult(
                response,
                false
        );
    }

    // Create a new mapping
    WorkerServiceMapping mapping = new WorkerServiceMapping();

    mapping.setWorkerProfile(profile);
    mapping.setSpecialisation(specialisation);
    mapping.setActive(true);

    WorkerServiceMappingResponse response =
            saveServiceMapping(mapping);

    return new WorkerServiceMappingOperationResult(
            response,
            true
    );
}


    @Override
    @Transactional(readOnly = true)
    public List<WorkerServiceMappingResponse> getMyServices(Long userId) {

        WorkerProfile profile = getWorkerProfile(userId);

        return workerServiceMappingRepository
                .findByWorkerProfile_WorkerProfileId(
                        profile.getWorkerProfileId())
                .stream()
                .map(this::convertToServiceMappingResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkerServiceMappingResponse> getMyActiveServices(
            Long userId) {

        WorkerProfile profile = getWorkerProfile(userId);

        return workerServiceMappingRepository
                .findByWorkerProfile_WorkerProfileIdAndActiveTrue(
                        profile.getWorkerProfileId())
                .stream()
                .filter(mapping -> isCategoryAndSpecialisationActive(
                        mapping.getSpecialisation()))
                .map(this::convertToServiceMappingResponse)
                .toList();
    }

    @Override
    public WorkerServiceMappingResponse deactivateService(
            Long userId,
            Long mappingId) {

        WorkerProfile profile = getWorkerProfile(userId);

        WorkerServiceMapping mapping = getOwnedMapping(
                mappingId,
                profile.getWorkerProfileId());

        if (Boolean.TRUE.equals(mapping.getActive())) {
            mapping.setActive(false);
        }

        return saveServiceMapping(mapping);
    }

    @Override
    public WorkerServiceMappingResponse reactivateService(
            Long userId,
            Long mappingId) {

        WorkerProfile profile = getWorkerProfile(userId);

        WorkerServiceMapping mapping = getOwnedMapping(
                mappingId,
                profile.getWorkerProfileId());

        if (!isCategoryAndSpecialisationActive(
                mapping.getSpecialisation())) {

            throw new BadRequestException(
                    "Cannot reactivate this service because its "
                    + "category or specialisation is inactive");
        }

        mapping.setActive(true);

        return saveServiceMapping(mapping);
    }

    // --------------------------------------------------
    // SERVICE MANAGEMENT HELPERS
    // --------------------------------------------------

    private ServiceSpecialisation getActiveSpecialisation(
            Long specialisationId) {

        ServiceSpecialisation specialisation =
                serviceSpecialisationRepository.findById(specialisationId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Service specialisation not found"));

        if (!isCategoryAndSpecialisationActive(specialisation)) {
            throw new BadRequestException(
                    "This service specialisation or its category is inactive");
        }

        return specialisation;
    }

    private boolean isCategoryAndSpecialisationActive(
            ServiceSpecialisation specialisation) {

        return Boolean.TRUE.equals(specialisation.getActive())
                && specialisation.getCategory() != null
                && Boolean.TRUE.equals(
                        specialisation.getCategory().getActive());
    }

    private WorkerServiceMapping getOwnedMapping(
            Long mappingId,
            Long workerProfileId) {

        WorkerServiceMapping mapping =
                workerServiceMappingRepository.findById(mappingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Worker service mapping not found"));

        if (!mapping.getWorkerProfile().getWorkerProfileId()
                .equals(workerProfileId)) {

            throw new ResourceNotFoundException(
                    "Worker service mapping not found");
        }

        return mapping;
    }

    private WorkerServiceMappingResponse saveServiceMapping(
            WorkerServiceMapping mapping) {

        try {
            WorkerServiceMapping savedMapping =
                    workerServiceMappingRepository.saveAndFlush(mapping);

            return convertToServiceMappingResponse(savedMapping);

        } catch (DataIntegrityViolationException e) {

            throw new BadRequestException(
                    "This service mapping already exists or violates "
                    + "a database constraint");
        }
    }

    private WorkerServiceMappingResponse convertToServiceMappingResponse(
            WorkerServiceMapping mapping) {

        ServiceSpecialisation specialisation =
                mapping.getSpecialisation();

        ServiceCategory category = specialisation.getCategory();

        return new WorkerServiceMappingResponse(
                mapping.getMappingId(),
                mapping.getWorkerProfile().getWorkerProfileId(),
                specialisation.getSpecialisationId(),
                specialisation.getSpecialisationName(),
                category.getCategoryId(),
                category.getCategoryName(),
                mapping.getActive(),
                mapping.getCreatedAt(),
                mapping.getUpdatedAt()
        );
    }
    

    // --------------------------------------------------
    // WEEKLY AVAILABILITY MANAGEMENT
    // --------------------------------------------------

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public WorkerWeeklyAvailabilityResponse addWeeklySchedule(
            Long userId,
            WorkerWeeklyAvailabilityRequest request) {

        WorkerProfile profile = getWorkerProfileForUpdate(userId);

        validateWorkingWindow(
                request.getStartTime(),
                request.getEndTime()
        );

        validateNoScheduleOverlap(
                profile.getWorkerProfileId(),
                request.getDayOfWeek(),
                request.getStartTime(),
                request.getEndTime(),
                null
        );

        WorkerWeeklyAvailability schedule =
                new WorkerWeeklyAvailability();

        schedule.setWorkerProfile(profile);
        schedule.setDayOfWeek(request.getDayOfWeek());
        schedule.setStartTime(request.getStartTime());
        schedule.setEndTime(request.getEndTime());
        schedule.setActive(true);

        return convertToWeeklyResponse(
                weeklyAvailabilityRepository.saveAndFlush(schedule)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkerWeeklyAvailabilityResponse> getWeeklySchedules(
            Long userId) {

        WorkerProfile profile = getWorkerProfile(userId);

        return weeklyAvailabilityRepository
                .findByWorkerProfile_WorkerProfileIdOrderByDayOfWeekAscStartTimeAsc(
                        profile.getWorkerProfileId()
                )
                .stream()
                .map(this::convertToWeeklyResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkerWeeklyAvailabilityResponse> getActiveWeeklySchedules(
            Long userId) {

        WorkerProfile profile = getWorkerProfile(userId);

        return weeklyAvailabilityRepository
                .findByWorkerProfile_WorkerProfileIdAndActiveTrueOrderByDayOfWeekAscStartTimeAsc(
                        profile.getWorkerProfileId()
                )
                .stream()
                .map(this::convertToWeeklyResponse)
                .toList();
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public WorkerWeeklyAvailabilityResponse updateWeeklySchedule(
            Long userId,
            Long scheduleId,
            WorkerWeeklyAvailabilityRequest request) {

        WorkerProfile profile = getWorkerProfileForUpdate(userId);

        WorkerWeeklyAvailability schedule =
                getOwnedSchedule(scheduleId, profile.getWorkerProfileId());

        validateWorkingWindow(
                request.getStartTime(),
                request.getEndTime()
        );

        validateNoScheduleOverlap(
                profile.getWorkerProfileId(),
                request.getDayOfWeek(),
                request.getStartTime(),
                request.getEndTime(),
                scheduleId
        );

        schedule.setDayOfWeek(request.getDayOfWeek());
        schedule.setStartTime(request.getStartTime());
        schedule.setEndTime(request.getEndTime());

        return convertToWeeklyResponse(
                weeklyAvailabilityRepository.saveAndFlush(schedule)
        );
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public WorkerWeeklyAvailabilityResponse deactivateWeeklySchedule(
            Long userId,
            Long scheduleId) {

        WorkerProfile profile = getWorkerProfileForUpdate(userId);

        WorkerWeeklyAvailability schedule =
                getOwnedSchedule(scheduleId, profile.getWorkerProfileId());

        schedule.setActive(false);

        return convertToWeeklyResponse(
                weeklyAvailabilityRepository.saveAndFlush(schedule)
        );
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public WorkerWeeklyAvailabilityResponse reactivateWeeklySchedule(
            Long userId,
            Long scheduleId) {

        WorkerProfile profile = getWorkerProfileForUpdate(userId);

        WorkerWeeklyAvailability schedule =
                getOwnedSchedule(scheduleId, profile.getWorkerProfileId());

        validateNoScheduleOverlap(
                profile.getWorkerProfileId(),
                schedule.getDayOfWeek(),
                schedule.getStartTime(),
                schedule.getEndTime(),
                scheduleId
        );

        schedule.setActive(true);

        return convertToWeeklyResponse(
                weeklyAvailabilityRepository.saveAndFlush(schedule)
        );
    }

    private WorkerWeeklyAvailability getOwnedSchedule(
            Long scheduleId,
            Long workerProfileId) {

        return weeklyAvailabilityRepository
                .findByScheduleIdAndWorkerProfile_WorkerProfileId(
                        scheduleId,
                        workerProfileId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Weekly schedule not found"
                        ));
    }

    private void validateWorkingWindow(
            java.time.LocalTime startTime,
            java.time.LocalTime endTime) {

        if (startTime == null || endTime == null
                || !endTime.isAfter(startTime)) {
            throw new BadRequestException(
                    "End time must be later than start time"
            );
        }
    }

    private void validateNoScheduleOverlap(
            Long workerProfileId,
            DayOfWeek day,
            java.time.LocalTime start,
            java.time.LocalTime end,
            Long excludedScheduleId) {

        List<WorkerWeeklyAvailability> schedules =
                weeklyAvailabilityRepository
                .findByWorkerProfile_WorkerProfileIdAndDayOfWeekAndActiveTrue(
                        workerProfileId,
                        day
                );

        boolean overlap = schedules.stream()
                .filter(s -> !Objects.equals(
                        s.getScheduleId(), excludedScheduleId))
                .anyMatch(s ->
                        start.isBefore(s.getEndTime())
                        && end.isAfter(s.getStartTime())
                );

        if (overlap) {
            throw new BadRequestException(
                    "This working window overlaps an existing schedule"
            );
        }
    }

    private WorkerWeeklyAvailabilityResponse convertToWeeklyResponse(
            WorkerWeeklyAvailability schedule) {

        return new WorkerWeeklyAvailabilityResponse(
                schedule.getScheduleId(),
                schedule.getWorkerProfile().getWorkerProfileId(),
                schedule.getDayOfWeek(),
                schedule.getStartTime(),
                schedule.getEndTime(),
                schedule.getActive(),
                schedule.getCreatedAt(),
                schedule.getUpdatedAt()
        );
    }

    // --------------------------------------------------
    // BLOCKED PERIOD MANAGEMENT
    // --------------------------------------------------

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public WorkerBlockedPeriodResponse addBlockedPeriod(
            Long userId,
            WorkerBlockedPeriodRequest request) {

        WorkerProfile profile = getWorkerProfileForUpdate(userId);

        validateBlockedPeriod(
                request.getStartDateTime(),
                request.getEndDateTime()
        );

        validateNoBlockedPeriodOverlap(
                profile.getWorkerProfileId(),
                request.getStartDateTime(),
                request.getEndDateTime(),
                null
        );

        WorkerBlockedPeriod period = new WorkerBlockedPeriod();

        period.setWorkerProfile(profile);
        period.setStartDateTime(request.getStartDateTime());
        period.setEndDateTime(request.getEndDateTime());
        period.setReason(normalizeOptional(request.getReason()));
        period.setActive(true);

        return convertToBlockedResponse(
                blockedPeriodRepository.saveAndFlush(period)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkerBlockedPeriodResponse> getBlockedPeriods(
            Long userId) {

        WorkerProfile profile = getWorkerProfile(userId);

        return blockedPeriodRepository
                .findByWorkerProfile_WorkerProfileIdOrderByStartDateTimeAsc(
                        profile.getWorkerProfileId()
                )
                .stream()
                .map(this::convertToBlockedResponse)
                .toList();
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public WorkerBlockedPeriodResponse updateBlockedPeriod(
            Long userId,
            Long blockedPeriodId,
            WorkerBlockedPeriodRequest request) {

        WorkerProfile profile = getWorkerProfileForUpdate(userId);

        WorkerBlockedPeriod period = getOwnedBlockedPeriod(
                blockedPeriodId,
                profile.getWorkerProfileId()
        );

        validateBlockedPeriod(
                request.getStartDateTime(),
                request.getEndDateTime()
        );

        validateNoBlockedPeriodOverlap(
                profile.getWorkerProfileId(),
                request.getStartDateTime(),
                request.getEndDateTime(),
                blockedPeriodId
        );

        period.setStartDateTime(request.getStartDateTime());
        period.setEndDateTime(request.getEndDateTime());
        period.setReason(normalizeOptional(request.getReason()));

        return convertToBlockedResponse(
                blockedPeriodRepository.saveAndFlush(period)
        );
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public WorkerBlockedPeriodResponse deactivateBlockedPeriod(
            Long userId,
            Long blockedPeriodId) {

        WorkerProfile profile = getWorkerProfileForUpdate(userId);

        WorkerBlockedPeriod period = getOwnedBlockedPeriod(
                blockedPeriodId,
                profile.getWorkerProfileId()
        );

        period.setActive(false);

        return convertToBlockedResponse(
                blockedPeriodRepository.saveAndFlush(period)
        );
    }

    private WorkerBlockedPeriod getOwnedBlockedPeriod(
            Long blockedPeriodId,
            Long workerProfileId) {

        return blockedPeriodRepository
                .findByBlockedPeriodIdAndWorkerProfile_WorkerProfileId(
                        blockedPeriodId,
                        workerProfileId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Blocked period not found"
                        ));
    }

    private void validateBlockedPeriod(
            LocalDateTime start,
            LocalDateTime end) {

        if (start == null || end == null || !end.isAfter(start)) {
            throw new BadRequestException(
                    "Blocked period end must be after its start"
            );
        }

        if (!start.isAfter(LocalDateTime.now())) {
            throw new BadRequestException(
                    "Blocked period must start in the future"
            );
        }
    }

    private void validateNoBlockedPeriodOverlap(
            Long workerProfileId,
            LocalDateTime start,
            LocalDateTime end,
            Long excludedPeriodId) {

        List<WorkerBlockedPeriod> periods =
                blockedPeriodRepository
                .findByWorkerProfile_WorkerProfileIdAndActiveTrueOrderByStartDateTimeAsc(
                        workerProfileId
                );

        boolean overlap = periods.stream()
                .filter(p -> !Objects.equals(
                        p.getBlockedPeriodId(), excludedPeriodId))
                .anyMatch(p ->
                        start.isBefore(p.getEndDateTime())
                        && end.isAfter(p.getStartDateTime())
                );

        if (overlap) {
            throw new BadRequestException(
                    "This blocked period overlaps an existing blocked period"
            );
        }
    }

    private String normalizeOptional(String value) {
        return value == null || value.isBlank()
                ? null : value.trim();
    }

    private WorkerBlockedPeriodResponse convertToBlockedResponse(
            WorkerBlockedPeriod period) {

        return new WorkerBlockedPeriodResponse(
                period.getBlockedPeriodId(),
                period.getWorkerProfile().getWorkerProfileId(),
                period.getStartDateTime(),
                period.getEndDateTime(),
                period.getReason(),
                period.getActive(),
                period.getCreatedAt(),
                period.getUpdatedAt()
        );
    }

    // --------------------------------------------------
    // OVERALL AVAILABILITY STATUS
    // --------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public WorkerAvailabilityStatusResponse getAvailabilityStatus(
            Long userId) {

        WorkerProfile profile = getWorkerProfile(userId);

        WorkerAvailabilitySettings settings =
                availabilitySettingsRepository
                .findByWorkerProfile_WorkerProfileId(
                        profile.getWorkerProfileId()
                )
                .orElse(null);

        return new WorkerAvailabilityStatusResponse(
                profile.getWorkerProfileId(),
                settings == null
                        ? true : settings.getAvailableForWork(),
                settings == null
                        ? null : settings.getUpdatedAt()
        );
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public WorkerAvailabilityStatusResponse updateAvailabilityStatus(
            Long userId,
            WorkerAvailabilityStatusRequest request) {

        WorkerProfile profile = getWorkerProfileForUpdate(userId);

        WorkerAvailabilitySettings settings =
                availabilitySettingsRepository
                .findByWorkerProfile_WorkerProfileId(
                        profile.getWorkerProfileId()
                )
                .orElseGet(() -> {
                    WorkerAvailabilitySettings newSettings =
                            new WorkerAvailabilitySettings();
                    newSettings.setWorkerProfile(profile);
                    return newSettings;
                });

        settings.setAvailableForWork(
                request.getAvailableForWork()
        );

        WorkerAvailabilitySettings saved =
                availabilitySettingsRepository.saveAndFlush(settings);

        return new WorkerAvailabilityStatusResponse(
                profile.getWorkerProfileId(),
                saved.getAvailableForWork(),
                saved.getUpdatedAt()
        );
    }


    // --------------------------------------------------
    // WORKER PROFILE RESPONSE CONVERSION
    // --------------------------------------------------

    private WorkerProfileResponse convertToResponse(
            WorkerProfile profile) {

        User user = profile.getUser();

        List<WorkerSkillResponse> skills =
                profile.getSkills().stream()
                .map(skill -> new WorkerSkillResponse(
                        skill.getSkillId(),
                        skill.getSkillName(),
                        skill.getDescription(),
                        skill.getExperienceYears()
                ))
                .toList();

        List<WorkerQualificationResponse> qualifications =
                profile.getQualifications().stream()
                .map(qualification ->
                        new WorkerQualificationResponse(
                                qualification.getQualificationId(),
                                qualification.getQualificationName(),
                                qualification.getIssuingOrganization(),
                                qualification.getYearObtained(),
                                qualification.getCertificateReference()
                        ))
                .toList();

        return new WorkerProfileResponse(
                profile.getWorkerProfileId(),
                user.getUserId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                profile.getProfession(),
                profile.getSpecialization(),
                profile.getExperienceYears(),
                profile.getProfessionalDescription(),
                profile.getResidentialAddress(),
                profile.getCity(),
                profile.getLocality(),
                profile.getProfilePhoto(),
                profile.getIdentityVerificationStatus(),
                profile.getSkillVerificationStatus(),
                skills,
                qualifications,
                profile.getCreatedAt(),
                profile.getUpdatedAt()
        );
    }

    // --------------------------------------------------
    // WORKER PROFILE PHOTO MANAGEMENT
    // --------------------------------------------------

    @Override
    public String uploadWorkerProfilePhoto(
            Long userId,
            MultipartFile file) {

        WorkerProfile profile = getWorkerProfile(userId);

        String oldPhoto = profile.getProfilePhoto();

        String newPhoto = photoStorageService.store(file);

        try {
            profile.setProfilePhoto(newPhoto);

            workerProfileRepository.saveAndFlush(profile);

        } catch (RuntimeException e) {

            photoStorageService.delete(newPhoto);

            throw e;
        }

        if (oldPhoto != null && !oldPhoto.equals(newPhoto)) {
            photoStorageService.delete(oldPhoto);
        }

        return newPhoto;
    }

    @Override
    @Transactional(readOnly = true)
    public Resource getWorkerProfilePhoto(Long userId) {

        WorkerProfile profile = getWorkerProfile(userId);

        String photoName = profile.getProfilePhoto();

        if (photoName == null || photoName.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Worker has not uploaded a profile photo"
            );
        }

        Path photoPath = photoStorageService.load(photoName);

        try {
            return new UrlResource(photoPath.toUri());

        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Worker profile photo not found"
            );
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Resource getWorkerProfilePhotoByProfileId(Long workerProfileId) {
        WorkerProfile profile = workerProfileRepository.findById(workerProfileId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Worker profile not found"));
        return getWorkerProfilePhoto(profile.getUser().getUserId());
    }

    @Override
    @Transactional(readOnly = true)
    public String getWorkerProfilePhotoContentTypeByProfileId(
            Long workerProfileId) {
        WorkerProfile profile = workerProfileRepository.findById(workerProfileId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Worker profile not found"));
        return getWorkerProfilePhotoContentType(
                profile.getUser().getUserId());
    }

    @Override
    @Transactional(readOnly = true)
    public String getWorkerProfilePhotoContentType(Long userId) {

        WorkerProfile profile = getWorkerProfile(userId);

        String photoName = profile.getProfilePhoto();

        if (photoName == null || photoName.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Worker profile photo not found"
            );
        }

        if (photoName.endsWith(".png")) {
            return MediaType.IMAGE_PNG_VALUE;
        }

        if (photoName.endsWith(".jpg")) {
            return MediaType.IMAGE_JPEG_VALUE;
        }

        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Unsupported worker profile photo"
        );
    }

    @Override
    public void deleteWorkerProfilePhoto(Long userId) {

        WorkerProfile profile = getWorkerProfile(userId);

        String photoName = profile.getProfilePhoto();

        if (photoName == null || photoName.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No worker profile photo available to delete"
            );
        }

        profile.setProfilePhoto(null);

        workerProfileRepository.saveAndFlush(profile);

        photoStorageService.delete(photoName);
    }
    

    // --------------------------------------------------
    // WORKER SERVICE AREA MANAGEMENT
    // --------------------------------------------------

    @Override
    public WorkerServiceAreaOperationResult addServiceArea(
            Long userId,
            WorkerServiceAreaRequest request) {

        WorkerProfile profile = getWorkerProfile(userId);

        validateCoordinates(
                request.getLatitude(),
                request.getLongitude()
        );

        String locality = normalize(request.getLocality());
        String city = normalize(request.getCity());
        String state = normalize(request.getState());
        String pincode = normalize(request.getPincode());

        Long workerProfileId = profile.getWorkerProfileId();

        var existingArea =
                workerServiceAreaRepository
                .findByWorkerProfile_WorkerProfileIdAndLocalityIgnoreCaseAndCityIgnoreCaseAndStateIgnoreCaseAndPincode(
                        workerProfileId,
                        locality,
                        city,
                        state,
                        pincode
                );

        if (existingArea.isPresent()) {

            WorkerServiceArea area = existingArea.get();

            if (Boolean.TRUE.equals(area.getActive())) {
                throw new BadRequestException(
                        "This service area is already added"
                );
            }

            area.setLatitude(request.getLatitude());
            area.setLongitude(request.getLongitude());
            area.setActive(true);

            WorkerServiceArea savedArea =
                    workerServiceAreaRepository.saveAndFlush(area);

            return new WorkerServiceAreaOperationResult(
                    convertToServiceAreaResponse(savedArea),
                    false
            );
        }

        WorkerServiceArea area = new WorkerServiceArea();

        area.setWorkerProfile(profile);
        area.setLocality(locality);
        area.setCity(city);
        area.setState(state);
        area.setPincode(pincode);
        area.setLatitude(request.getLatitude());
        area.setLongitude(request.getLongitude());
        area.setActive(true);

        try {
            WorkerServiceArea savedArea =
                    workerServiceAreaRepository.saveAndFlush(area);

            return new WorkerServiceAreaOperationResult(
                    convertToServiceAreaResponse(savedArea),
                    true
            );

        } catch (DataIntegrityViolationException e) {
            throw new BadRequestException(
                    "This service area already exists or violates "
                    + "a database constraint"
            );
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkerServiceAreaResponse> getMyServiceAreas(
            Long userId) {

        WorkerProfile profile = getWorkerProfile(userId);

        return workerServiceAreaRepository
                .findByWorkerProfile_WorkerProfileIdOrderByCreatedAtDesc(
                        profile.getWorkerProfileId()
                )
                .stream()
                .map(this::convertToServiceAreaResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkerServiceAreaResponse> getMyActiveServiceAreas(
            Long userId) {

        WorkerProfile profile = getWorkerProfile(userId);

        return workerServiceAreaRepository
                .findByWorkerProfile_WorkerProfileIdAndActiveTrueOrderByCreatedAtDesc(
                        profile.getWorkerProfileId()
                )
                .stream()
                .map(this::convertToServiceAreaResponse)
                .toList();
    }

    @Override
    public WorkerServiceAreaResponse updateServiceArea(
            Long userId,
            Long serviceAreaId,
            WorkerServiceAreaRequest request) {

        WorkerProfile profile = getWorkerProfile(userId);

        validateCoordinates(
                request.getLatitude(),
                request.getLongitude()
        );

        WorkerServiceArea area = getOwnedServiceArea(
                serviceAreaId,
                profile.getWorkerProfileId()
        );

        String locality = normalize(request.getLocality());
        String city = normalize(request.getCity());
        String state = normalize(request.getState());
        String pincode = normalize(request.getPincode());

        boolean duplicate =
                workerServiceAreaRepository
                .existsByWorkerProfile_WorkerProfileIdAndLocalityIgnoreCaseAndCityIgnoreCaseAndStateIgnoreCaseAndPincodeAndServiceAreaIdNot(
                        profile.getWorkerProfileId(),
                        locality,
                        city,
                        state,
                        pincode,
                        serviceAreaId
                );

        if (duplicate) {
            throw new BadRequestException(
                    "Another service area with these location details "
                    + "already exists"
            );
        }

        area.setLocality(locality);
        area.setCity(city);
        area.setState(state);
        area.setPincode(pincode);
        area.setLatitude(request.getLatitude());
        area.setLongitude(request.getLongitude());

        try {
            WorkerServiceArea savedArea =
                    workerServiceAreaRepository.saveAndFlush(area);

            return convertToServiceAreaResponse(savedArea);

        } catch (DataIntegrityViolationException e) {
            throw new BadRequestException(
                    "Service area update violates a database constraint"
            );
        }
    }

    @Override
    public WorkerServiceAreaResponse deactivateServiceArea(
            Long userId,
            Long serviceAreaId) {

        WorkerProfile profile = getWorkerProfile(userId);

        WorkerServiceArea area = getOwnedServiceArea(
                serviceAreaId,
                profile.getWorkerProfileId()
        );

        area.setActive(false);

        WorkerServiceArea savedArea =
                workerServiceAreaRepository.saveAndFlush(area);

        return convertToServiceAreaResponse(savedArea);
    }

    @Override
    public WorkerServiceAreaResponse reactivateServiceArea(
            Long userId,
            Long serviceAreaId) {

        WorkerProfile profile = getWorkerProfile(userId);

        WorkerServiceArea area = getOwnedServiceArea(
                serviceAreaId,
                profile.getWorkerProfileId()
        );

        area.setActive(true);

        WorkerServiceArea savedArea =
                workerServiceAreaRepository.saveAndFlush(area);

        return convertToServiceAreaResponse(savedArea);
    }

    // --------------------------------------------------
    // SERVICE AREA HELPERS
    // --------------------------------------------------

    private WorkerServiceArea getOwnedServiceArea(
            Long serviceAreaId,
            Long workerProfileId) {

        return workerServiceAreaRepository
                .findByServiceAreaIdAndWorkerProfile_WorkerProfileId(
                        serviceAreaId,
                        workerProfileId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Worker service area not found"
                        ));
    }

    private String normalize(String value) {
        return value.trim();
    }

    private void validateCoordinates(
            Double latitude,
            Double longitude) {

        if ((latitude == null) != (longitude == null)) {
            throw new BadRequestException(
                    "Latitude and longitude must be provided together"
            );
        }

        if (latitude != null) {

            if (!Double.isFinite(latitude)
                    || latitude < -90 || latitude > 90) {

                throw new BadRequestException(
                        "Latitude must be between -90 and 90"
                );
            }

            if (!Double.isFinite(longitude)
                    || longitude < -180 || longitude > 180) {

                throw new BadRequestException(
                        "Longitude must be between -180 and 180"
                );
            }
        }
    }

    private WorkerServiceAreaResponse convertToServiceAreaResponse(
            WorkerServiceArea area) {

        return new WorkerServiceAreaResponse(
                area.getServiceAreaId(),
                area.getWorkerProfile().getWorkerProfileId(),
                area.getLocality(),
                area.getCity(),
                area.getState(),
                area.getPincode(),
                area.getLatitude(),
                area.getLongitude(),
                area.getActive(),
                area.getCreatedAt(),
                area.getUpdatedAt()
        );
    }

 // --------------------------------------------------
 // APPOINTMENT SLOT SETTINGS
 // --------------------------------------------------

 private static final int DEFAULT_APPOINTMENT_DURATION = 60;

 private static final ZoneId BUSINESS_ZONE =
         ZoneId.of("Asia/Kolkata");


 @Override
 @Transactional(readOnly = true)
 public WorkerAppointmentSlotSettingsResponse getAppointmentSlotSettings(
         Long userId) {

     WorkerProfile profile = getWorkerProfile(userId);

     WorkerAppointmentSlotSettings settings =
             appointmentSlotSettingsRepository
                     .findByWorkerProfile_WorkerProfileId(
                             profile.getWorkerProfileId())
                     .orElse(null);

     int duration = settings == null
             ? DEFAULT_APPOINTMENT_DURATION
             : settings.getAppointmentDurationMinutes();

     return new WorkerAppointmentSlotSettingsResponse(
             profile.getWorkerProfileId(),
             duration,
             settings == null ? null : settings.getUpdatedAt()
     );
 }


 @Override
 @Transactional(isolation = Isolation.READ_COMMITTED)
 public WorkerAppointmentSlotSettingsResponse updateAppointmentSlotSettings(
         Long userId,
         WorkerAppointmentSlotSettingsRequest request) {

     WorkerProfile profile = getWorkerProfileForUpdate(userId);

     Integer duration = request.getAppointmentDurationMinutes();

     if (duration == null
             || duration < 15
             || duration > 240
             || duration % 15 != 0) {

         throw new BadRequestException(
                 "Appointment duration must be between 15 and 240 minutes "
                 + "and must be a multiple of 15"
         );
     }

     WorkerAppointmentSlotSettings settings =
             appointmentSlotSettingsRepository
                     .findByWorkerProfile_WorkerProfileId(
                             profile.getWorkerProfileId())
                     .orElseGet(() -> {
                         WorkerAppointmentSlotSettings newSettings =
                                 new WorkerAppointmentSlotSettings();

                         newSettings.setWorkerProfile(profile);
                         return newSettings;
                     });

     settings.setAppointmentDurationMinutes(duration);

     WorkerAppointmentSlotSettings saved =
             appointmentSlotSettingsRepository.saveAndFlush(settings);

     return new WorkerAppointmentSlotSettingsResponse(
             profile.getWorkerProfileId(),
             saved.getAppointmentDurationMinutes(),
             saved.getUpdatedAt()
     );
 }


 // --------------------------------------------------
 // DAILY APPOINTMENT SLOT GENERATION
 // --------------------------------------------------

 @Override
 @Transactional(readOnly = true)
 public WorkerDailySlotsResponse getMyDailySlots(
         Long userId,
         LocalDate date) {

     return generateDailySlots(userId, date, null);
 }

 @Override
 @Transactional(readOnly = true)
 public WorkerDailySlotsResponse getMyDailySlotsForBooking(
         Long userId,
         LocalDate date,
         Long excludedBookingId) {

     return generateDailySlots(userId, date, excludedBookingId);
 }

 private WorkerDailySlotsResponse generateDailySlots(
         Long userId,
         LocalDate date,
         Long excludedBookingId) {

     WorkerProfile profile = getWorkerProfile(userId);

     if (date == null) {
         throw new BadRequestException(
                 "Date is required to generate appointment slots"
         );
     }

     LocalDate today = LocalDate.now(BUSINESS_ZONE);

     if (date.isBefore(today)) {
         throw new BadRequestException(
                 "Cannot generate appointment slots for a past date"
         );
     }

     Long workerProfileId = profile.getWorkerProfileId();

     // Check overall worker availability.
     WorkerAvailabilitySettings availabilitySettings =
             availabilitySettingsRepository
                     .findByWorkerProfile_WorkerProfileId(workerProfileId)
                     .orElse(null);

     boolean availableForWork =
             availabilitySettings == null
                     || Boolean.TRUE.equals(
                             availabilitySettings.getAvailableForWork());

     // Read configured appointment duration.
     WorkerAppointmentSlotSettings slotSettings =
             appointmentSlotSettingsRepository
                     .findByWorkerProfile_WorkerProfileId(workerProfileId)
                     .orElse(null);

     int durationMinutes = slotSettings == null
             ? DEFAULT_APPOINTMENT_DURATION
             : slotSettings.getAppointmentDurationMinutes();

     List<AppointmentSlotResponse> availableSlots =
             new ArrayList<>();

     // If worker is unavailable, return an empty slot list.
     if (!availableForWork) {
         return new WorkerDailySlotsResponse(
                 workerProfileId,
                 date,
                 date.getDayOfWeek(),
                 durationMinutes,
                 false,
                 availableSlots
         );
     }

     // Get active schedules for the selected weekday.
     List<WorkerWeeklyAvailability> schedules =
             weeklyAvailabilityRepository
                     .findByWorkerProfile_WorkerProfileIdAndDayOfWeekAndActiveTrue(
                             workerProfileId,
                             date.getDayOfWeek()
                     );

     // Get active blocked periods.
     LocalDateTime dayStart = date.atStartOfDay();
     LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();

     List<WorkerBlockedPeriod> blockedPeriods =
             blockedPeriodRepository
                     .findByWorkerProfile_WorkerProfileIdAndActiveTrueOrderByStartDateTimeAsc(
                             workerProfileId
                     );

     List<Booking> existingBookings =
             bookingRepository
                     .findByWorkerProfile_WorkerProfileIdAndBookingStatusInAndAppointmentStartDateTimeLessThanAndAppointmentEndDateTimeGreaterThan(
                             workerProfileId,
                             List.of(BookingStatus.REQUESTED, BookingStatus.ACCEPTED),
                             dayEnd,
                             dayStart
                     );

     LocalDateTime now = LocalDateTime.now(BUSINESS_ZONE);

     for (WorkerWeeklyAvailability schedule : schedules) {

         LocalDateTime scheduleStart =
                 date.atTime(schedule.getStartTime());

         LocalDateTime scheduleEnd =
                 date.atTime(schedule.getEndTime());

         // Generate complete slots inside this working window.
         LocalDateTime slotStart = scheduleStart;

         while (!slotStart.plusMinutes(durationMinutes)
                 .isAfter(scheduleEnd)) {

             LocalDateTime slotEnd =
                     slotStart.plusMinutes(durationMinutes);

             // Do not include slots that have already started.
             boolean isPastSlot =
                     date.equals(today) && !slotStart.isAfter(now);

             // Exclude slots that intersect any active blocked period.
             final LocalDateTime currentSlotStart = slotStart;
             final LocalDateTime currentSlotEnd = slotEnd;

             boolean overlapsBlockedPeriod =
                     blockedPeriods.stream()
                             .filter(period ->
                                     period.getStartDateTime().isBefore(dayEnd)
                                     && period.getEndDateTime().isAfter(dayStart))
                             .anyMatch(period ->
                                     currentSlotStart.isBefore(period.getEndDateTime())
                                     && currentSlotEnd.isAfter(period.getStartDateTime())
                             );

             boolean overlapsExistingBooking =
                     existingBookings.stream()
                             .filter(booking -> !Objects.equals(
                                     booking.getBookingId(),
                                     excludedBookingId))
                             .anyMatch(booking ->
                                     currentSlotStart.isBefore(
                                             booking.getAppointmentEndDateTime())
                                     && currentSlotEnd.isAfter(
                                             booking.getAppointmentStartDateTime())
                             );

             if (!isPastSlot && !overlapsBlockedPeriod
                     && !overlapsExistingBooking) {
                 availableSlots.add(
                         new AppointmentSlotResponse(
                                 slotStart,
                                 slotEnd
                         )
                 );
             }

             slotStart = slotEnd;
         }
     }

     // Sort slots chronologically.
     availableSlots.sort(
             Comparator.comparing(
                     AppointmentSlotResponse::getStartDateTime)
     );

     return new WorkerDailySlotsResponse(
             workerProfileId,
             date,
             date.getDayOfWeek(),
             durationMinutes,
             true,
             availableSlots
     );
 }  
}