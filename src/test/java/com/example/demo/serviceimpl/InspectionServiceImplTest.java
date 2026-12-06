package com.example.demo.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.entity.IdentityVerificationStatus;
import com.example.demo.entity.Role;
import com.example.demo.entity.SkillVerificationStatus;
import com.example.demo.entity.AccountStatus;
import com.example.demo.entity.User;
import com.example.demo.entity.WorkerProfile;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.CustomerProfileRepository;
import com.example.demo.repository.InspectionRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WorkerProfileRepository;
import com.example.demo.service.NotificationEventPublisher;

@ExtendWith(MockitoExtension.class)
class InspectionServiceImplTest {

    private static final Long USER_ID = 24L;
    private static final Long WORKER_PROFILE_ID = 31L;

    @Mock
    private InspectionRepository inspectionRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private WorkerProfileRepository workerProfileRepository;
    @Mock
    private CustomerProfileRepository customerProfileRepository;
    @Mock
    private NotificationEventPublisher notificationEvents;

    private InspectionServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new InspectionServiceImpl(
                inspectionRepository,
                bookingRepository,
                userRepository,
                workerProfileRepository,
                customerProfileRepository,
                notificationEvents);
    }

    @Test
    void inspectionHistoryUsesVerifiedWorkerOwnedPage() {
        User user = new User();
        user.setUserId(USER_ID);
        user.setRole(Role.WORKER);
        WorkerProfile worker = new WorkerProfile();
        worker.setWorkerProfileId(WORKER_PROFILE_ID);
        worker.setIdentityVerificationStatus(
                IdentityVerificationStatus.VERIFIED);
        worker.setSkillVerificationStatus(
                SkillVerificationStatus.VERIFIED);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(workerProfileRepository.findByUserUserId(USER_ID))
                .thenReturn(Optional.of(worker));
        when(inspectionRepository
                .findByBooking_WorkerProfile_WorkerProfileIdOrderByCreatedAtDesc(
                        WORKER_PROFILE_ID,
                        PageRequest.of(2, 10,
                                Sort.by(Sort.Direction.DESC, "createdAt"))))
                .thenReturn(new PageImpl<>(List.of()));

        var response = service.getWorkerInspectionHistory(USER_ID, 2, 10);

        assertEquals(0, response.getNumberOfElements());
        verify(inspectionRepository)
                .findByBooking_WorkerProfile_WorkerProfileIdOrderByCreatedAtDesc(
                        WORKER_PROFILE_ID,
                        PageRequest.of(2, 10,
                                Sort.by(Sort.Direction.DESC, "createdAt")));
    }

    @Test
    void inspectionHistoryRemainsReadableWhileVerificationIsPending() {
        User user = new User();
        user.setUserId(USER_ID);
        user.setRole(Role.WORKER);
        user.setAccountStatus(AccountStatus.ACTIVE);
        WorkerProfile worker = new WorkerProfile();
        worker.setWorkerProfileId(WORKER_PROFILE_ID);
        worker.setIdentityVerificationStatus(
                IdentityVerificationStatus.PENDING);
        worker.setSkillVerificationStatus(
                SkillVerificationStatus.NOT_SUBMITTED);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(workerProfileRepository.findByUserUserId(USER_ID))
                .thenReturn(Optional.of(worker));
        when(inspectionRepository
                .findByBooking_WorkerProfile_WorkerProfileIdOrderByCreatedAtDesc(
                        WORKER_PROFILE_ID,
                        PageRequest.of(0, 10,
                                Sort.by(Sort.Direction.DESC, "createdAt"))))
                .thenReturn(new PageImpl<>(List.of()));

        var response = service.getWorkerInspectionHistory(USER_ID, 0, 10);

        assertEquals(0, response.getNumberOfElements());
        verify(inspectionRepository)
                .findByBooking_WorkerProfile_WorkerProfileIdOrderByCreatedAtDesc(
                        WORKER_PROFILE_ID,
                        PageRequest.of(0, 10,
                                Sort.by(Sort.Direction.DESC, "createdAt")));
    }

    @Test
    void inspectionCreationStillRequiresWorkerVerification() {
        User user = new User();
        user.setUserId(USER_ID);
        user.setRole(Role.WORKER);
        user.setAccountStatus(AccountStatus.ACTIVE);
        WorkerProfile worker = new WorkerProfile();
        worker.setIdentityVerificationStatus(
                IdentityVerificationStatus.PENDING);
        worker.setSkillVerificationStatus(
                SkillVerificationStatus.VERIFIED);
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(workerProfileRepository.findByUserUserId(USER_ID))
                .thenReturn(Optional.of(worker));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.createInspection(USER_ID, 91L));

        assertEquals(403, exception.getStatusCode().value());
        verify(bookingRepository, never())
                .findByBookingIdAndWorkerProfile_WorkerProfileId(
                        91L, null);
    }

    @Test
    void inspectionHistoryRejectsInvalidPageBounds() {
        ResponseStatusException negativePage = assertThrows(
                ResponseStatusException.class,
                () -> service.getWorkerInspectionHistory(USER_ID, -1, 10));
        ResponseStatusException oversizedPage = assertThrows(
                ResponseStatusException.class,
                () -> service.getWorkerInspectionHistory(USER_ID, 0, 51));

        assertEquals(400, negativePage.getStatusCode().value());
        assertEquals(400, oversizedPage.getStatusCode().value());
        verify(userRepository, never()).findById(USER_ID);
    }
}
