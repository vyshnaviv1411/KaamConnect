package com.example.demo.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.demo.dto.WorkerBookingResponse;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.service.BookingService;
import com.example.demo.service.UserService;

@ExtendWith(MockitoExtension.class)
class WorkerBookingControllerTest {

    private static final Long USER_ID = 24L;
    private static final String EMAIL = "worker@example.test";

    @Mock
    private BookingService bookingService;
    @Mock
    private UserService userService;
    @Mock
    private Authentication authentication;

    private WorkerBookingController controller;

    @BeforeEach
    void setUp() {
        controller = new WorkerBookingController(bookingService, userService);
    }

    @Test
    void workerHistoryRouteUsesAuthenticatedWorkerAndPagination() {
        User worker = new User();
        worker.setUserId(USER_ID);
        worker.setRole(Role.WORKER);
        when(authentication.getName()).thenReturn(EMAIL);
        when(userService.getUserByEmail(EMAIL)).thenReturn(Optional.of(worker));

        Page<WorkerBookingResponse> expected =
                new PageImpl<>(List.of());
        when(bookingService.getWorkerBookings(USER_ID, 3, 10))
                .thenReturn(expected);

        var response = controller.getWorkerBookings(authentication, 3, 10);

        assertSame(expected, response.getBody());
        verify(bookingService).getWorkerBookings(USER_ID, 3, 10);
    }

    @Test
    void workerHistoryRouteIsUnderWorkerBookingApi() throws Exception {
        assertEquals("/api/worker/bookings",
                WorkerBookingController.class
                        .getAnnotation(RequestMapping.class).value()[0]);

        GetMapping mapping = WorkerBookingController.class
                .getMethod("getWorkerBookings",
                        Authentication.class, int.class, int.class)
                .getAnnotation(GetMapping.class);
        assertEquals(0, mapping.value().length);
    }
}
