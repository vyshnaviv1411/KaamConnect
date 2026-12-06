package com.example.demo.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.entity.Notification;
import com.example.demo.entity.NotificationType;
import com.example.demo.entity.User;
import com.example.demo.repository.NotificationRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.NotificationRequestedEvent;

@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {

    private static final Long USER_ID = 17L;
    private static final Long NOTIFICATION_ID = 23L;

    @Mock
    private NotificationRepository notificationRepository;
    @Mock
    private UserRepository userRepository;

    private NotificationServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new NotificationServiceImpl(
                notificationRepository, userRepository);
    }

    @Test
    void markReadCannotUpdateAnotherUsersNotification() {
        when(notificationRepository
                .findByNotificationIdAndRecipient_UserId(
                        NOTIFICATION_ID, USER_ID))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.markRead(USER_ID, NOTIFICATION_ID));

        assertEquals(404, exception.getStatusCode().value());
        verify(notificationRepository, never()).save(any());
    }

    @Test
    void markReadSetsReadStateAndTimestamp() {
        Notification notification = new Notification();
        notification.setTitle("Booking update");
        when(notificationRepository
                .findByNotificationIdAndRecipient_UserId(
                        NOTIFICATION_ID, USER_ID))
                .thenReturn(Optional.of(notification));
        when(notificationRepository.save(notification))
                .thenReturn(notification);

        var response = service.markRead(USER_ID, NOTIFICATION_ID);

        assertTrue(notification.isRead());
        assertNotNull(notification.getReadAt());
        assertTrue(response.read());
    }

    @Test
    void duplicateEventKeyDoesNotCreateAnotherNotification() {
        NotificationRequestedEvent event = new NotificationRequestedEvent(
                USER_ID,
                "Booking accepted",
                "Your booking was accepted.",
                NotificationType.BOOKING,
                "BOOKING",
                29L,
                "booking:29:accepted");
        when(notificationRepository.existsByEventKey(event.eventKey()))
                .thenReturn(true);

        service.createFromEvent(event);

        verify(userRepository, never()).findById(USER_ID);
        verify(notificationRepository, never()).save(any());
    }

    @Test
    void eventCreatesNotificationForItsExplicitRecipient() {
        User recipient = new User();
        recipient.setUserId(USER_ID);
        NotificationRequestedEvent event = new NotificationRequestedEvent(
                USER_ID,
                "Booking accepted",
                "Your booking was accepted.",
                NotificationType.BOOKING,
                "BOOKING",
                29L,
                "booking:29:accepted");
        when(notificationRepository.existsByEventKey(event.eventKey()))
                .thenReturn(false);
        when(userRepository.findById(USER_ID))
                .thenReturn(Optional.of(recipient));
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.createFromEvent(event);

        ArgumentCaptor<Notification> notificationCaptor =
                ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(notificationCaptor.capture());
        Notification saved = notificationCaptor.getValue();
        assertSame(recipient, saved.getRecipient());
        assertEquals("Booking accepted", saved.getTitle());
        assertEquals("booking:29:accepted", saved.getEventKey());
        assertFalse(saved.isRead());
    }
}
