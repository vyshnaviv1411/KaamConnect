package com.example.demo.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.OpportunityInterestRequest;
import com.example.demo.entity.AccountStatus;
import com.example.demo.entity.IdentityVerificationStatus;
import com.example.demo.entity.Opportunity;
import com.example.demo.entity.OpportunityInterest;
import com.example.demo.entity.OpportunityStatus;
import com.example.demo.entity.Role;
import com.example.demo.entity.ServiceCategory;
import com.example.demo.entity.SkillVerificationStatus;
import com.example.demo.entity.User;
import com.example.demo.entity.WorkerProfile;
import com.example.demo.repository.CustomerAddressRepository;
import com.example.demo.repository.CustomerProfileRepository;
import com.example.demo.repository.OpportunityInterestRepository;
import com.example.demo.repository.OpportunityRepository;
import com.example.demo.repository.ServiceCategoryRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WorkerProfileRepository;
import com.example.demo.repository.WorkerServiceMappingRepository;
import com.example.demo.service.OpportunityExpiryService;
import com.example.demo.service.NotificationEventPublisher;

@ExtendWith(MockitoExtension.class)
class OpportunityServiceImplTest {

    private static final Long WORKER_ID = 24L;
    private static final Long WORKER_PROFILE_ID = 44L;
    private static final Long OPPORTUNITY_ID = 61L;
    private static final Long CATEGORY_ID = 71L;

    @Mock
    private OpportunityRepository opportunityRepository;
    @Mock
    private OpportunityInterestRepository interestRepository;
    @Mock
    private CustomerProfileRepository customerProfileRepository;
    @Mock
    private CustomerAddressRepository addressRepository;
    @Mock
    private ServiceCategoryRepository categoryRepository;
    @Mock
    private WorkerProfileRepository workerProfileRepository;
    @Mock
    private WorkerServiceMappingRepository mappingRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private OpportunityExpiryService opportunityExpiryService;
    @Mock
    private NotificationEventPublisher notificationEvents;

    private OpportunityServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new OpportunityServiceImpl(
                opportunityRepository,
                interestRepository,
                customerProfileRepository,
                addressRepository,
                categoryRepository,
                workerProfileRepository,
                mappingRepository,
                userRepository,
                opportunityExpiryService,
                notificationEvents);

        User user = new User();
        user.setUserId(WORKER_ID);
        user.setRole(Role.WORKER);
        user.setAccountStatus(AccountStatus.ACTIVE);

        WorkerProfile worker = new WorkerProfile();
        worker.setWorkerProfileId(WORKER_PROFILE_ID);
        worker.setCity("Mysuru");
        worker.setIdentityVerificationStatus(
                IdentityVerificationStatus.VERIFIED);
        worker.setSkillVerificationStatus(
                SkillVerificationStatus.VERIFIED);

        ServiceCategory category = new ServiceCategory();
        category.setCategoryId(CATEGORY_ID);

        Opportunity opportunity = new Opportunity();
        opportunity.setStatus(OpportunityStatus.OPEN);
        opportunity.setCity("Mysuru");
        opportunity.setServiceCategory(category);

        when(userRepository.findById(WORKER_ID))
                .thenReturn(Optional.of(user));
        when(workerProfileRepository.findByUserUserId(WORKER_ID))
                .thenReturn(Optional.of(worker));
        when(opportunityRepository.findById(OPPORTUNITY_ID))
                .thenReturn(Optional.of(opportunity));
        when(mappingRepository.findActiveCategoryIdsByWorkerId(
                WORKER_PROFILE_ID))
                .thenReturn(List.of(CATEGORY_ID));
    }

    @Test
    void workerCannotSubmitDuplicateInterest() {
        when(interestRepository
                .findByOpportunity_OpportunityIdAndWorkerProfile_WorkerProfileId(
                        OPPORTUNITY_ID, WORKER_PROFILE_ID))
                .thenReturn(Optional.of(new OpportunityInterest()));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.expressInterest(
                        WORKER_ID,
                        OPPORTUNITY_ID,
                        new OpportunityInterestRequest("Available tomorrow")));

        assertEquals(409, exception.getStatusCode().value());
        verify(interestRepository, never()).save(any(OpportunityInterest.class));
    }
}
