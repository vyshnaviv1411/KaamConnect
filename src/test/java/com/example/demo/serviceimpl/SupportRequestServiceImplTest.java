package com.example.demo.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.SupportRequestDecision;
import com.example.demo.dto.SupportRequestSubmission;
import com.example.demo.entity.AccountStatus;
import com.example.demo.entity.Role;
import com.example.demo.entity.SupportRequest;
import com.example.demo.entity.SupportRequestStatus;
import com.example.demo.entity.User;
import com.example.demo.repository.SupportRequestRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.NotificationEventPublisher;

@ExtendWith(MockitoExtension.class)
class SupportRequestServiceImplTest {

    private static final long CUSTOMER_ID = 5L;
    private static final long REQUEST_ID = 9L;

    @Mock
    private SupportRequestRepository supportRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private NotificationEventPublisher notificationEvents;

    private SupportRequestServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new SupportRequestServiceImpl(
                supportRepository, userRepository, notificationEvents);
    }

    @Test
    void requesterHistoryIsScopedToAuthenticatedRequester() {
        when(userRepository.findById(CUSTOMER_ID))
                .thenReturn(Optional.of(activeUser(
                        CUSTOMER_ID, Role.CUSTOMER)));
        when(supportRepository
                .findByRequester_UserIdOrderByCreatedAtDesc(CUSTOMER_ID))
                .thenReturn(java.util.List.of());

        assertEquals(0, service.getMine(CUSTOMER_ID).size());
        verify(supportRepository)
                .findByRequester_UserIdOrderByCreatedAtDesc(CUSTOMER_ID);
    }

    @Test
    void submissionRejectsUnsupportedCategory() {
        when(userRepository.findById(CUSTOMER_ID))
                .thenReturn(Optional.of(activeUser(
                        CUSTOMER_ID, Role.CUSTOMER)));

        assertThrows(ResponseStatusException.class,
                () -> service.submit(CUSTOMER_ID,
                        new SupportRequestSubmission(
                                "COMPLAINT", "Subject", "Description")));
        verify(supportRepository, never()).saveAndFlush(any());
    }

    @Test
    void adminCannotSubmitSupportRequest() {
        when(userRepository.findById(CUSTOMER_ID))
                .thenReturn(Optional.of(activeUser(
                        CUSTOMER_ID, Role.ADMIN)));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.submit(
                        CUSTOMER_ID,
                        new SupportRequestSubmission(
                                "ACCOUNT", "Subject", "Description")));

        assertEquals(403, exception.getStatusCode().value());
        verify(supportRepository, never()).saveAndFlush(any());
    }

    @Test
    void adminDecisionRequiresAdminAndAnOpenRequest() {
        User worker = activeUser(12L, Role.WORKER);
        when(userRepository.findById(12L)).thenReturn(Optional.of(worker));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.decide(
                        12L,
                        REQUEST_ID,
                        new SupportRequestDecision(
                                SupportRequestStatus.RESOLVED,
                                "Resolved")));
        assertEquals(403, exception.getStatusCode().value());
        verify(supportRepository, never()).findById(REQUEST_ID);
    }

    private User activeUser(Long userId, Role role) {
        User user = new User();
        user.setUserId(userId);
        user.setRole(role);
        user.setAccountStatus(AccountStatus.ACTIVE);
        user.setFullName("Test user");
        return user;
    }
}
