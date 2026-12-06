package com.example.demo.service;

import com.example.demo.dto.WorkerWeeklyAvailabilityRequest;
import com.example.demo.dto.WorkerWeeklyAvailabilityResponse;
import com.example.demo.dto.WorkerBlockedPeriodRequest;
import com.example.demo.dto.WorkerBlockedPeriodResponse;
import com.example.demo.dto.WorkerAvailabilityStatusRequest;
import com.example.demo.dto.WorkerAvailabilityStatusResponse;

import java.util.List;

import com.example.demo.dto.WorkerProfileResponse;
import com.example.demo.dto.WorkerProfileUpdateRequest;
import com.example.demo.dto.WorkerSkillRequest;
import com.example.demo.dto.WorkerQualificationRequest;
import com.example.demo.dto.WorkerServiceMappingResponse;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;
import com.example.demo.dto.WorkerServiceMappingOperationResult;
import com.example.demo.dto.WorkerServiceAreaRequest;
import com.example.demo.dto.WorkerServiceAreaResponse;
import com.example.demo.dto.WorkerServiceAreaOperationResult;
import java.time.LocalDate;
import com.example.demo.dto.WorkerAppointmentSlotSettingsRequest;
import com.example.demo.dto.WorkerAppointmentSlotSettingsResponse;
import com.example.demo.dto.WorkerDailySlotsResponse;
public interface WorkerService {

    WorkerProfileResponse getMyProfile(Long userId);

    WorkerProfileResponse updateMyProfile(
            Long userId,
            WorkerProfileUpdateRequest request
    );

    WorkerProfileResponse addSkill(
            Long userId,
            WorkerSkillRequest request
    );

    WorkerProfileResponse deleteSkill(
            Long userId,
            Long skillId
    );

    WorkerProfileResponse addQualification(
            Long userId,
            WorkerQualificationRequest request
    );

    WorkerProfileResponse deleteQualification(
            Long userId,
            Long qualificationId
    );

    // Worker service management

    WorkerServiceMappingOperationResult addService(
            Long userId,
            Long specialisationId);

    List<WorkerServiceMappingResponse> getMyServices(Long userId);

    List<WorkerServiceMappingResponse> getMyActiveServices(Long userId);

    WorkerServiceMappingResponse deactivateService(
            Long userId,
            Long mappingId
    );

    WorkerServiceMappingResponse reactivateService(
            Long userId,
            Long mappingId
    );


    // Worker service area management

    WorkerServiceAreaOperationResult addServiceArea(
            Long userId,
            WorkerServiceAreaRequest request
    );

    List<WorkerServiceAreaResponse> getMyServiceAreas(
            Long userId
    );

    List<WorkerServiceAreaResponse> getMyActiveServiceAreas(
            Long userId
    );

    WorkerServiceAreaResponse updateServiceArea(
            Long userId,
            Long serviceAreaId,
            WorkerServiceAreaRequest request
    );

    WorkerServiceAreaResponse deactivateServiceArea(
            Long userId,
            Long serviceAreaId
    );

    WorkerServiceAreaResponse reactivateServiceArea(
            Long userId,
            Long serviceAreaId
    );

    // Worker profile photo management

    String uploadWorkerProfilePhoto(Long userId, MultipartFile file);

    Resource getWorkerProfilePhoto(Long userId);

    String getWorkerProfilePhotoContentType(Long userId);

    Resource getWorkerProfilePhotoByProfileId(Long workerProfileId);

    String getWorkerProfilePhotoContentTypeByProfileId(Long workerProfileId);

    void deleteWorkerProfilePhoto(Long userId);
    

    // Weekly availability

    WorkerWeeklyAvailabilityResponse addWeeklySchedule(
            Long userId,
            WorkerWeeklyAvailabilityRequest request
    );

    List<WorkerWeeklyAvailabilityResponse> getWeeklySchedules(
            Long userId
    );

    List<WorkerWeeklyAvailabilityResponse> getActiveWeeklySchedules(
            Long userId
    );

    WorkerWeeklyAvailabilityResponse updateWeeklySchedule(
            Long userId,
            Long scheduleId,
            WorkerWeeklyAvailabilityRequest request
    );

    WorkerWeeklyAvailabilityResponse deactivateWeeklySchedule(
            Long userId,
            Long scheduleId
    );

    WorkerWeeklyAvailabilityResponse reactivateWeeklySchedule(
            Long userId,
            Long scheduleId
    );

    // Blocked periods

    WorkerBlockedPeriodResponse addBlockedPeriod(
            Long userId,
            WorkerBlockedPeriodRequest request
    );

    List<WorkerBlockedPeriodResponse> getBlockedPeriods(
            Long userId
    );

    WorkerBlockedPeriodResponse updateBlockedPeriod(
            Long userId,
            Long blockedPeriodId,
            WorkerBlockedPeriodRequest request
    );

    WorkerBlockedPeriodResponse deactivateBlockedPeriod(
            Long userId,
            Long blockedPeriodId
    );

    // Overall availability status

    WorkerAvailabilityStatusResponse getAvailabilityStatus(
            Long userId
    );

    WorkerAvailabilityStatusResponse updateAvailabilityStatus(
            Long userId,
            WorkerAvailabilityStatusRequest request
    );
    
    WorkerAppointmentSlotSettingsResponse getAppointmentSlotSettings(
            Long userId);

    WorkerAppointmentSlotSettingsResponse updateAppointmentSlotSettings(
            Long userId,
            WorkerAppointmentSlotSettingsRequest request);

    WorkerDailySlotsResponse getMyDailySlots(
            Long userId,
            LocalDate date);

    WorkerDailySlotsResponse getMyDailySlotsForBooking(
            Long userId,
            LocalDate date,
            Long excludedBookingId);

}