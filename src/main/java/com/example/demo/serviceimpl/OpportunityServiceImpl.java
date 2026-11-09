package com.example.demo.serviceimpl;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.*;
import com.example.demo.entity.*;
import com.example.demo.repository.*;
import com.example.demo.service.OpportunityService;

@Service
public class OpportunityServiceImpl implements OpportunityService {

    private final OpportunityRepository opportunityRepository;
    private final OpportunityInterestRepository interestRepository;
    private final CustomerProfileRepository customerProfileRepository;
    private final CustomerAddressRepository addressRepository;
    private final ServiceCategoryRepository categoryRepository;
    private final WorkerProfileRepository workerProfileRepository;
    private final WorkerServiceMappingRepository mappingRepository;
    private final UserRepository userRepository;

    public OpportunityServiceImpl(
            OpportunityRepository opportunityRepository,
            OpportunityInterestRepository interestRepository,
            CustomerProfileRepository customerProfileRepository,
            CustomerAddressRepository addressRepository,
            ServiceCategoryRepository categoryRepository,
            WorkerProfileRepository workerProfileRepository,
            WorkerServiceMappingRepository mappingRepository,
            UserRepository userRepository) {

        this.opportunityRepository = opportunityRepository;
        this.interestRepository = interestRepository;
        this.customerProfileRepository = customerProfileRepository;
        this.addressRepository = addressRepository;
        this.categoryRepository = categoryRepository;
        this.workerProfileRepository = workerProfileRepository;
        this.mappingRepository = mappingRepository;
        this.userRepository = userRepository;
    }

    // CUSTOMER VALIDATION

    private CustomerProfile getCustomer(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> notFound("Customer not found"));

        if (user.getRole() != Role.CUSTOMER
                || user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw forbidden("Active customer account required");
        }

