package com.example.demo.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.lenient;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.entity.Booking;
import com.example.demo.entity.BookingStatus;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.entity.WorkerBlockedPeriod;
import com.example.demo.entity.WorkerProfile;
import com.example.demo.entity.WorkerWeeklyAvailability;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.ServiceSpecialisationRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WorkerAppointmentSlotSettingsRepository;
import com.example.demo.repository.WorkerAvailabilitySettingsRepository;
import com.example.demo.repository.WorkerBlockedPeriodRepository;
import com.example.demo.repository.WorkerProfileRepository;
import com.example.demo.repository.WorkerServiceAreaRepository;
import com.example.demo.repository.WorkerServiceMappingRepository;
import com.example.demo.repository.WorkerWeeklyAvailabilityRepository;
import com.example.demo.service.WorkerProfilePhotoStorageService;

@ExtendWith(MockitoExtension.class)
class WorkerServiceImplTest {

    private static final Long USER_ID = 24L;
    private static final Long WORKER_PROFILE_ID = 31L;
    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Kolkata");

    @Mock
    private UserRepository userRepository;
    @Mock
    private WorkerProfileRepository workerProfileRepository;
    @Mock
    private WorkerServiceMappingRepository workerServiceMappingRepository;
    @Mock
    private ServiceSpecialisationRepository serviceSpecialisationRepository;
    @Mock
    private WorkerProfilePhotoStorageService photoStorageService;
    @Mock
    private WorkerServiceAreaRepository workerServiceAreaRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private WorkerWeeklyAvailabilityRepository weeklyAvailabilityRepository;
    @Mock
    private WorkerBlockedPeriodRepository blockedPeriodRepository;
    @Mock
    private WorkerAvailabilitySettingsRepository availabilitySettingsRepository;
    @Mock
    private WorkerAppointmentSlotSettingsRepository appointmentSlotSettingsRepository;

    private WorkerServiceImpl workerService;
    private WorkerProfile workerProfile;
    private LocalDate date;
    private WorkerWeeklyAvailability schedule;

    @BeforeEach
    void setUp() {
        workerService = new WorkerServiceImpl(
                userRepository,
                workerProfileRepository,
                workerServiceMappingRepository,
                serviceSpecialisationRepository,
                photoStorageService,
                workerServiceAreaRepository,
                bookingRepository,
                weeklyAvailabilityRepository,
                blockedPeriodRepository,
                availabilitySettingsRepository,
                appointmentSlotSettingsRepository);

        User user = new User();
        user.setUserId(USER_ID);
        user.setRole(Role.WORKER);
        workerProfile = new WorkerProfile();
        workerProfile.setWorkerProfileId(WORKER_PROFILE_ID);
        workerProfile.setUser(user);

        date = LocalDate.now(BUSINESS_ZONE).plusDays(7);
        schedule = new WorkerWeeklyAvailability();
        schedule.setWorkerProfile(workerProfile);
        schedule.setDayOfWeek(date.getDayOfWeek());
        schedule.setStartTime(LocalTime.of(9, 0));
        schedule.setEndTime(LocalTime.of(12, 0));

        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(workerProfileRepository.findByUserUserId(USER_ID))
                .thenReturn(Optional.of(workerProfile));
        when(availabilitySettingsRepository
                .findByWorkerProfile_WorkerProfileId(WORKER_PROFILE_ID))
                .thenReturn(Optional.empty());
        when(appointmentSlotSettingsRepository
                .findByWorkerProfile_WorkerProfileId(WORKER_PROFILE_ID))
                .thenReturn(Optional.empty());
        when(weeklyAvailabilityRepository
                .findByWorkerProfile_WorkerProfileIdAndDayOfWeekAndActiveTrue(
                        WORKER_PROFILE_ID, date.getDayOfWeek()))
                .thenReturn(List.of(schedule));
        when(blockedPeriodRepository
                .findByWorkerProfile_WorkerProfileIdAndActiveTrueOrderByStartDateTimeAsc(
                        WORKER_PROFILE_ID))
                .thenReturn(List.of());
        lenient().when(bookingRepository
                .findByWorkerProfile_WorkerProfileIdAndBookingStatusInAndAppointmentStartDateTimeLessThanAndAppointmentEndDateTimeGreaterThan(
                        eq(WORKER_PROFILE_ID),
                        anyCollection(),
                        any(LocalDateTime.class),
                        any(LocalDateTime.class)))
                .thenReturn(List.of());
    }

