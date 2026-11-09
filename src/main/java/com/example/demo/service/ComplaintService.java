package com.example.demo.service;

import com.example.demo.dto.ComplaintRequest;
import com.example.demo.dto.ComplaintResolutionRequest;
import com.example.demo.dto.ComplaintResponse;

import java.util.List;

public interface ComplaintService {

    ComplaintResponse createComplaint(
            Long userId,
            Long jobId,
            ComplaintRequest request,
            String reporterRole
    );

    List<ComplaintResponse> getMyComplaints(Long userId, String reporterRole);

    List<ComplaintResponse> getAllComplaints(Long adminUserId);

    ComplaintResponse getComplaintById(Long adminUserId, Long complaintId);

    ComplaintResponse updateComplaintStatus(
            Long adminUserId,
            Long complaintId,
            ComplaintResolutionRequest request
    );
}
