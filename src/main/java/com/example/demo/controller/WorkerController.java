
package com.example.demo.controller;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

import com.example.demo.dto.WorkerAppointmentSlotSettingsRequest;
import com.example.demo.dto.WorkerAppointmentSlotSettingsResponse;
import com.example.demo.dto.WorkerDailySlotsResponse;
import com.example.demo.dto.WorkerServiceAreaRequest;
import com.example.demo.dto.WorkerServiceAreaResponse;
import com.example.demo.dto.WorkerServiceAreaOperationResult;
import java.util.List;
import java.util.Map;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.dto.WorkerProfileResponse;
import com.example.demo.dto.WorkerProfileUpdateRequest;
import com.example.demo.dto.WorkerSkillRequest;
import com.example.demo.dto.WorkerQualificationRequest;
import com.example.demo.dto.WorkerServiceMappingResponse;
import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import com.example.demo.service.WorkerService;
import com.example.demo.dto.WorkerServiceMappingOperationResult;
import jakarta.validation.Valid;
import com.example.demo.dto.WorkerWeeklyAvailabilityRequest;
import com.example.demo.dto.WorkerWeeklyAvailabilityResponse;
import com.example.demo.dto.WorkerBlockedPeriodRequest;
import com.example.demo.dto.WorkerBlockedPeriodResponse;
import com.example.demo.dto.WorkerAvailabilityStatusRequest;
import com.example.demo.dto.WorkerAvailabilityStatusResponse;
@RestController
@RequestMapping("/api/worker")
@Validated
public class WorkerController {

    private final WorkerService workerService;
    private final UserService userService;

    public WorkerController(
            WorkerService workerService,
            UserService userService) {

        this.workerService = workerService;
        this.userService = userService;
    }

    // Get logged-in worker ID
    private Long getLoggedInWorkerId(Authentication authentication) {

        User user = userService.getUserByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("Authenticated user not found"));

        return user.getUserId();
    }

    // 1. Get worker profile
    @GetMapping("/profile")
    public ResponseEntity<WorkerProfileResponse> getMyProfile(
            Authentication authentication) {

        Long userId = getLoggedInWorkerId(authentication);

        return ResponseEntity.ok(
                workerService.getMyProfile(userId));
    }

    // 2. Update worker profile
    @PutMapping("/profile")
    public ResponseEntity<WorkerProfileResponse> updateMyProfile(
            Authentication authentication,
            @Valid @RequestBody WorkerProfileUpdateRequest request) {

        Long userId = getLoggedInWorkerId(authentication);

        return ResponseEntity.ok(
                workerService.updateMyProfile(userId, request));
    }

    // 3. Add skill
    @PostMapping("/profile/skills")
    public ResponseEntity<WorkerProfileResponse> addSkill(
            Authentication authentication,
            @Valid @RequestBody WorkerSkillRequest request) {

        Long userId = getLoggedInWorkerId(authentication);

        return ResponseEntity.ok(
                workerService.addSkill(userId, request));
    }

    // 4. Delete skill
    @DeleteMapping("/profile/skills/{skillId}")
    public ResponseEntity<WorkerProfileResponse> deleteSkill(
            Authentication authentication,
            @PathVariable Long skillId) {

        Long userId = getLoggedInWorkerId(authentication);

        return ResponseEntity.ok(
                workerService.deleteSkill(userId, skillId));
    }

    // 5. Add qualification
    @PostMapping("/profile/qualifications")
    public ResponseEntity<WorkerProfileResponse> addQualification(
            Authentication authentication,
            @Valid @RequestBody WorkerQualificationRequest request) {

        Long userId = getLoggedInWorkerId(authentication);

        return ResponseEntity.ok(
                workerService.addQualification(userId, request));
    }

    // 6. Delete qualification
    @DeleteMapping("/profile/qualifications/{qualificationId}")
    public ResponseEntity<WorkerProfileResponse> deleteQualification(
            Authentication authentication,
            @PathVariable Long qualificationId) {

        Long userId = getLoggedInWorkerId(authentication);

        return ResponseEntity.ok(
                workerService.deleteQualification(userId, qualificationId));
    }

    // 7. Upload or replace worker profile photo
    @PostMapping(
            value = "/profile/photo",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> uploadProfilePhoto(
            Authentication authentication,
            @RequestParam("file") MultipartFile file) {

        Long userId = getLoggedInWorkerId(authentication);

        workerService.uploadWorkerProfilePhoto(userId, file);

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "Worker profile photo uploaded successfully",
                        "profile",
                        workerService.getMyProfile(userId)
                )
        );
    }

    // 8. Retrieve logged-in worker's profile photo
    @GetMapping("/profile/photo")
    public ResponseEntity<Resource> getProfilePhoto(
            Authentication authentication) {

        Long userId = getLoggedInWorkerId(authentication);

        Resource photo = workerService.getWorkerProfilePhoto(userId);

        String contentType =
                workerService.getWorkerProfilePhotoContentType(userId);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "inline"
                )
                .body(photo);
    }

    // 9. Delete logged-in worker's profile photo
    @DeleteMapping("/profile/photo")
    public ResponseEntity<?> deleteProfilePhoto(
            Authentication authentication) {

        Long userId = getLoggedInWorkerId(authentication);

        workerService.deleteWorkerProfilePhoto(userId);

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "Worker profile photo deleted successfully"
                )
        );
    }

    // --------------------------------------------------
    // WORKER SERVICE MANAGEMENT
    // --------------------------------------------------

    // 10. Add a service

