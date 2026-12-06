package com.example.demo.repository;

import java.util.List;
import java.util.Optional;
import java.util.Collection;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Role;
import com.example.demo.entity.SupportRequest;
import com.example.demo.entity.SupportRequestStatus;

public interface SupportRequestRepository
        extends JpaRepository<SupportRequest, Long> {

    long countByStatusIn(Collection<SupportRequestStatus> statuses);

    List<SupportRequest> findByRequester_UserIdOrderByCreatedAtDesc(
            Long requesterUserId);

    List<SupportRequest> findAllByOrderByCreatedAtDesc();

    List<SupportRequest> findByStatusOrderByCreatedAtDesc(
            SupportRequestStatus status);

    List<SupportRequest> findByRequester_RoleOrderByCreatedAtDesc(Role role);

    Optional<SupportRequest> findBySupportRequestIdAndRequester_UserId(
            Long supportRequestId,
            Long requesterUserId);
}
