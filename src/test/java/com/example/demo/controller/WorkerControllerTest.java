package com.example.demo.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.demo.dto.WorkerAvailabilityStatusResponse;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import com.example.demo.service.WorkerService;

@ExtendWith(MockitoExtension.class)
class WorkerControllerTest {

    private static final Long USER_ID = 24L;
    private static final String EMAIL = "worker@example.test";

    @Mock
    private WorkerService workerService;
    @Mock
    private UserService userService;
    @Mock
    private Authentication authentication;

    private WorkerController controller;
    private WorkerAvailabilityStatusResponse statusResponse;

    @BeforeEach
    void setUp() {
        controller = new WorkerController(workerService, userService);
        statusResponse =
                new WorkerAvailabilityStatusResponse(31L, true, null);
    }

    @Test
    void availabilityStatusUsesAuthenticatedWorkerId() {
        User worker = new User();
        worker.setUserId(USER_ID);
        worker.setRole(Role.WORKER);
        when(authentication.getName()).thenReturn(EMAIL);
        when(userService.getUserByEmail(EMAIL)).thenReturn(Optional.of(worker));
        when(workerService.getAvailabilityStatus(USER_ID))
                .thenReturn(statusResponse);

        var response = controller.getAvailabilityStatus(authentication);

        assertSame(statusResponse, response.getBody());
        verify(workerService).getAvailabilityStatus(USER_ID);
    }

    @Test
    void availabilityOperationsRemainUnderWorkerApiPrefix() throws Exception {
        assertEquals("/api/worker",
                WorkerController.class.getAnnotation(RequestMapping.class)
                        .value()[0]);

        GetMapping mapping = WorkerController.class
                .getMethod("getWeeklySchedules", Authentication.class)
                .getAnnotation(GetMapping.class);
        assertEquals("/availability/weekly-schedules", mapping.value()[0]);
    }
}
