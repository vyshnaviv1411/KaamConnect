package com.example.demo.service;

import com.example.demo.dto.AdminWorkerPageResponse;
import com.example.demo.dto.AdminWorkerDetailsResponse;
import com.example.demo.entity.AccountStatus;
import com.example.demo.entity.IdentityVerificationStatus;
import com.example.demo.entity.SkillVerificationStatus;

public interface AdminWorkerService {

    AdminWorkerPageResponse getWorkers(
            String keyword,
            AccountStatus status,
            IdentityVerificationStatus identityStatus,
            SkillVerificationStatus skillStatus,
            int page,
            int size,
            String sortBy,
            String direction
    );

    AdminWorkerDetailsResponse getWorkerDetails(Long workerId);
}