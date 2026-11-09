
package com.example.demo.serviceimpl;
import java.math.BigDecimal;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.InspectionFeeConfigurationRequest;
import com.example.demo.dto.InspectionFeeConfigurationResponse;
import com.example.demo.entity.InspectionFeeConfiguration;
import com.example.demo.repository.InspectionFeeConfigurationRepository;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.AdminProfileResponse;
import com.example.demo.dto.AdminProfileUpdateRequest;
import com.example.demo.dto.AdminCustomerPageResponse;
import com.example.demo.dto.AdminCustomerResponse;
import com.example.demo.dto.AdminDashboardResponse;

import com.example.demo.entity.User;
import com.example.demo.entity.Role;
import com.example.demo.entity.AccountStatus;

import com.example.demo.repository.UserRepository;
import com.example.demo.service.AdminService;
import com.example.demo.exception.ResourceNotFoundException;

import com.example.demo.repository.AdminAccountActionRepository;
import com.example.demo.entity.AdminAccountAction;
import com.example.demo.dto.AdminCustomerStatusRequest;
import com.example.demo.dto.AdminAccountActionResponse;
import com.example.demo.dto.AdminWorkerAccountStatusResponse;
import com.example.demo.dto.AdminWorkerAccountActionResponse;
@Service
@Transactional
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final AdminAccountActionRepository actionRepository;
    private final InspectionFeeConfigurationRepository inspectionFeeConfigurationRepository;
    public AdminServiceImpl(
            UserRepository userRepository,
            AdminAccountActionRepository actionRepository,
            InspectionFeeConfigurationRepository inspectionFeeConfigurationRepository) {

        this.userRepository = userRepository;
        this.actionRepository = actionRepository;
        this.inspectionFeeConfigurationRepository =
                inspectionFeeConfigurationRepository;
    }
    // Get authenticated admin
    private User getAdminByEmail(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Admin account not found"
                        ));

        if (user.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException(
                    "Access denied. Admin account required."
            );
        }

        return user;
    }

    // Convert User entity into admin profile response
    private AdminProfileResponse convertToResponse(User user) {

        return new AdminProfileResponse(
                user.getUserId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole(),
                user.getAccountStatus(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    // 1. Get admin profile
    @Override
    @Transactional(readOnly = true)
    public AdminProfileResponse getMyProfile(String email) {

        User admin = getAdminByEmail(email);

        return convertToResponse(admin);
    }

    // 2. Update admin profile
    @Override
    public AdminProfileResponse updateMyProfile(
            String email,
            AdminProfileUpdateRequest request) {

        User admin = getAdminByEmail(email);

        userRepository.findByPhone(request.getPhone())
                .ifPresent(existingUser -> {

                    if (!existingUser.getUserId()
                            .equals(admin.getUserId())) {

                        throw new IllegalArgumentException(
                                "Phone number is already registered"
                        );
                    }
                });

        admin.setFullName(request.getFullName().trim());
        admin.setPhone(request.getPhone().trim());

        User updatedAdmin = userRepository.save(admin);

        return convertToResponse(updatedAdmin);
    }

    // 3. Get admin dashboard statistics
    @Override
    @Transactional(readOnly = true)
    public AdminDashboardResponse getDashboardStatistics() {

        long totalUsers = userRepository.count();

        long totalCustomers =
                userRepository.countByRole(Role.CUSTOMER);

        long totalWorkers =
                userRepository.countByRole(Role.WORKER);

        long totalAdmins =
                userRepository.countByRole(Role.ADMIN);

        long activeAccounts =
                userRepository.countByAccountStatus(
                        AccountStatus.ACTIVE
                );

        long inactiveAccounts =
                userRepository.countByAccountStatus(
                        AccountStatus.INACTIVE
                );

        long blockedAccounts =
                userRepository.countByAccountStatus(
                        AccountStatus.BLOCKED
                );

        return new AdminDashboardResponse(
                totalUsers,
                totalCustomers,
                totalWorkers,
                totalAdmins,
                activeAccounts,
                inactiveAccounts,
                blockedAccounts
        );
    }

    // Convert User entity into customer response
    private AdminCustomerResponse convertToCustomerResponse(User user) {

        return new AdminCustomerResponse(
                user.getUserId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getAccountStatus(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    // 4. Get customers with search, filtering, pagination and sorting
    @Override
    @Transactional(readOnly = true)
    public AdminCustomerPageResponse getCustomers(
            String keyword,
            AccountStatus status,
            int page,
            int size,
            String sortBy,
            String direction) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative"
            );
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }

        Set<String> allowedSortFields = Set.of(
                "userId",
                "fullName",
                "email",
                "createdAt",
                "accountStatus"
        );

        if (sortBy == null || !allowedSortFields.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sort field"
            );
        }

        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (Exception ex) {
            throw new IllegalArgumentException(
                    "Direction must be ASC or DESC"
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );

        String searchKeyword =
                (keyword == null || keyword.isBlank())
                        ? null
                        : keyword.trim();

        Page<User> customerPage = userRepository.searchUsers(
                Role.CUSTOMER,
                status,
                searchKeyword,
                pageable
        );

        List<AdminCustomerResponse> customers =
                customerPage.getContent()
                        .stream()
                        .map(this::convertToCustomerResponse)
                        .toList();

        return new AdminCustomerPageResponse(
                customers,
                customerPage.getNumber(),
                customerPage.getSize(),
                customerPage.getTotalElements(),
                customerPage.getTotalPages(),
                customerPage.isFirst(),
                customerPage.isLast()
        );
    }

    // 5. Get individual customer details
    @Override
    @Transactional(readOnly = true)
    public AdminCustomerResponse getCustomerById(Long customerId) {

        if (customerId == null || customerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer ID"
            );
        }

        User customer = userRepository
                .findByUserIdAndRole(customerId, Role.CUSTOMER)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Customer not found with ID: "
                                        + customerId
                        )
                );

        return convertToCustomerResponse(customer);
    }
    
    private AdminCustomerResponse changeCustomerStatus(
            String adminEmail,
            Long customerId,
            AdminCustomerStatusRequest request,
            AccountStatus targetStatus) {

        User admin = getAdminByEmail(adminEmail);

        if (customerId == null || customerId <= 0) {
            throw new IllegalArgumentException("Invalid customer ID");
        }

        if (request == null || request.getReason() == null
                || request.getReason().trim().length() < 5
                || request.getReason().trim().length() > 500) {
            throw new IllegalArgumentException(
                    "Reason must be between 5 and 500 characters");
        }

        User customer = userRepository
                .findByUserIdAndRole(customerId, Role.CUSTOMER)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with ID: " + customerId));

        AccountStatus currentStatus = customer.getAccountStatus();

        if (currentStatus == targetStatus) {
            throw new IllegalArgumentException(
                    "Customer already has status " + targetStatus);
        }

        boolean validTransition =
                (targetStatus == AccountStatus.ACTIVE
                        && (currentStatus == AccountStatus.INACTIVE
                        || currentStatus == AccountStatus.BLOCKED))
                || (targetStatus == AccountStatus.INACTIVE
                        && currentStatus == AccountStatus.ACTIVE)
                || (targetStatus == AccountStatus.BLOCKED
                        && (currentStatus == AccountStatus.ACTIVE
                        || currentStatus == AccountStatus.INACTIVE));

        if (!validTransition) {
            throw new IllegalArgumentException(
                    "Invalid account status transition from "
                            + currentStatus + " to " + targetStatus);
        }

        AdminAccountAction action = new AdminAccountAction();
        action.setCustomer(customer);
        action.setAdmin(admin);
        action.setPreviousStatus(currentStatus.name());
        action.setNewStatus(targetStatus.name());
        action.setReason(request.getReason().trim());

        customer.setAccountStatus(targetStatus);

        userRepository.save(customer);
        actionRepository.save(action);

        return convertToCustomerResponse(customer);
    }
    
    @Override
    public AdminCustomerResponse activateCustomer(
            String adminEmail,
            Long customerId,
            AdminCustomerStatusRequest request) {

        return changeCustomerStatus(
                adminEmail,
                customerId,
                request,
                AccountStatus.ACTIVE
        );
    }
    
    @Override
    public AdminCustomerResponse deactivateCustomer(
            String adminEmail,
            Long customerId,
            AdminCustomerStatusRequest request) {

        return changeCustomerStatus(
                adminEmail,
                customerId,
                request,
                AccountStatus.INACTIVE
        );
    }
    
    @Override
    public AdminCustomerResponse blockCustomer(
            String adminEmail,
            Long customerId,
            AdminCustomerStatusRequest request) {

        return changeCustomerStatus(
                adminEmail,
                customerId,
                request,
                AccountStatus.BLOCKED
        );
    }
    
    @Override
    public AdminCustomerResponse unblockCustomer(
            String adminEmail,
            Long customerId,
            AdminCustomerStatusRequest request) {

        return changeCustomerStatus(
                adminEmail,
                customerId,
                request,
                AccountStatus.ACTIVE
        );
    }
    
    private AdminAccountActionResponse convertToActionResponse(
            AdminAccountAction action) {

        return new AdminAccountActionResponse(
                action.getActionId(),
                action.getCustomer().getUserId(),
                action.getCustomer().getFullName(),
                action.getAdmin().getUserId(),
                action.getAdmin().getFullName(),
                action.getAdmin().getEmail(),
                action.getPreviousStatus(),
                action.getNewStatus(),
                action.getReason(),
                action.getActionAt()
        );
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<AdminAccountActionResponse> getCustomerAccountHistory(
            Long customerId) {

        if (customerId == null || customerId <= 0) {
            throw new IllegalArgumentException("Invalid customer ID");
        }

        userRepository.findByUserIdAndRole(customerId, Role.CUSTOMER)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with ID: " + customerId));

        return actionRepository
                .findByCustomer_UserIdOrderByActionAtDesc(customerId)
                .stream()
                .map(this::convertToActionResponse)
                .toList();
    }
    

    // Convert worker User entity into account status response
    private AdminWorkerAccountStatusResponse convertToWorkerAccountResponse(
            User worker) {

        return new AdminWorkerAccountStatusResponse(
                worker.getUserId(),
                worker.getFullName(),
                worker.getEmail(),
                worker.getPhone(),
                worker.getAccountStatus(),
                worker.getUpdatedAt()
        );
    }

    // Common worker account status management logic
    private AdminWorkerAccountStatusResponse changeWorkerStatus(
            String adminEmail,
            Long workerId,
            AdminCustomerStatusRequest request,
            AccountStatus targetStatus) {

        User admin = getAdminByEmail(adminEmail);

        if (workerId == null || workerId <= 0) {
            throw new IllegalArgumentException("Invalid worker ID");
        }

        if (request == null || request.getReason() == null
                || request.getReason().trim().length() < 5
                || request.getReason().trim().length() > 500) {

            throw new IllegalArgumentException(
                    "Reason must be between 5 and 500 characters");
        }

        User worker = userRepository
                .findByUserIdAndRole(workerId, Role.WORKER)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Worker not found with ID: " + workerId));

        AccountStatus currentStatus = worker.getAccountStatus();

        if (currentStatus == targetStatus) {
            throw new IllegalArgumentException(
                    "Worker already has status " + targetStatus);
        }

        boolean validTransition =
                (targetStatus == AccountStatus.ACTIVE
                        && (currentStatus == AccountStatus.INACTIVE
                        || currentStatus == AccountStatus.BLOCKED))

                || (targetStatus == AccountStatus.INACTIVE
                        && currentStatus == AccountStatus.ACTIVE)

                || (targetStatus == AccountStatus.BLOCKED
                        && (currentStatus == AccountStatus.ACTIVE
                        || currentStatus == AccountStatus.INACTIVE));

        if (!validTransition) {
            throw new IllegalArgumentException(
                    "Invalid worker account status transition from "
                            + currentStatus + " to " + targetStatus);
        }

        AdminAccountAction action = new AdminAccountAction();

        // This is a worker action, so do not set customer.
        action.setWorker(worker);
        action.setAdmin(admin);
        action.setPreviousStatus(currentStatus.name());
        action.setNewStatus(targetStatus.name());
        action.setReason(request.getReason().trim());

        worker.setAccountStatus(targetStatus);

        userRepository.save(worker);
        actionRepository.save(action);

        return convertToWorkerAccountResponse(worker);
    }

    @Override
    public AdminWorkerAccountStatusResponse activateWorker(
            String adminEmail,
            Long workerId,
            AdminCustomerStatusRequest request) {

        return changeWorkerStatus(
                adminEmail, workerId, request, AccountStatus.ACTIVE);
    }

    @Override
    public AdminWorkerAccountStatusResponse deactivateWorker(
            String adminEmail,
            Long workerId,
            AdminCustomerStatusRequest request) {

        return changeWorkerStatus(
                adminEmail, workerId, request, AccountStatus.INACTIVE);
    }

    @Override
    public AdminWorkerAccountStatusResponse blockWorker(
            String adminEmail,
            Long workerId,
            AdminCustomerStatusRequest request) {

        return changeWorkerStatus(
                adminEmail, workerId, request, AccountStatus.BLOCKED);
    }

    @Override
    public AdminWorkerAccountStatusResponse unblockWorker(
            String adminEmail,
            Long workerId,
            AdminCustomerStatusRequest request) {

        return changeWorkerStatus(
                adminEmail, workerId, request, AccountStatus.ACTIVE);
    }

    // Convert worker account action into history response
    private AdminWorkerAccountActionResponse convertToWorkerActionResponse(
            AdminAccountAction action) {

        return new AdminWorkerAccountActionResponse(
                action.getActionId(),
                action.getWorker().getUserId(),
                action.getWorker().getFullName(),
                action.getAdmin().getUserId(),
                action.getAdmin().getFullName(),
                action.getAdmin().getEmail(),
                action.getPreviousStatus(),
                action.getNewStatus(),
                action.getReason(),
                action.getActionAt()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminWorkerAccountActionResponse> getWorkerAccountHistory(
            Long workerId) {

        if (workerId == null || workerId <= 0) {
            throw new IllegalArgumentException("Invalid worker ID");
        }

        userRepository.findByUserIdAndRole(workerId, Role.WORKER)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Worker not found with ID: " + workerId));

        return actionRepository
                .findByWorker_UserIdOrderByActionAtDesc(workerId)
                .stream()
                .map(this::convertToWorkerActionResponse)
                .toList();
    }
    
 // ==========================================
 // PHASE 9 - INSPECTION FEE CONFIGURATION
 // ==========================================

 private static final String DEFAULT_CONFIGURATION_KEY = "DEFAULT";

 private void validateInspectionFeeRequest(
         InspectionFeeConfigurationRequest request) {

     if (request == null) {
         throw new IllegalArgumentException(
                 "Inspection fee configuration request cannot be empty");
     }

     BigDecimal baseFee = request.getBaseInspectionFee();
     BigDecimal travelCharge = request.getTravelChargePerKm();
     BigDecimal minimumFee = request.getMinimumInspectionFee();
     BigDecimal maximumFee = request.getMaximumInspectionFee();

     if (baseFee == null || travelCharge == null
             || minimumFee == null || maximumFee == null) {

         throw new IllegalArgumentException(
                 "All inspection fee amounts are required");
     }

     if (baseFee.compareTo(BigDecimal.ZERO) < 0
             || travelCharge.compareTo(BigDecimal.ZERO) < 0
             || minimumFee.compareTo(BigDecimal.ZERO) < 0
             || maximumFee.compareTo(BigDecimal.ZERO) < 0) {

         throw new IllegalArgumentException(
                 "Inspection fee amounts cannot be negative");
     }

     if (minimumFee.compareTo(maximumFee) > 0) {
         throw new IllegalArgumentException(
                 "Minimum inspection fee cannot exceed maximum inspection fee");
     }
 }

 private InspectionFeeConfigurationResponse
 convertToInspectionFeeResponse(
         InspectionFeeConfiguration configuration) {

     InspectionFeeConfigurationResponse response =
             new InspectionFeeConfigurationResponse();

     response.setConfigurationId(configuration.getConfigurationId());
     response.setBaseInspectionFee(configuration.getBaseInspectionFee());
     response.setTravelChargePerKm(configuration.getTravelChargePerKm());
     response.setMinimumInspectionFee(configuration.getMinimumInspectionFee());
     response.setMaximumInspectionFee(configuration.getMaximumInspectionFee());
     response.setCurrencyCode(configuration.getCurrencyCode());
     response.setActive(configuration.getActive());
     response.setCreatedAt(configuration.getCreatedAt());
     response.setUpdatedAt(configuration.getUpdatedAt());

     return response;
 }

 // 1. Get global inspection fee configuration
 @Override
 @Transactional(readOnly = true)
 public InspectionFeeConfigurationResponse getInspectionFeeConfiguration() {

     InspectionFeeConfiguration configuration =
             inspectionFeeConfigurationRepository
                     .findByConfigurationKey(DEFAULT_CONFIGURATION_KEY)
                     .orElseThrow(() -> new ResponseStatusException(
                             HttpStatus.NOT_FOUND,
                             "Default inspection fee configuration not found"));

     return convertToInspectionFeeResponse(configuration);
 }

 // 2. Create global inspection fee configuration
 @Override
 public InspectionFeeConfigurationResponse createInspectionFeeConfiguration(
         InspectionFeeConfigurationRequest request) {

     validateInspectionFeeRequest(request);

     boolean alreadyExists =
             inspectionFeeConfigurationRepository
                     .findByConfigurationKey(DEFAULT_CONFIGURATION_KEY)
                     .isPresent();

     if (alreadyExists) {
         throw new ResponseStatusException(
                 HttpStatus.CONFLICT,
                 "Default inspection fee configuration already exists. Use PUT to update it.");
     }

     InspectionFeeConfiguration configuration =
             new InspectionFeeConfiguration();

     configuration.setConfigurationKey(DEFAULT_CONFIGURATION_KEY);
     configuration.setBaseInspectionFee(request.getBaseInspectionFee());
     configuration.setTravelChargePerKm(request.getTravelChargePerKm());
     configuration.setMinimumInspectionFee(request.getMinimumInspectionFee());
     configuration.setMaximumInspectionFee(request.getMaximumInspectionFee());
     configuration.setCurrencyCode("INR");
     configuration.setActive(true);

     InspectionFeeConfiguration savedConfiguration =
             inspectionFeeConfigurationRepository.save(configuration);

     return convertToInspectionFeeResponse(savedConfiguration);
 }

 // 3. Update global inspection fee configuration
 @Override
 public InspectionFeeConfigurationResponse updateInspectionFeeConfiguration(
         InspectionFeeConfigurationRequest request) {

     validateInspectionFeeRequest(request);

     InspectionFeeConfiguration configuration =
             inspectionFeeConfigurationRepository
                     .findByConfigurationKey(DEFAULT_CONFIGURATION_KEY)
                     .orElseThrow(() -> new ResponseStatusException(
                             HttpStatus.NOT_FOUND,
                             "Default inspection fee configuration not found. Create it first."));

     configuration.setBaseInspectionFee(request.getBaseInspectionFee());
     configuration.setTravelChargePerKm(request.getTravelChargePerKm());
     configuration.setMinimumInspectionFee(request.getMinimumInspectionFee());
     configuration.setMaximumInspectionFee(request.getMaximumInspectionFee());

     InspectionFeeConfiguration updatedConfiguration =
             inspectionFeeConfigurationRepository.save(configuration);

     return convertToInspectionFeeResponse(updatedConfiguration);
 }

}
