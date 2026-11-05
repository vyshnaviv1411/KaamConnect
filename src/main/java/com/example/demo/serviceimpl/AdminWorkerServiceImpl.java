package com.example.demo.serviceimpl;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.AdminWorkerPageResponse;
import com.example.demo.dto.AdminWorkerResponse;
import com.example.demo.entity.AccountStatus;
import com.example.demo.entity.IdentityVerificationStatus;
import com.example.demo.entity.Role;
import com.example.demo.entity.SkillVerificationStatus;
import com.example.demo.entity.User;
import com.example.demo.entity.WorkerProfile;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WorkerProfileRepository;
import com.example.demo.service.AdminWorkerService;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.AdminWorkerDetailsResponse;
import com.example.demo.dto.AdminWorkerSkillResponse;
import com.example.demo.dto.AdminWorkerQualificationResponse;
import com.example.demo.dto.AdminWorkerPortfolioResponse;

import com.example.demo.entity.WorkerSkill;
import com.example.demo.entity.WorkerQualification;
import com.example.demo.entity.WorkerPortfolio;

import com.example.demo.repository.WorkerSkillRepository;
import com.example.demo.repository.WorkerQualificationRepository;
import com.example.demo.repository.WorkerPortfolioRepository;

@Service
@Transactional(readOnly = true)
public class AdminWorkerServiceImpl implements AdminWorkerService {

    private final UserRepository userRepository;
    private final WorkerProfileRepository workerProfileRepository;
    
    private final WorkerSkillRepository workerSkillRepository;
    private final WorkerQualificationRepository workerQualificationRepository;
    private final WorkerPortfolioRepository workerPortfolioRepository;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "userId",
            "fullName",
            "email",
            "createdAt",
            "accountStatus"
    );

    public AdminWorkerServiceImpl(
            UserRepository userRepository,
            WorkerProfileRepository workerProfileRepository,
            WorkerSkillRepository workerSkillRepository,
            WorkerQualificationRepository workerQualificationRepository,
            WorkerPortfolioRepository workerPortfolioRepository) {

        this.userRepository = userRepository;
        this.workerProfileRepository = workerProfileRepository;
        this.workerSkillRepository = workerSkillRepository;
        this.workerQualificationRepository = workerQualificationRepository;
        this.workerPortfolioRepository = workerPortfolioRepository;
    }

    @Override
    public AdminWorkerPageResponse getWorkers(
            String keyword,
            AccountStatus status,
            IdentityVerificationStatus identityStatus,
            SkillVerificationStatus skillStatus,
            int page,
            int size,
            String sortBy,
            String direction) {

        if (page < 0) {
            throw new IllegalArgumentException("Page number cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("Page size must be between 1 and 100");
        }

        if (sortBy == null || !ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException("Invalid sort field");
        }

        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException | NullPointerException ex) {
            throw new IllegalArgumentException(
                    "Sort direction must be ASC or DESC"
            );
        }

        String searchKeyword =
                (keyword == null || keyword.isBlank()) ? null : keyword.trim();

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
        );

        Page<User> workerPage = userRepository.searchWorkers(
                Role.WORKER,
                status,
                identityStatus,
                skillStatus,
                searchKeyword,
                pageable
        );

        List<AdminWorkerResponse> workers = workerPage.getContent()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        return new AdminWorkerPageResponse(
                workers,
                workerPage.getNumber(),
                workerPage.getSize(),
                workerPage.getTotalElements(),
                workerPage.getTotalPages(),
                workerPage.isLast()
        );
    }

    private AdminWorkerResponse convertToResponse(User user) {

        AdminWorkerResponse response = new AdminWorkerResponse();

        response.setUserId(user.getUserId());
        response.setFullName(user.getFullName());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setAccountStatus(user.getAccountStatus());
        response.setRegisteredAt(user.getCreatedAt());

        WorkerProfile profile = workerProfileRepository
                .findByUserUserId(user.getUserId())
                .orElse(null);

        if (profile != null) {
            response.setProfileExists(true);
            response.setProfession(profile.getProfession());
            response.setSpecialization(profile.getSpecialization());
            response.setExperienceYears(profile.getExperienceYears());
            response.setIdentityVerificationStatus(
                    profile.getIdentityVerificationStatus()
            );
            response.setSkillVerificationStatus(
                    profile.getSkillVerificationStatus()
            );
        } else {
            response.setProfileExists(false);
        }

        return response;
    }
    
    @Override
    public AdminWorkerDetailsResponse getWorkerDetails(Long workerId) {

        User user = userRepository.findByUserIdAndRole(
                workerId, Role.WORKER
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Worker not found"
        ));

        AdminWorkerDetailsResponse response = new AdminWorkerDetailsResponse();

        response.setUserId(user.getUserId());
        response.setFullName(user.getFullName());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setAccountStatus(user.getAccountStatus());
        response.setRegisteredAt(user.getCreatedAt());

        WorkerProfile profile = workerProfileRepository
                .findByUserUserId(workerId)
                .orElse(null);

        if (profile == null) {
            response.setProfileExists(false);
            response.setSkills(List.of());
            response.setQualifications(List.of());
            response.setPortfolio(List.of());
            return response;
        }

        response.setProfileExists(true);
        response.setProfession(profile.getProfession());
        response.setSpecialization(profile.getSpecialization());
        response.setExperienceYears(profile.getExperienceYears());
        response.setProfessionalDescription(
                profile.getProfessionalDescription()
        );
        response.setCity(profile.getCity());
        response.setLocality(profile.getLocality());

        response.setIdentityVerificationStatus(
                profile.getIdentityVerificationStatus()
        );

        response.setSkillVerificationStatus(
                profile.getSkillVerificationStatus()
        );

        Long profileId = profile.getWorkerProfileId();

        List<AdminWorkerSkillResponse> skills =
                workerSkillRepository
                        .findByWorkerProfileWorkerProfileId(profileId)
                        .stream()
                        .map(skill -> new AdminWorkerSkillResponse(
                                skill.getSkillId(),
                                skill.getSkillName(),
                                skill.getDescription(),
                                skill.getExperienceYears()
                        ))
                        .collect(Collectors.toList());

        response.setSkills(skills);

        List<AdminWorkerQualificationResponse> qualifications =
                workerQualificationRepository
                        .findByWorkerProfileWorkerProfileId(profileId)
                        .stream()
                        .map(qualification ->
                                new AdminWorkerQualificationResponse(
                                        qualification.getQualificationId(),
                                        qualification.getQualificationName(),
                                        qualification.getIssuingOrganization(),
                                        qualification.getYearObtained(),
                                        qualification.getCertificateReference()
                                ))
                        .collect(Collectors.toList());

        response.setQualifications(qualifications);

        List<AdminWorkerPortfolioResponse> portfolio =
                workerPortfolioRepository
                        .findByWorkerProfileWorkerProfileId(profileId)
                        .stream()
                        .map(item -> new AdminWorkerPortfolioResponse(
                                item.getPortfolioId(),
                                item.getTitle(),
                                item.getDescription(),
                                item.getOriginalFileName(),
                                item.getContentType(),
                                item.getUploadedAt()
                        ))
                        .collect(Collectors.toList());

        response.setPortfolio(portfolio);

        return response;
    }
}