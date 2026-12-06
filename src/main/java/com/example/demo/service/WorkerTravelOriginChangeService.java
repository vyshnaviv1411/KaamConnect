package com.example.demo.service;

import java.util.List;

import com.example.demo.dto.TravelOriginChangeResponse;
import com.example.demo.dto.WorkerTravelOriginChangeSubmission;
import com.example.demo.entity.WorkerTravelOriginRequestStatus;

public interface WorkerTravelOriginChangeService {

    TravelOriginChangeResponse submit(
            Long userId,
            WorkerTravelOriginChangeSubmission submission);

    List<TravelOriginChangeResponse> getWorkerRequests(Long userId);

    List<TravelOriginChangeResponse> getAdminRequests(
            WorkerTravelOriginRequestStatus status);

    TravelOriginChangeResponse approve(
            Long requestId,
            String adminEmail);

    TravelOriginChangeResponse reject(
            Long requestId,
            String adminEmail,
            String reason);
}
