package com.example.demo.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.ComplaintRequest;
import com.example.demo.dto.ComplaintResponse;
import com.example.demo.dto.InspectionResponse;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.service.ComplaintService;
import com.example.demo.service.InspectionService;
import com.example.demo.service.QuotationService;
import com.example.demo.service.UserService;

@ExtendWith(MockitoExtension.class)
class WorkerLifecycleControllerTest {

    private static final Long WORKER_ID = 24L;
    private static final String WORKER_EMAIL = "worker@example.test";

    @Mock
    private InspectionService inspectionService;
    @Mock
    private QuotationService quotationService;
    @Mock
    private ComplaintService complaintService;
    @Mock
    private UserService userService;
    @Mock
    private Authentication authentication;

    private WorkerInspectionController inspectionController;
    private WorkerQuotationController quotationController;
    private WorkerComplaintController complaintController;

    @BeforeEach
    void setUp() {
        inspectionController = new WorkerInspectionController(
                inspectionService, userService);
        quotationController = new WorkerQuotationController(
                quotationService, userService);
        complaintController = new WorkerComplaintController(
                complaintService, userService);
    }

    @Test
    void inspectionHistoryRouteUsesAuthenticatedWorkerAndPagination() {
        User worker = worker();
        when(authentication.getName()).thenReturn(WORKER_EMAIL);
        when(userService.getUserByEmail(WORKER_EMAIL))
                .thenReturn(Optional.of(worker));
        Page<InspectionResponse> expected = new PageImpl<>(List.of());
        when(inspectionService.getWorkerInspectionHistory(WORKER_ID, 1, 20))
                .thenReturn(expected);

        var response = inspectionController.getMyInspections(
                authentication, 1, 20);

        assertSame(expected, response.getBody());
        verify(inspectionService)
                .getWorkerInspectionHistory(WORKER_ID, 1, 20);
        assertEquals("/api/worker/inspections",
                WorkerInspectionController.class
                        .getAnnotation(RequestMapping.class).value()[0]);
    }

    @Test
    void quotationHistoryRouteUsesAuthenticatedWorker() throws Exception {
        User worker = worker();
        when(authentication.getName()).thenReturn(WORKER_EMAIL);
        when(userService.getUserByEmail(WORKER_EMAIL))
                .thenReturn(Optional.of(worker));
        when(quotationService.getWorkerQuotations(WORKER_ID))
                .thenReturn(List.of());

        var response = quotationController.getMyQuotations(authentication);

        assertEquals(200, response.getStatusCode().value());
        verify(quotationService).getWorkerQuotations(WORKER_ID);
        GetMapping mapping = WorkerQuotationController.class
                .getMethod("getMyQuotations", Authentication.class)
                .getAnnotation(GetMapping.class);
        assertEquals("/quotations", mapping.value()[0]);
    }

    @Test
    void complaintCreationUsesWorkerReporterRoleAndExistingService() {
        User worker = worker();
        when(authentication.getName()).thenReturn(WORKER_EMAIL);
        when(userService.getUserByEmail(WORKER_EMAIL))
                .thenReturn(Optional.of(worker));
        ComplaintRequest request =
                new ComplaintRequest("Service issue", "Work was not completed");
        ComplaintResponse expected = new ComplaintResponse(
                3L, 7L, WORKER_ID, "Worker", "Customer",
                "Service issue", "Work was not completed",
                null, null, null, null, null);
        when(complaintService.createComplaint(
                WORKER_ID, 7L, request, "WORKER"))
                .thenReturn(expected);

        var response = complaintController.createComplaint(
                authentication, 7L, request);

        assertEquals(201, response.getStatusCode().value());
        assertSame(expected, response.getBody());
        verify(complaintService)
                .createComplaint(WORKER_ID, 7L, request, "WORKER");
    }

    @Test
    void complaintRoutesRejectNonWorkerRolesBeforeServiceCall() {
        User admin = new User();
        admin.setUserId(WORKER_ID);
        admin.setRole(Role.ADMIN);
        when(authentication.getName()).thenReturn(WORKER_EMAIL);
        when(userService.getUserByEmail(WORKER_EMAIL))
                .thenReturn(Optional.of(admin));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> complaintController.getMyComplaints(authentication));

        assertEquals(403, exception.getStatusCode().value());
    }

    private User worker() {
        User worker = new User();
        worker.setUserId(WORKER_ID);
        worker.setRole(Role.WORKER);
        return worker;
    }
}
