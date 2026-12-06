package com.example.demo.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.QuotationChargeItemRequest;
import com.example.demo.dto.QuotationRequest;
import com.example.demo.dto.QuotationResponse;
import com.example.demo.entity.AccountStatus;
import com.example.demo.entity.Booking;
import com.example.demo.entity.Inspection;
import com.example.demo.entity.InspectionStatus;
import com.example.demo.entity.IdentityVerificationStatus;
import com.example.demo.entity.Quotation;
import com.example.demo.entity.QuotationStatus;
import com.example.demo.entity.Role;
import com.example.demo.entity.SkillVerificationStatus;
import com.example.demo.entity.User;
import com.example.demo.entity.WorkerProfile;
import com.example.demo.repository.CustomerProfileRepository;
import com.example.demo.repository.InspectionRepository;
import com.example.demo.repository.QuotationChargeItemRepository;
import com.example.demo.repository.QuotationMaterialBillRepository;
import com.example.demo.repository.QuotationRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WorkerProfileRepository;
import com.example.demo.service.NotificationEventPublisher;

@ExtendWith(MockitoExtension.class)
class QuotationServiceImplTest {

    private static final Long WORKER_ID = 24L;
    private static final Long WORKER_PROFILE_ID = 44L;
    private static final Long INSPECTION_ID = 31L;
    private static final Long QUOTATION_ID = 41L;

    @Mock
    private QuotationRepository quotationRepository;
    @Mock
    private InspectionRepository inspectionRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private WorkerProfileRepository workerProfileRepository;
    @Mock
    private CustomerProfileRepository customerProfileRepository;
    @Mock
    private QuotationChargeItemRepository chargeItemRepository;
    @Mock
    private QuotationMaterialBillRepository materialBillRepository;
    @Mock
    private NotificationEventPublisher notificationEvents;

    private QuotationServiceImpl service;
    private WorkerProfile worker;
    private Inspection inspection;

    @BeforeEach
    void setUp() {
        service = new QuotationServiceImpl(
                quotationRepository,
                inspectionRepository,
                userRepository,
                workerProfileRepository,
                customerProfileRepository,
                chargeItemRepository,
                materialBillRepository,
                notificationEvents);

        User user = new User();
        user.setUserId(WORKER_ID);
        user.setRole(Role.WORKER);
        user.setAccountStatus(AccountStatus.ACTIVE);

        worker = new WorkerProfile();
        worker.setWorkerProfileId(WORKER_PROFILE_ID);
        worker.setIdentityVerificationStatus(
                IdentityVerificationStatus.VERIFIED);
        worker.setSkillVerificationStatus(
                SkillVerificationStatus.VERIFIED);

        inspection = new Inspection();
        inspection.setInspectionStatus(InspectionStatus.COMPLETED);
        inspection.setBooking(new Booking());

        when(userRepository.findById(WORKER_ID))
                .thenReturn(Optional.of(user));
        when(workerProfileRepository.findByUserUserId(WORKER_ID))
                .thenReturn(Optional.of(worker));
        lenient().when(inspectionRepository
                .findByInspectionIdAndBooking_WorkerProfile_WorkerProfileId(
                        INSPECTION_ID, WORKER_PROFILE_ID))
                .thenReturn(Optional.of(inspection));
        lenient().when(quotationRepository
                .findByInspection_InspectionIdOrderByRevisionNumberDesc(
                        INSPECTION_ID))
                .thenReturn(List.of());
        lenient().when(quotationRepository.saveAndFlush(any(Quotation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        lenient().when(chargeItemRepository
                .findByQuotation_QuotationIdOrderByChargeItemIdAsc(
                        nullable(Long.class)))
                .thenReturn(List.of());
        lenient().when(materialBillRepository
                .findByQuotation_QuotationIdOrderByUploadedAtAsc(
                        nullable(Long.class)))
                .thenReturn(List.of());
    }

    @Test
    void chargeItemsDetermineBackendAdditionalAndTotalAmounts() {
        QuotationRequest request = request();
        request.setAdditionalCharges(new BigDecimal("999.99"));
        request.setChargeItems(List.of(
                charge("Connector", "25.50"),
                charge("Fasteners", "4.50")));

        QuotationResponse response =
                service.createDraftQuotation(
                        WORKER_ID, INSPECTION_ID, request);

        assertEquals(new BigDecimal("30.00"),
                response.getAdditionalCharges());
        assertEquals(new BigDecimal("330.00"),
                response.getTotalAmount());
        verify(quotationRepository)
                .saveAndFlush(any(Quotation.class));
        verify(chargeItemRepository, org.mockito.Mockito.times(2))
                .save(any());
    }

    @Test
    void invalidChargeAmountIsRejectedBeforePersistence() {
        QuotationRequest request = request();
        request.setChargeItems(List.of(
                charge("Invalid item", "-0.01")));

        assertThrows(ResponseStatusException.class,
                () -> service.createDraftQuotation(
                        WORKER_ID, INSPECTION_ID, request));

        verify(quotationRepository, never())
                .saveAndFlush(any(Quotation.class));
        verify(chargeItemRepository, never()).save(any());
    }

    @Test
    void quotationSubmissionRequiresDraftStatus() {
        Quotation quotation = new Quotation();
        quotation.setQuotationStatus(QuotationStatus.SUBMITTED);
        when(quotationRepository
                .findByQuotationIdAndInspection_Booking_WorkerProfile_WorkerProfileId(
                        QUOTATION_ID, WORKER_PROFILE_ID))
                .thenReturn(Optional.of(quotation));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.submitQuotation(WORKER_ID, QUOTATION_ID));

        assertEquals(409, exception.getStatusCode().value());
        verify(quotationRepository, never()).save(any(Quotation.class));
    }

    @Test
    void quotationHistoryRemainsReadableWhileVerificationIsPending() {
        worker.setIdentityVerificationStatus(
                IdentityVerificationStatus.PENDING);
        worker.setSkillVerificationStatus(
                SkillVerificationStatus.NOT_SUBMITTED);
        when(quotationRepository
                .findByInspection_Booking_WorkerProfile_WorkerProfileIdOrderByCreatedAtDesc(
                        WORKER_PROFILE_ID))
                .thenReturn(List.of());

        List<QuotationResponse> response =
                service.getWorkerQuotations(WORKER_ID);

        assertEquals(0, response.size());
        verify(quotationRepository)
                .findByInspection_Booking_WorkerProfile_WorkerProfileIdOrderByCreatedAtDesc(
                        WORKER_PROFILE_ID);
    }

    private QuotationRequest request() {
        QuotationRequest request = new QuotationRequest();
        request.setLabourCharges(new BigDecimal("100.00"));
        request.setMaterialCharges(new BigDecimal("200.00"));
        request.setAdditionalCharges(BigDecimal.ZERO);
        request.setWorkDescription("Replace damaged connector");
        return request;
    }

    private QuotationChargeItemRequest charge(
            String description,
            String amount) {
        QuotationChargeItemRequest request =
                new QuotationChargeItemRequest();
        request.setDescription(description);
        request.setAmount(new BigDecimal(amount));
        return request;
    }
}