    @Test
    void dailySlotsExcludeBlockedPeriods() {
        WorkerBlockedPeriod blockedPeriod = new WorkerBlockedPeriod();
        blockedPeriod.setWorkerProfile(workerProfile);
        blockedPeriod.setStartDateTime(date.atTime(10, 30));
        blockedPeriod.setEndDateTime(date.atTime(11, 30));
        when(blockedPeriodRepository
                .findByWorkerProfile_WorkerProfileIdAndActiveTrueOrderByStartDateTimeAsc(
                        WORKER_PROFILE_ID))
                .thenReturn(List.of(blockedPeriod));

        var response = workerService.getMyDailySlots(USER_ID, date);

        assertEquals(1, response.getSlots().size());
        assertEquals(date.atTime(9, 0),
                response.getSlots().get(0).getStartDateTime());
    }

    @Test
    void dailySlotsExcludeBookedIntervalsButKeepAdjacentSlots() {
        Booking booking = mock(Booking.class);
        when(booking.getBookingId()).thenReturn(90L);
        when(booking.getAppointmentStartDateTime())
                .thenReturn(date.atTime(10, 0));
        when(booking.getAppointmentEndDateTime())
                .thenReturn(date.atTime(11, 0));
        when(bookingRepository
                .findByWorkerProfile_WorkerProfileIdAndBookingStatusInAndAppointmentStartDateTimeLessThanAndAppointmentEndDateTimeGreaterThan(
                        eq(WORKER_PROFILE_ID),
                        anyCollection(),
                        any(LocalDateTime.class),
                        any(LocalDateTime.class)))
                .thenReturn(List.of(booking));

        var response = workerService.getMyDailySlots(USER_ID, date);

        assertEquals(2, response.getSlots().size());
        assertEquals(date.atTime(9, 0),
                response.getSlots().get(0).getStartDateTime());
        assertEquals(date.atTime(11, 0),
                response.getSlots().get(1).getStartDateTime());
    }

    @Test
    void bookingSlotGenerationCanExcludeTheCurrentBooking() {
        Booking booking = mock(Booking.class);
        when(booking.getBookingId()).thenReturn(90L);
        when(bookingRepository
                .findByWorkerProfile_WorkerProfileIdAndBookingStatusInAndAppointmentStartDateTimeLessThanAndAppointmentEndDateTimeGreaterThan(
                        eq(WORKER_PROFILE_ID),
                        anyCollection(),
                        any(LocalDateTime.class),
                        any(LocalDateTime.class)))
                .thenReturn(List.of(booking));

        var response = workerService.getMyDailySlotsForBooking(
                USER_ID, date, 90L);

        assertEquals(3, response.getSlots().size());
        assertTrue(response.getSlots().stream().anyMatch(slot ->
                slot.getStartDateTime().equals(date.atTime(10, 0))));
    }

    @Test
    void dailySlotsDoNotIncludeSlotsThatHaveAlreadyStartedToday() {
        LocalDate today = LocalDate.now(BUSINESS_ZONE);
        LocalDateTime now = LocalDateTime.now(BUSINESS_ZONE);
        schedule.setDayOfWeek(today.getDayOfWeek());
        schedule.setStartTime(LocalTime.MIDNIGHT);
        schedule.setEndTime(LocalTime.MAX);

        var response = workerService.getMyDailySlots(USER_ID, today);

        assertFalse(response.getSlots().stream()
                .anyMatch(slot ->
                        !slot.getStartDateTime().isAfter(now)));
    }
}