        return customerProfileRepository.findByUserUserId(userId)
                .orElseThrow(() -> notFound("Customer profile not found"));
    }

    // WORKER VALIDATION

    private WorkerProfile getWorker(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> notFound("Worker not found"));

        if (user.getRole() != Role.WORKER
                || user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw forbidden("Active worker account required");
        }

        WorkerProfile worker = workerProfileRepository
                .findByUserUserId(userId)
                .orElseThrow(() -> notFound("Worker profile not found"));

        if (worker.getIdentityVerificationStatus()
                    != IdentityVerificationStatus.VERIFIED
                || worker.getSkillVerificationStatus()
                    != SkillVerificationStatus.VERIFIED) {
            throw forbidden("Worker verification is required");
        }

        return worker;
    }

    // CREATE OPPORTUNITY

    @Override
    @Transactional
    public OpportunityResponse createOpportunity(
            Long userId, OpportunityRequest request) {

        CustomerProfile customer = getCustomer(userId);

        CustomerAddress address = addressRepository
                .findByAddressIdAndCustomerProfileProfileId(
                        request.addressId(), customer.getProfileId())
                .orElseThrow(() -> notFound("Customer address not found"));

        ServiceCategory category = categoryRepository
                .findById(request.categoryId())
                .orElseThrow(() -> notFound("Service category not found"));

        if (!Boolean.TRUE.equals(category.getActive())) {
            throw conflict("Selected service category is inactive");
        }

        validateBudget(request);

        Opportunity opportunity = new Opportunity();

        opportunity.setCustomerProfile(customer);
        opportunity.setCustomerAddress(address);
        opportunity.setServiceCategory(category);

        opportunity.setTitle(request.title().trim());
        opportunity.setDescription(request.description().trim());

        opportunity.setMinimumBudget(request.minimumBudget());
        opportunity.setMaximumBudget(request.maximumBudget());
        opportunity.setPreferredDate(request.preferredDate());

        copyAddress(opportunity, address);

        opportunity.setStatus(OpportunityStatus.OPEN);

        return toOpportunityResponse(
                opportunityRepository.save(opportunity));
    }

    // CUSTOMER: LIST OPPORTUNITIES

    @Override
    @Transactional(readOnly = true)
    public List<OpportunityResponse> getCustomerOpportunities(Long userId) {

        CustomerProfile customer = getCustomer(userId);

        return opportunityRepository
                .findByCustomerProfile_ProfileIdOrderByCreatedAtDesc(
                        customer.getProfileId())
                .stream()
                .map(this::toOpportunityResponse)
                .toList();
    }

    // CUSTOMER: VIEW SINGLE OPPORTUNITY

    @Override
    @Transactional(readOnly = true)
    public OpportunityResponse getCustomerOpportunity(
            Long userId, Long opportunityId) {

        CustomerProfile customer = getCustomer(userId);

        Opportunity opportunity = getCustomerOwnedOpportunity(
                opportunityId, customer.getProfileId());

        return toOpportunityResponse(opportunity);
    }

    // CUSTOMER: UPDATE OPPORTUNITY

    @Override
    @Transactional
    public OpportunityResponse updateOpportunity(
            Long userId,
            Long opportunityId,
            OpportunityRequest request) {

        CustomerProfile customer = getCustomer(userId);

        Opportunity opportunity = getCustomerOwnedOpportunity(
                opportunityId, customer.getProfileId());

        if (opportunity.getStatus() != OpportunityStatus.OPEN) {
            throw conflict("Only open opportunities can be updated");
        }

        CustomerAddress address = addressRepository
                .findByAddressIdAndCustomerProfileProfileId(
                        request.addressId(), customer.getProfileId())
                .orElseThrow(() -> notFound("Customer address not found"));

        ServiceCategory category = categoryRepository
                .findById(request.categoryId())
                .orElseThrow(() -> notFound("Service category not found"));

        if (!Boolean.TRUE.equals(category.getActive())) {
            throw conflict("Selected service category is inactive");
        }

        validateBudget(request);

        opportunity.setTitle(request.title().trim());
        opportunity.setDescription(request.description().trim());
        opportunity.setServiceCategory(category);
        opportunity.setCustomerAddress(address);

        opportunity.setMinimumBudget(request.minimumBudget());
        opportunity.setMaximumBudget(request.maximumBudget());
        opportunity.setPreferredDate(request.preferredDate());

        copyAddress(opportunity, address);

        return toOpportunityResponse(
                opportunityRepository.save(opportunity));
    }

    // CUSTOMER: CLOSE OPPORTUNITY

    @Override
    @Transactional
    public OpportunityResponse closeOpportunity(
            Long userId, Long opportunityId) {

        CustomerProfile customer = getCustomer(userId);

        Opportunity opportunity = getCustomerOwnedOpportunity(
                opportunityId, customer.getProfileId());

        if (opportunity.getStatus() != OpportunityStatus.OPEN) {
            throw conflict("Only open opportunities can be closed");
        }

        opportunity.setStatus(OpportunityStatus.CLOSED);

        return toOpportunityResponse(
                opportunityRepository.save(opportunity));
    }

    // WORKER: LOCAL OPPORTUNITY FEED

    @Override
    @Transactional(readOnly = true)
    public List<OpportunityResponse> getWorkerOpportunityFeed(Long userId) {

        WorkerProfile worker = getWorker(userId);

        if (worker.getCity() == null || worker.getCity().isBlank()) {
            throw conflict("Please update your worker profile city");
        }

        List<Long> categoryIds = mappingRepository
                .findActiveCategoryIdsByWorkerId(
                        worker.getWorkerProfileId());

        if (categoryIds.isEmpty()) {
            return List.of();
        }

        return opportunityRepository
                .findByStatusAndCityIgnoreCaseAndServiceCategory_CategoryIdInOrderByCreatedAtDesc(
                        OpportunityStatus.OPEN,
                        worker.getCity(),
                        categoryIds)
                .stream()
                .map(this::toOpportunityResponse)
                .toList();
    }

    // WORKER: VIEW OPPORTUNITY DETAILS

    @Override
    @Transactional(readOnly = true)
    public OpportunityResponse getWorkerOpportunity(
            Long userId, Long opportunityId) {

        WorkerProfile worker = getWorker(userId);

        Opportunity opportunity = getWorkerEligibleOpportunity(
                worker, opportunityId);

        return toOpportunityResponse(opportunity);
    }

    // WORKER: EXPRESS INTEREST

    @Override
    @Transactional
    public OpportunityInterestResponse expressInterest(
            Long userId,
            Long opportunityId,
            OpportunityInterestRequest request) {

        WorkerProfile worker = getWorker(userId);

        Opportunity opportunity = getWorkerEligibleOpportunity(
                worker, opportunityId);

        if (opportunity.getStatus() != OpportunityStatus.OPEN) {
            throw conflict("This opportunity is no longer open");
        }

        if (interestRepository
                .findByOpportunity_OpportunityIdAndWorkerProfile_WorkerProfileId(
                        opportunityId, worker.getWorkerProfileId())
                .isPresent()) {
            throw conflict("You have already expressed interest");
        }

        OpportunityInterest interest = new OpportunityInterest();

        interest.setOpportunity(opportunity);
        interest.setWorkerProfile(worker);
        interest.setMessage(
                request == null || request.message() == null
                        ? null : request.message().trim());

        interest.setStatus(OpportunityInterestStatus.PENDING);

        return toInterestResponse(
                interestRepository.save(interest));
    }

    // WORKER: VIEW OWN INTERESTS

    @Override
    @Transactional(readOnly = true)
    public List<OpportunityInterestResponse> getWorkerInterests(Long userId) {

        WorkerProfile worker = getWorker(userId);

        return interestRepository
                .findByWorkerProfile_WorkerProfileIdOrderByCreatedAtDesc(
                        worker.getWorkerProfileId())
                .stream()
                .map(this::toInterestResponse)
                .toList();
    }

    // OWNERSHIP CHECK

    private Opportunity getCustomerOwnedOpportunity(
            Long opportunityId, Long profileId) {

        return opportunityRepository
                .findByOpportunityIdAndCustomerProfile_ProfileId(
                        opportunityId, profileId)
                .orElseThrow(() -> notFound("Opportunity not found"));
    }

    // WORKER ELIGIBILITY CHECK

    private Opportunity getWorkerEligibleOpportunity(
            WorkerProfile worker, Long opportunityId) {

        Opportunity opportunity = opportunityRepository
                .findById(opportunityId)
                .orElseThrow(() -> notFound("Opportunity not found"));

        if (!OpportunityStatus.OPEN.equals(opportunity.getStatus())
                || worker.getCity() == null
                || !worker.getCity().equalsIgnoreCase(
                        opportunity.getCity())) {
            throw notFound("Opportunity not found");
        }

        List<Long> categoryIds = mappingRepository
                .findActiveCategoryIdsByWorkerId(
                        worker.getWorkerProfileId());

        if (!categoryIds.contains(
                opportunity.getServiceCategory().getCategoryId())) {
            throw notFound("Opportunity not found");
        }

        return opportunity;
    }

    // ADDRESS SNAPSHOT

    private void copyAddress(
            Opportunity opportunity, CustomerAddress address) {

        opportunity.setAddressLine(address.getAddressLine());
        opportunity.setLandmark(address.getLandmark());
        opportunity.setLocality(address.getLocality());
        opportunity.setCity(address.getCity());
        opportunity.setState(address.getState());
        opportunity.setPincode(address.getPincode());
        opportunity.setLatitude(address.getLatitude());
        opportunity.setLongitude(address.getLongitude());
    }

    // BUDGET VALIDATION

    private void validateBudget(OpportunityRequest request) {

        if (request.minimumBudget() != null
                && request.maximumBudget() != null
                && request.minimumBudget()
                        .compareTo(request.maximumBudget()) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Minimum budget cannot exceed maximum budget");
        }
    }

    // RESPONSE MAPPING

    private OpportunityResponse toOpportunityResponse(
            Opportunity opportunity) {

        return new OpportunityResponse(
                opportunity.getOpportunityId(),
                opportunity.getCustomerProfile().getProfileId(),
                opportunity.getServiceCategory().getCategoryId(),
                opportunity.getServiceCategory().getCategoryName(),
                opportunity.getCustomerAddress().getAddressId(),
                opportunity.getTitle(),
                opportunity.getDescription(),
                opportunity.getMinimumBudget(),
                opportunity.getMaximumBudget(),
                opportunity.getPreferredDate(),
                opportunity.getAddressLine(),
                opportunity.getLandmark(),
                opportunity.getLocality(),
                opportunity.getCity(),
                opportunity.getState(),
                opportunity.getPincode(),
                opportunity.getLatitude(),
                opportunity.getLongitude(),
                opportunity.getStatus(),
                interestRepository.countByOpportunity_OpportunityId(
                        opportunity.getOpportunityId()),
                opportunity.getCreatedAt()
        );
    }

    private OpportunityInterestResponse toInterestResponse(
            OpportunityInterest interest) {

        WorkerProfile worker = interest.getWorkerProfile();

        return new OpportunityInterestResponse(
                interest.getInterestId(),
                interest.getOpportunity().getOpportunityId(),
                interest.getOpportunity().getTitle(),
                worker.getWorkerProfileId(),
                "Worker #" + worker.getWorkerProfileId(),
                worker.getProfession(),
                interest.getMessage(),
                interest.getStatus(),
                interest.getCreatedAt()
        );
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(
                HttpStatus.NOT_FOUND, message);
    }

    private ResponseStatusException forbidden(String message) {
        return new ResponseStatusException(
                HttpStatus.FORBIDDEN, message);
    }

    private ResponseStatusException conflict(String message) {
        return new ResponseStatusException(
                HttpStatus.CONFLICT, message);
    }
    
 // CUSTOMER: VIEW INTERESTED WORKERS

    @Override
    @Transactional(readOnly = true)
    public List<OpportunityInterestResponse> getCustomerOpportunityInterests(
            Long userId,
            Long opportunityId) {

        CustomerProfile customer = getCustomer(userId);

        Opportunity opportunity = getCustomerOwnedOpportunity(
                opportunityId,
                customer.getProfileId());

        return interestRepository
                .findByOpportunity_OpportunityIdOrderByCreatedAtDesc(
                        opportunity.getOpportunityId())
                .stream()
                .map(this::toInterestResponse)
                .toList();
    }


    // CUSTOMER: ACCEPT WORKER INTEREST

    @Override
    @Transactional
    public OpportunityInterestResponse acceptOpportunityInterest(
            Long userId,
            Long opportunityId,
            Long interestId) {

        CustomerProfile customer = getCustomer(userId);

        Opportunity opportunity = getCustomerOwnedOpportunity(
                opportunityId,
                customer.getProfileId());

        if (opportunity.getStatus() != OpportunityStatus.OPEN) {
            throw conflict("This opportunity is no longer open");
        }

        OpportunityInterest interest = interestRepository
                .findById(interestId)
                .orElseThrow(() -> notFound("Interest not found"));

        if (!interest.getOpportunity().getOpportunityId()
                .equals(opportunityId)) {
            throw notFound("Interest not found for this opportunity");
        }

        if (interest.getStatus() != OpportunityInterestStatus.PENDING) {
            throw conflict("This interest has already been processed");
        }

        WorkerProfile selectedWorker = interest.getWorkerProfile();

        int updated = opportunityRepository.assignWorkerIfOpen(
                opportunityId,
                customer.getProfileId(),
                selectedWorker);

        if (updated == 0) {
            throw conflict("Another worker has already been selected");
        }

        interest.setStatus(OpportunityInterestStatus.ACCEPTED);

        interestRepository.save(interest);

        // Reject all remaining pending interests.
        List<OpportunityInterest> remainingInterests =
                interestRepository
                        .findByOpportunity_OpportunityIdAndStatusOrderByCreatedAtDesc(
                                opportunityId,
                                OpportunityInterestStatus.PENDING);

        for (OpportunityInterest other : remainingInterests) {
            if (!other.getInterestId().equals(interestId)) {
                other.setStatus(OpportunityInterestStatus.REJECTED);
            }
        }

        interestRepository.saveAll(remainingInterests);

        return toInterestResponse(interest);
    }


    // CUSTOMER: REJECT WORKER INTEREST

    @Override
    @Transactional
    public OpportunityInterestResponse rejectOpportunityInterest(
            Long userId,
            Long opportunityId,
            Long interestId) {

        CustomerProfile customer = getCustomer(userId);

        Opportunity opportunity = getCustomerOwnedOpportunity(
                opportunityId,
                customer.getProfileId());

        OpportunityInterest interest = interestRepository
                .findById(interestId)
                .orElseThrow(() -> notFound("Interest not found"));

        if (!interest.getOpportunity().getOpportunityId()
                .equals(opportunityId)) {
            throw notFound("Interest not found for this opportunity");
        }

        if (opportunity.getStatus() != OpportunityStatus.OPEN) {
            throw conflict("Only open opportunities can process rejections");
        }

        if (interest.getStatus() != OpportunityInterestStatus.PENDING) {
            throw conflict("This interest has already been processed");
        }

        interest.setStatus(OpportunityInterestStatus.REJECTED);

        return toInterestResponse(
                interestRepository.save(interest));
    }
}