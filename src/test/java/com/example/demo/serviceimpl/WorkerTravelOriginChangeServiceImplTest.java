package com.example.demo.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.WorkerTravelOriginChangeSubmission;
import com.example.demo.entity.AccountStatus;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.entity.WorkerDocument;
import com.example.demo.entity.WorkerDocumentType;
import com.example.demo.entity.WorkerProfile;
import com.example.demo.entity.WorkerTravelOrigin;
import com.example.demo.entity.WorkerTravelOriginChangeRequest;
import com.example.demo.entity.WorkerTravelOriginRequestStatus;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WorkerDocumentRepository;
import com.example.demo.repository.WorkerProfileRepository;
import com.example.demo.repository.WorkerTravelOriginChangeRequestRepository;
import com.example.demo.repository.WorkerTravelOriginRepository;
import com.example.demo.service.NotificationEventPublisher;

@ExtendWith(MockitoExtension.class)
class WorkerTravelOriginChangeServiceImplTest {

    private static final Long USER_ID = 10L;
    private static final Long WORKER_ID = 20L;
    private static final Long PROOF_ID = 30L;
    private static final Long REQUEST_ID = 40L;

    @Mock
    private WorkerTravelOriginChangeRequestRepository requestRepository;
    @Mock
    private WorkerTravelOriginRepository originRepository;
    @Mock
    private WorkerProfileRepository workerProfileRepository;
    @Mock
    private WorkerDocumentRepository documentRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private NotificationEventPublisher notificationEvents;

    private WorkerTravelOriginChangeServiceImpl service;
    private User workerUser;
    private WorkerProfile worker;
    private WorkerDocument proof;

    @BeforeEach
    void setUp() {
        service = new WorkerTravelOriginChangeServiceImpl(
                requestRepository,
                originRepository,
                workerProfileRepository,
                documentRepository,
                userRepository,
                notificationEvents);
        workerUser = new User();
        workerUser.setUserId(USER_ID);
        workerUser.setFullName("Worker");
        workerUser.setRole(Role.WORKER);
        workerUser.setAccountStatus(AccountStatus.ACTIVE);
        worker = new WorkerProfile();
        worker.setWorkerProfileId(WORKER_ID);
        worker.setUser(workerUser);
        proof = new WorkerDocument();
        proof.setDocumentType(WorkerDocumentType.ADDRESS_PROOF);
    }

    @Test
    void submittingRequestLeavesActiveOriginUntouched() {
        when(userRepository.findById(USER_ID))
                .thenReturn(Optional.of(workerUser));
        when(workerProfileRepository.findByUserUserIdForUpdate(USER_ID))
                .thenReturn(Optional.of(worker));
        when(requestRepository
                .existsByWorkerProfile_WorkerProfileIdAndStatus(
                        WORKER_ID, WorkerTravelOriginRequestStatus.PENDING))
                .thenReturn(false);
        when(documentRepository
                .findByDocumentIdAndWorkerProfileWorkerProfileId(
                        PROOF_ID, WORKER_ID))
                .thenReturn(Optional.of(proof));
        when(requestRepository.saveAndFlush(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.submit(USER_ID, submission());

        assertEquals(WorkerTravelOriginRequestStatus.PENDING,
                response.status());
        assertEquals("New street", response.addressLine());
        verify(originRepository, never())
                .saveAndFlush(any(WorkerTravelOrigin.class));
    }

    @Test
    void rejectsAnotherPendingRequestForTheSameWorker() {
        when(userRepository.findById(USER_ID))
                .thenReturn(Optional.of(workerUser));
        when(workerProfileRepository.findByUserUserIdForUpdate(USER_ID))
                .thenReturn(Optional.of(worker));
        when(requestRepository
                .existsByWorkerProfile_WorkerProfileIdAndStatus(
                        WORKER_ID, WorkerTravelOriginRequestStatus.PENDING))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.submit(USER_ID, submission()));

        assertEquals(409, exception.getStatusCode().value());
        verify(documentRepository, never())
                .findByDocumentIdAndWorkerProfileWorkerProfileId(
                        PROOF_ID, WORKER_ID);
    }

    @Test
    void rejectsSubmissionFromNonWorkerAccountBeforeLoadingProfile() {
        User customer = new User();
        customer.setUserId(USER_ID);
        customer.setRole(Role.CUSTOMER);
        customer.setAccountStatus(AccountStatus.ACTIVE);
        when(userRepository.findById(USER_ID))
                .thenReturn(Optional.of(customer));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.submit(USER_ID, submission()));

        assertEquals(403, exception.getStatusCode().value());
        verify(workerProfileRepository, never())
                .findByUserUserIdForUpdate(USER_ID);
    }