@PostMapping("/services/{specialisationId}")
public ResponseEntity<WorkerServiceMappingResponse> addService(
        Authentication authentication,
        @PathVariable Long specialisationId) {

    Long userId = getLoggedInWorkerId(authentication);

    WorkerServiceMappingOperationResult result =
            workerService.addService(userId, specialisationId);

    HttpStatus status = result.isCreated()
            ? HttpStatus.CREATED
            : HttpStatus.OK;

    return ResponseEntity.status(status)
            .body(result.getMapping());
}

    // 11. Get all selected services
    @GetMapping("/services")
    public ResponseEntity<List<WorkerServiceMappingResponse>> getMyServices(
            Authentication authentication) {

        Long userId = getLoggedInWorkerId(authentication);

        return ResponseEntity.ok(
                workerService.getMyServices(userId));
    }

    // 12. Get active services
    @GetMapping("/services/active")
    public ResponseEntity<List<WorkerServiceMappingResponse>>
            getMyActiveServices(Authentication authentication) {

        Long userId = getLoggedInWorkerId(authentication);

        return ResponseEntity.ok(
                workerService.getMyActiveServices(userId));
    }

    // 13. Deactivate a service
    @PatchMapping("/services/{mappingId}/deactivate")
    public ResponseEntity<WorkerServiceMappingResponse> deactivateService(
            Authentication authentication,
            @PathVariable Long mappingId) {

        Long userId = getLoggedInWorkerId(authentication);

        return ResponseEntity.ok(
                workerService.deactivateService(userId, mappingId));
    }

    // 14. Reactivate a service
    @PatchMapping("/services/{mappingId}/reactivate")
    public ResponseEntity<WorkerServiceMappingResponse> reactivateService(
            Authentication authentication,
            @PathVariable Long mappingId) {

        Long userId = getLoggedInWorkerId(authentication);

        return ResponseEntity.ok(
                workerService.reactivateService(userId, mappingId));
    }
    

    // --------------------------------------------------
    // WORKER SERVICE AREA MANAGEMENT
    // --------------------------------------------------

    // 15. Add service area
    @PostMapping("/service-areas")
    public ResponseEntity<WorkerServiceAreaResponse> addServiceArea(
            Authentication authentication,
            @Valid @RequestBody WorkerServiceAreaRequest request) {

        Long userId = getLoggedInWorkerId(authentication);

        WorkerServiceAreaOperationResult result =
                workerService.addServiceArea(userId, request);

        HttpStatus status = result.isCreated()
                ? HttpStatus.CREATED
                : HttpStatus.OK;

        return ResponseEntity.status(status)
                .body(result.getServiceArea());
    }

    // 16. Get all service areas
    @GetMapping("/service-areas")
    public ResponseEntity<List<WorkerServiceAreaResponse>>
            getMyServiceAreas(Authentication authentication) {

        Long userId = getLoggedInWorkerId(authentication);

        return ResponseEntity.ok(
                workerService.getMyServiceAreas(userId)
        );
    }

    // 17. Get active service areas
    @GetMapping("/service-areas/active")
    public ResponseEntity<List<WorkerServiceAreaResponse>>
            getMyActiveServiceAreas(Authentication authentication) {

        Long userId = getLoggedInWorkerId(authentication);

        return ResponseEntity.ok(
                workerService.getMyActiveServiceAreas(userId)
        );
    }

    // 18. Update service area
    @PutMapping("/service-areas/{serviceAreaId}")
    public ResponseEntity<WorkerServiceAreaResponse> updateServiceArea(
            Authentication authentication,
            @PathVariable Long serviceAreaId,
            @Valid @RequestBody WorkerServiceAreaRequest request) {

        Long userId = getLoggedInWorkerId(authentication);

        return ResponseEntity.ok(
                workerService.updateServiceArea(
                        userId,
                        serviceAreaId,
                        request
                )
        );
    }

    // 19. Deactivate service area
    @PatchMapping("/service-areas/{serviceAreaId}/deactivate")
    public ResponseEntity<WorkerServiceAreaResponse>
            deactivateServiceArea(
                    Authentication authentication,
                    @PathVariable Long serviceAreaId) {

        Long userId = getLoggedInWorkerId(authentication);

        return ResponseEntity.ok(
                workerService.deactivateServiceArea(
                        userId,
                        serviceAreaId
                )
        );
    }

    // 20. Reactivate service area
    @PatchMapping("/service-areas/{serviceAreaId}/reactivate")
    public ResponseEntity<WorkerServiceAreaResponse>
            reactivateServiceArea(
                    Authentication authentication,
                    @PathVariable Long serviceAreaId) {

        Long userId = getLoggedInWorkerId(authentication);

        return ResponseEntity.ok(
                workerService.reactivateServiceArea(
                        userId,
                        serviceAreaId
                )
        );
    }

 // --------------------------------------------------
 // APPOINTMENT SLOT MANAGEMENT
 // --------------------------------------------------

 // 21. Get appointment slot settings
 @GetMapping("/availability/slot-settings")
 public ResponseEntity<WorkerAppointmentSlotSettingsResponse>
         getAppointmentSlotSettings(Authentication authentication) {

     Long userId = getLoggedInWorkerId(authentication);

     return ResponseEntity.ok(
             workerService.getAppointmentSlotSettings(userId)
     );
 }


 // 22. Update appointment slot settings
 @PutMapping("/availability/slot-settings")
 public ResponseEntity<WorkerAppointmentSlotSettingsResponse>
         updateAppointmentSlotSettings(
                 Authentication authentication,
                 @Valid @RequestBody
                 WorkerAppointmentSlotSettingsRequest request) {

     Long userId = getLoggedInWorkerId(authentication);

     return ResponseEntity.ok(
             workerService.updateAppointmentSlotSettings(
                     userId,
                     request
             )
     );
 }


 // 23. Preview appointment slots for a date
 @GetMapping("/availability/slots")
 public ResponseEntity<WorkerDailySlotsResponse> getMyDailySlots(
         Authentication authentication,
         @RequestParam
         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
         LocalDate date) {

     Long userId = getLoggedInWorkerId(authentication);

     return ResponseEntity.ok(
             workerService.getMyDailySlots(userId, date)
     );
 }

 @GetMapping("/availability/weekly-schedules")
 public ResponseEntity<List<WorkerWeeklyAvailabilityResponse>>
         getWeeklySchedules(Authentication authentication) {

     Long userId = getLoggedInWorkerId(authentication);

     return ResponseEntity.ok(workerService.getWeeklySchedules(userId));
 }

 @GetMapping("/availability/weekly-schedules/active")
 public ResponseEntity<List<WorkerWeeklyAvailabilityResponse>>
         getActiveWeeklySchedules(Authentication authentication) {

     Long userId = getLoggedInWorkerId(authentication);

     return ResponseEntity.ok(
             workerService.getActiveWeeklySchedules(userId));
 }

 @PostMapping("/availability/weekly-schedules")
 public ResponseEntity<WorkerWeeklyAvailabilityResponse> addWeeklySchedule(
         Authentication authentication,
         @Valid @RequestBody WorkerWeeklyAvailabilityRequest request) {

     Long userId = getLoggedInWorkerId(authentication);

     return ResponseEntity.status(HttpStatus.CREATED)
             .body(workerService.addWeeklySchedule(userId, request));
 }

 @PutMapping("/availability/weekly-schedules/{scheduleId}")
 public ResponseEntity<WorkerWeeklyAvailabilityResponse>
         updateWeeklySchedule(
                 Authentication authentication,
                 @PathVariable Long scheduleId,
                 @Valid @RequestBody
                 WorkerWeeklyAvailabilityRequest request) {

     Long userId = getLoggedInWorkerId(authentication);

     return ResponseEntity.ok(
             workerService.updateWeeklySchedule(
                     userId, scheduleId, request));
 }

 @PatchMapping("/availability/weekly-schedules/{scheduleId}/deactivate")
 public ResponseEntity<WorkerWeeklyAvailabilityResponse>
         deactivateWeeklySchedule(
                 Authentication authentication,
                 @PathVariable Long scheduleId) {

     Long userId = getLoggedInWorkerId(authentication);

     return ResponseEntity.ok(
             workerService.deactivateWeeklySchedule(userId, scheduleId));
 }

 @PatchMapping("/availability/weekly-schedules/{scheduleId}/reactivate")
 public ResponseEntity<WorkerWeeklyAvailabilityResponse>
         reactivateWeeklySchedule(
                 Authentication authentication,
                 @PathVariable Long scheduleId) {

     Long userId = getLoggedInWorkerId(authentication);

     return ResponseEntity.ok(
             workerService.reactivateWeeklySchedule(userId, scheduleId));
 }

 @GetMapping("/availability/blocked-periods")
 public ResponseEntity<List<WorkerBlockedPeriodResponse>>
         getBlockedPeriods(Authentication authentication) {

     Long userId = getLoggedInWorkerId(authentication);

     return ResponseEntity.ok(workerService.getBlockedPeriods(userId));
 }

 @PostMapping("/availability/blocked-periods")
 public ResponseEntity<WorkerBlockedPeriodResponse> addBlockedPeriod(
         Authentication authentication,
         @Valid @RequestBody WorkerBlockedPeriodRequest request) {

     Long userId = getLoggedInWorkerId(authentication);

     return ResponseEntity.status(HttpStatus.CREATED)
             .body(workerService.addBlockedPeriod(userId, request));
 }

 @PutMapping("/availability/blocked-periods/{blockedPeriodId}")
 public ResponseEntity<WorkerBlockedPeriodResponse> updateBlockedPeriod(
         Authentication authentication,
         @PathVariable Long blockedPeriodId,
         @Valid @RequestBody WorkerBlockedPeriodRequest request) {

     Long userId = getLoggedInWorkerId(authentication);

     return ResponseEntity.ok(
             workerService.updateBlockedPeriod(
                     userId, blockedPeriodId, request));
 }

 @PatchMapping("/availability/blocked-periods/{blockedPeriodId}/deactivate")
 public ResponseEntity<WorkerBlockedPeriodResponse>
         deactivateBlockedPeriod(
                 Authentication authentication,
                 @PathVariable Long blockedPeriodId) {

     Long userId = getLoggedInWorkerId(authentication);

     return ResponseEntity.ok(
             workerService.deactivateBlockedPeriod(
                     userId, blockedPeriodId));
 }

 @GetMapping("/availability/status")
 public ResponseEntity<WorkerAvailabilityStatusResponse>
         getAvailabilityStatus(Authentication authentication) {

     Long userId = getLoggedInWorkerId(authentication);

     return ResponseEntity.ok(workerService.getAvailabilityStatus(userId));
 }

 @PutMapping("/availability/status")
 public ResponseEntity<WorkerAvailabilityStatusResponse>
         updateAvailabilityStatus(
                 Authentication authentication,
                 @Valid @RequestBody
                 WorkerAvailabilityStatusRequest request) {

     Long userId = getLoggedInWorkerId(authentication);

     return ResponseEntity.ok(
             workerService.updateAvailabilityStatus(userId, request));
 }
}
