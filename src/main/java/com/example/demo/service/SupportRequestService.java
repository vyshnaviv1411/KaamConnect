package com.example.demo.service;

import java.util.List;

import com.example.demo.dto.SupportRequestDecision;
import com.example.demo.dto.SupportRequestResponse;
import com.example.demo.dto.SupportRequestSubmission;
import com.example.demo.entity.Role;
import com.example.demo.entity.SupportRequestStatus;

public interface SupportRequestService {

    SupportRequestResponse submit(Long userId, SupportRequestSubmission request);

    List<SupportRequestResponse> getMine(Long userId);

    List<SupportRequestResponse> getAdminQueue(
            SupportRequestStatus status,
            Role requesterRole);

    SupportRequestResponse decide(
            Long adminUserId,
            Long supportRequestId,
            SupportRequestDecision decision);
}