    @Test
    void approvalSnapshotsOldOriginAndUpdatesOnlyActiveOrigin() {
        User admin = new User();
        admin.setFullName("Admin");
        admin.setEmail("admin@example.test");
        admin.setRole(Role.ADMIN);
        admin.setAccountStatus(AccountStatus.ACTIVE);
        WorkerTravelOriginChangeRequest request =
                pendingRequest(worker, proof);
        WorkerTravelOrigin activeOrigin = new WorkerTravelOrigin();
        activeOrigin.setOriginId(1L);
        activeOrigin.setAddressLine("Old street");
        activeOrigin.setLocality("Old locality");
        activeOrigin.setCity("Old city");
        activeOrigin.setState("Old state");
        activeOrigin.setPincode("123456");
        activeOrigin.setLatitude(12.0);
        activeOrigin.setLongitude(77.0);
        when(userRepository.findByEmail("admin@example.test"))
                .thenReturn(Optional.of(admin));
        when(requestRepository.findByIdForUpdate(REQUEST_ID))
                .thenReturn(Optional.of(request));
        when(workerProfileRepository.findByUserUserIdForUpdate(USER_ID))
                .thenReturn(Optional.of(worker));
        when(originRepository
                .findByWorkerProfile_WorkerProfileId(WORKER_ID))
                .thenReturn(Optional.of(activeOrigin));
        when(originRepository.saveAndFlush(activeOrigin))
                .thenReturn(activeOrigin);
        when(requestRepository.saveAndFlush(request)).thenReturn(request);

        var response = service.approve(REQUEST_ID, "admin@example.test");

        assertEquals("Old street", request.getPreviousAddressLine());
        assertEquals("New street", activeOrigin.getAddressLine());
        assertEquals(WorkerTravelOriginRequestStatus.APPROVED,
                response.status());
        assertEquals("Old street", response.previousAddressLine());
        verify(originRepository).saveAndFlush(activeOrigin);
    }

    @Test
    void rejectionRecordsReasonWithoutChangingActiveOrigin() {
        User admin = new User();
        admin.setFullName("Admin");
        admin.setEmail("admin@example.test");
        admin.setRole(Role.ADMIN);
        admin.setAccountStatus(AccountStatus.ACTIVE);
        WorkerTravelOriginChangeRequest request =
                pendingRequest(worker, proof);
        when(userRepository.findByEmail("admin@example.test"))
                .thenReturn(Optional.of(admin));
        when(requestRepository.findByIdForUpdate(REQUEST_ID))
                .thenReturn(Optional.of(request));
        when(requestRepository.saveAndFlush(request)).thenReturn(request);

        var response = service.reject(
                REQUEST_ID, "admin@example.test", "Proof is unreadable");

        assertEquals(WorkerTravelOriginRequestStatus.REJECTED,
                response.status());
        assertEquals("Proof is unreadable", response.rejectionReason());
        verifyNoInteractions(originRepository);
    }

    private WorkerTravelOriginChangeSubmission submission() {
        WorkerTravelOriginChangeSubmission submission =
                new WorkerTravelOriginChangeSubmission();
        submission.setProofDocumentId(PROOF_ID);
        submission.setAddressLine("New street");
        submission.setLocality("New locality");
        submission.setCity("New city");
        submission.setState("New state");
        submission.setPincode("654321");
        submission.setLatitude(13.0);
        submission.setLongitude(78.0);
        return submission;
    }

    private WorkerTravelOriginChangeRequest pendingRequest(
            WorkerProfile profile,
            WorkerDocument document) {
        WorkerTravelOriginChangeRequest request =
                new WorkerTravelOriginChangeRequest();
        request.setWorkerProfile(profile);
        request.setProofDocument(document);
        request.setAddressLine("New street");
        request.setLocality("New locality");
        request.setCity("New city");
        request.setState("New state");
        request.setPincode("654321");
        request.setLatitude(13.0);
        request.setLongitude(78.0);
        request.setStatus(WorkerTravelOriginRequestStatus.PENDING);
        return request;
    }
}
