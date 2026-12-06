package com.example.demo.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.server.ResponseStatusException;

import jakarta.persistence.LockModeType;

import com.example.demo.dto.AppointmentSlotResponse;
import com.example.demo.dto.BookingRescheduleDecisionRequest;
import com.example.demo.dto.BookingRescheduleRequest;
import com.example.demo.dto.CustomerBookingRequest;
import com.example.demo.dto.CustomerBookingResponse;
import com.example.demo.dto.InspectionFeeCalculationResponse;
import com.example.demo.dto.WorkerDailySlotsResponse;
import com.example.demo.entity.AccountStatus;
import com.example.demo.entity.Booking;
import com.example.demo.entity.BookingStatus;
import com.example.demo.entity.CustomerAddress;
import com.example.demo.entity.CustomerProfile;
import com.example.demo.entity.IdentityVerificationStatus;
import com.example.demo.entity.Role;
import com.example.demo.entity.RescheduleStatus;
import com.example.demo.entity.ServiceCategory;
import com.example.demo.entity.ServiceSpecialisation;
import com.example.demo.entity.SkillVerificationStatus;
import com.example.demo.entity.User;
import com.example.demo.entity.WorkerAvailabilitySettings;
import com.example.demo.entity.WorkerProfile;
import com.example.demo.entity.WorkerServiceMapping;
import com.example.demo.exception.BadRequestException;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.CustomerProfileRepository;
import com.example.demo.repository.ServiceSpecialisationRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WorkerAvailabilitySettingsRepository;
import com.example.demo.repository.WorkerProfileRepository;
import com.example.demo.repository.WorkerServiceAreaRepository;
import com.example.demo.repository.WorkerServiceMappingRepository;
import com.example.demo.repository.WorkerTravelOriginRepository;
import org.springframework.data.jpa.repository.Lock;
import com.example.demo.service.BookingExpiryService;
import com.example.demo.service.InspectionFeeCalculationService;
import com.example.demo.service.RoadDistanceService;
import com.example.demo.service.WorkerService;
import com.example.demo.service.WorkerTravelEligibilityService;
import com.example.demo.service.NotificationEventPublisher;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class BookingServiceImplTest {

    private static final Long CUSTOMER_USER_ID = 11L;
    private static final Long WORKER_USER_ID = 22L;
    private static final Long WORKER_PROFILE_ID = 31L;
    private static final Long SPECIALISATION_ID = 41L;
    private static final Long CATEGORY_ID = 51L;
    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Kolkata");

    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private CustomerProfileRepository customerProfileRepository;
    @Mock
    private WorkerProfileRepository workerProfileRepository;
    @Mock
    private ServiceSpecialisationRepository serviceSpecialisationRepository;
    @Mock
    private WorkerServiceMappingRepository workerServiceMappingRepository;
    @Mock
    private WorkerServiceAreaRepository workerServiceAreaRepository;
    @Mock
    private WorkerAvailabilitySettingsRepository availabilitySettingsRepository;
    @Mock
    private WorkerTravelOriginRepository workerTravelOriginRepository;
    @Mock
    private RoadDistanceService roadDistanceService;
    @Mock
    private InspectionFeeCalculationService inspectionFeeCalculationService;
    @Mock
    private WorkerTravelEligibilityService travelEligibilityService;
    @Mock
    private BookingExpiryService bookingExpiryService;
    @Mock
    private WorkerService workerService;
    @Mock
    private NotificationEventPublisher notificationEvents;

    private BookingServiceImpl bookingService;
    private CustomerBookingRequest request;
    private LocalDateTime slotStart;
    private LocalDateTime slotEnd;

    @BeforeEach
    void setUp() {
        bookingService = new BookingServiceImpl(
                bookingRepository,
                userRepository,
                customerProfileRepository,
                workerProfileRepository,
                serviceSpecialisationRepository,
                workerServiceMappingRepository,
                workerServiceAreaRepository,
                availabilitySettingsRepository,
                workerTravelOriginRepository,
                roadDistanceService,
                inspectionFeeCalculationService,
                travelEligibilityService,
                bookingExpiryService,
                workerService,
                notificationEvents);

        LocalDate appointmentDate =
                LocalDate.now(BUSINESS_ZONE).plusDays(7);
        slotStart = appointmentDate.atTime(10, 0);
        slotEnd = appointmentDate.atTime(11, 0);
        request = new CustomerBookingRequest();
        request.setWorkerProfileId(WORKER_PROFILE_ID);
        request.setSpecialisationId(SPECIALISATION_ID);
        request.setAppointmentStartDateTime(slotStart);
        request.setAppointmentEndDateTime(slotEnd);
        request.setProblemDescription("Repair request");
        request.setInspectionFeeAccepted(true);
        request.setAcceptedInspectionFee(new BigDecimal("100"));

        User customerUser = new User();
        customerUser.setUserId(CUSTOMER_USER_ID);
        customerUser.setRole(Role.CUSTOMER);
        customerUser.setAccountStatus(AccountStatus.ACTIVE);

        User workerUser = new User();
        workerUser.setUserId(WORKER_USER_ID);
        workerUser.setFullName("Worker");
        workerUser.setRole(Role.WORKER);
        workerUser.setAccountStatus(AccountStatus.ACTIVE);

        WorkerProfile workerProfile = new WorkerProfile();
        workerProfile.setWorkerProfileId(WORKER_PROFILE_ID);
        workerProfile.setUser(workerUser);
        workerProfile.setIdentityVerificationStatus(
                IdentityVerificationStatus.VERIFIED);
        workerProfile.setSkillVerificationStatus(
                SkillVerificationStatus.VERIFIED);

        CustomerAddress address = new CustomerAddress();
        address.setLatitude(12.0);
        address.setLongitude(77.0);
        address.setState("Karnataka");
        address.setAddressLabel("Home");
        address.setAddressLine("1 Main Road");
        address.setLocality("Central");
        address.setCity("Bengaluru");
        address.setPincode("560001");

        CustomerProfile customerProfile = new CustomerProfile();
        customerProfile.setProfileId(77L);
        customerProfile.setUser(customerUser);
        customerProfile.setSelectedServiceAddress(address);

        ServiceCategory category = new ServiceCategory();
        category.setCategoryId(CATEGORY_ID);
        category.setCategoryName("Repairs");
        category.setActive(true);

        ServiceSpecialisation specialisation = new ServiceSpecialisation();
        specialisation.setSpecialisationId(SPECIALISATION_ID);
        specialisation.setSpecialisationName("Appliance repair");
        specialisation.setActive(true);
        specialisation.setCategory(category);

        WorkerServiceMapping mapping = new WorkerServiceMapping();
        mapping.setWorkerProfile(workerProfile);
        mapping.setSpecialisation(specialisation);
        mapping.setActive(true);

        when(userRepository.findById(CUSTOMER_USER_ID))
                .thenReturn(Optional.of(customerUser));
        when(customerProfileRepository.findByUserUserId(CUSTOMER_USER_ID))
                .thenReturn(Optional.of(customerProfile));
        when(workerProfileRepository.findById(WORKER_PROFILE_ID))
                .thenReturn(Optional.of(workerProfile));
        when(workerProfileRepository.findByUserUserIdForUpdate(WORKER_USER_ID))
                .thenReturn(Optional.of(workerProfile));
        when(serviceSpecialisationRepository.findById(SPECIALISATION_ID))
                .thenReturn(Optional.of(specialisation));
        when(workerServiceMappingRepository
                .findByWorkerProfile_WorkerProfileIdAndSpecialisation_SpecialisationId(
                        WORKER_PROFILE_ID, SPECIALISATION_ID))
                .thenReturn(Optional.of(mapping));
        when(workerServiceAreaRepository
                .existsByWorkerProfile_WorkerProfileIdAndStateIgnoreCaseAndActiveTrue(
                        WORKER_PROFILE_ID, "Karnataka"))
                .thenReturn(true);
        when(availabilitySettingsRepository
                .findByWorkerProfile_WorkerProfileId(WORKER_PROFILE_ID))
                .thenReturn(Optional.<WorkerAvailabilitySettings>empty());
        when(travelEligibilityService.requireEligibleDistanceKm(
                WORKER_PROFILE_ID, address))
                .thenReturn(new BigDecimal("4"));

        InspectionFeeCalculationResponse fee =
                new InspectionFeeCalculationResponse(
                        new BigDecimal("8.000"),
                        new BigDecimal("50"),
                        new BigDecimal("5"),
                        new BigDecimal("40"),
                        new BigDecimal("90"),
                        new BigDecimal("50"),
                        new BigDecimal("200"),
                        new BigDecimal("100"),
                        "INR");
        when(inspectionFeeCalculationService
                .calculateInspectionFeeBreakdown(
                        any(BigDecimal.class), eq(CATEGORY_ID)))
                .thenReturn(fee);
        when(bookingRepository.findOverlappingBookingsForUpdate(
                anyLong(),
                anyCollection(),
                any(LocalDateTime.class),
                any(LocalDateTime.class)))
                .thenReturn(List.of());
        when(workerService.getMyDailySlotsForBooking(
                eq(WORKER_USER_ID),
                any(LocalDate.class),
                any()))
                .thenReturn(new WorkerDailySlotsResponse(
                        WORKER_PROFILE_ID,
                        slotStart.toLocalDate(),
                        slotStart.getDayOfWeek(),
                        60,
                        true,
                        List.of(new AppointmentSlotResponse(slotStart, slotEnd))));
        when(bookingRepository.saveAndFlush(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void createsBookingForAnExactAvailableSlot() {
        CustomerBookingResponse response =
                bookingService.createCustomerBooking(CUSTOMER_USER_ID, request);

        assertEquals(BookingStatus.REQUESTED, response.getBookingStatus());
        assertEquals(slotStart, response.getAppointmentStartDateTime());
        assertEquals(slotEnd, response.getAppointmentEndDateTime());
        verify(bookingRepository).saveAndFlush(any(Booking.class));

        InOrder order = inOrder(workerProfileRepository, bookingRepository);
        order.verify(workerProfileRepository)
                .findByUserUserIdForUpdate(WORKER_USER_ID);
        order.verify(bookingRepository).findOverlappingBookingsForUpdate(
                eq(WORKER_PROFILE_ID),
                anyCollection(),
                eq(slotEnd),
                eq(slotStart));
        order.verify(bookingRepository).saveAndFlush(any(Booking.class));
    }

    @Test
    void rejectsExpiredAppointmentBeforeLoadingBookingData() {
        LocalDateTime pastStart =
                LocalDateTime.now(BUSINESS_ZONE).minusHours(2);
        request.setAppointmentStartDateTime(pastStart);
        request.setAppointmentEndDateTime(pastStart.plusHours(1));

        assertThrows(BadRequestException.class,
                () -> bookingService.createCustomerBooking(
                        CUSTOMER_USER_ID, request));

        verify(userRepository, never()).findById(CUSTOMER_USER_ID);
    }

    @Test
    void listsWorkerBookingsForAnActiveWorkerWhileVerificationIsPending() {
        User workerUser = new User();
        workerUser.setUserId(WORKER_USER_ID);
        workerUser.setRole(Role.WORKER);
        workerUser.setAccountStatus(AccountStatus.ACTIVE);

        WorkerProfile profile = workerProfile();
        profile.setIdentityVerificationStatus(
                IdentityVerificationStatus.PENDING);
        profile.setSkillVerificationStatus(
                SkillVerificationStatus.NOT_SUBMITTED);

        when(userRepository.findById(WORKER_USER_ID))
                .thenReturn(Optional.of(workerUser));
        when(workerProfileRepository.findByUserUserId(WORKER_USER_ID))
                .thenReturn(Optional.of(profile));
        when(bookingRepository
                .findByWorkerProfile_WorkerProfileIdOrderByCreatedAtDesc(
                        eq(WORKER_PROFILE_ID), any(Pageable.class)))
                .thenReturn(new PageImpl<>(
                        List.of(), PageRequest.of(2, 5), 0));

        var response = bookingService.getWorkerBookings(
                WORKER_USER_ID, 2, 5);

        assertEquals(2, response.getNumber());
        assertEquals(5, response.getSize());
        assertEquals(0, response.getTotalElements());
        verify(bookingExpiryService).expireOverdueRequestedBookings();
        verify(bookingRepository)
                .findByWorkerProfile_WorkerProfileIdOrderByCreatedAtDesc(
                        eq(WORKER_PROFILE_ID), any(Pageable.class));
    }

    @Test
    void unverifiedWorkerCannotAcceptBooking() {
        User workerUser = new User();
        workerUser.setUserId(WORKER_USER_ID);
        workerUser.setRole(Role.WORKER);
        workerUser.setAccountStatus(AccountStatus.ACTIVE);
        WorkerProfile profile = workerProfile();
        profile.setIdentityVerificationStatus(
                IdentityVerificationStatus.PENDING);
        profile.setSkillVerificationStatus(
                SkillVerificationStatus.VERIFIED);
        when(userRepository.findById(WORKER_USER_ID))
                .thenReturn(Optional.of(workerUser));
        when(workerProfileRepository.findByUserUserId(WORKER_USER_ID))
                .thenReturn(Optional.of(profile));

        assertThrows(BadRequestException.class,
                () -> bookingService.acceptWorkerBooking(
                        WORKER_USER_ID, 92L));

        verify(bookingRepository, never())
                .findByBookingIdAndWorkerProfile_WorkerProfileId(
                        92L, WORKER_PROFILE_ID);
    }

    @Test
    void rejectsInvalidWorkerBookingHistoryPage() {
        assertThrows(BadRequestException.class,
                () -> bookingService.getWorkerBookings(
                        WORKER_USER_ID, -1, 10));

        verify(userRepository, never()).findById(WORKER_USER_ID);
        verify(bookingRepository, never())
                .findByWorkerProfile_WorkerProfileIdOrderByCreatedAtDesc(
                        anyLong(), any(Pageable.class));
    }

    @Test
    void rejectsAppointmentThatDoesNotMatchGeneratedAvailability() {
        LocalDateTime outsideStart = slotEnd;
        request.setAppointmentStartDateTime(outsideStart);
        request.setAppointmentEndDateTime(outsideStart.plusHours(1));

        assertThrows(BadRequestException.class,
                () -> bookingService.createCustomerBooking(
                        CUSTOMER_USER_ID, request));

        verify(bookingRepository, never()).saveAndFlush(any(Booking.class));
    }

    @Test
    void rejectsAnExistingOverlappingBookingWithConflict() {
        Booking existingBooking = new Booking();
        existingBooking.setBookingId(90L);
        existingBooking.setAppointmentStartDateTime(slotStart);
        existingBooking.setAppointmentEndDateTime(slotEnd);
        when(bookingRepository.findOverlappingBookingsForUpdate(
                anyLong(),
                anyCollection(),
                any(LocalDateTime.class),
                any(LocalDateTime.class)))
                .thenReturn(List.of(existingBooking));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> bookingService.createCustomerBooking(
                        CUSTOMER_USER_ID, request));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(workerService, never()).getMyDailySlotsForBooking(
                anyLong(), any(LocalDate.class), any());
        verify(bookingRepository, never()).saveAndFlush(any(Booking.class));
    }

    @Test
    void repositoryQueriesUsePessimisticLocksForWorkerAndOverlaps()
            throws NoSuchMethodException {

        Lock workerLock = WorkerProfileRepository.class
                .getMethod("findByUserUserIdForUpdate", Long.class)
                .getAnnotation(Lock.class);
        Lock bookingLock = BookingRepository.class
                .getMethod(
                        "findOverlappingBookingsForUpdate",
                        Long.class,
                        Collection.class,
                        LocalDateTime.class,
                        LocalDateTime.class)
                .getAnnotation(Lock.class);

        assertEquals(LockModeType.PESSIMISTIC_WRITE, workerLock.value());
        assertEquals(LockModeType.PESSIMISTIC_WRITE, bookingLock.value());
    }

    @Test
    void rejectsRescheduleProposalThatIsNotAnAvailableSlot() {
        Booking booking = mock(Booking.class);
        when(booking.getBookingId()).thenReturn(91L);
        when(booking.getWorkerProfile()).thenReturn(workerProfile());
        when(booking.getBookingStatus()).thenReturn(BookingStatus.ACCEPTED);
        when(booking.getAppointmentStartDateTime()).thenReturn(slotStart);
        when(bookingRepository
                .findByBookingIdAndCustomerProfile_ProfileId(91L, 77L))
                .thenReturn(Optional.of(booking));

        BookingRescheduleRequest rescheduleRequest =
                new BookingRescheduleRequest();
        rescheduleRequest.setProposedStartDateTime(slotEnd);
        rescheduleRequest.setProposedEndDateTime(slotEnd.plusHours(1));
        rescheduleRequest.setReason("Schedule change");

        assertThrows(BadRequestException.class,
                () -> bookingService.requestCustomerBookingReschedule(
                        CUSTOMER_USER_ID, 91L, rescheduleRequest));

        verify(bookingRepository, never()).saveAndFlush(booking);
    }

    @Test
    void revalidatesAvailabilityWhenApprovingPendingReschedule() {
        Booking booking = mock(Booking.class);
        when(booking.getBookingId()).thenReturn(92L);
        when(booking.getWorkerProfile()).thenReturn(workerProfile());
        when(booking.getBookingStatus()).thenReturn(BookingStatus.ACCEPTED);
        when(booking.getRescheduleStatus()).thenReturn(RescheduleStatus.PENDING);
        when(booking.getRescheduleRequestedBy()).thenReturn("WORKER");
        when(booking.getProposedAppointmentStartDateTime())
                .thenReturn(slotStart);
        when(booking.getProposedAppointmentEndDateTime()).thenReturn(slotEnd);
        when(bookingRepository
                .findByBookingIdAndCustomerProfile_ProfileId(92L, 77L))
                .thenReturn(Optional.of(booking));
        when(workerService.getMyDailySlotsForBooking(
                WORKER_USER_ID, slotStart.toLocalDate(), 92L))
                .thenReturn(new WorkerDailySlotsResponse(
                        WORKER_PROFILE_ID,
                        slotStart.toLocalDate(),
                        DayOfWeek.from(slotStart.toLocalDate()),
                        60,
                        true,
                        List.of()));

        BookingRescheduleDecisionRequest decision =
                new BookingRescheduleDecisionRequest();
        decision.setApproved(true);

        assertThrows(BadRequestException.class,
                () -> bookingService.respondToWorkerReschedule(
                        CUSTOMER_USER_ID, 92L, decision));

        verify(bookingRepository, never()).saveAndFlush(booking);
    }

    private WorkerProfile workerProfile() {
        WorkerProfile profile = new WorkerProfile();
        profile.setWorkerProfileId(WORKER_PROFILE_ID);
        User user = new User();
        user.setUserId(WORKER_USER_ID);
        user.setRole(Role.WORKER);
        user.setAccountStatus(AccountStatus.ACTIVE);
        profile.setUser(user);
        return profile;
    }
}
