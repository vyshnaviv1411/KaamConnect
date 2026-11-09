package com.example.demo.service;

import com.example.demo.dto.InspectionRequest;
import com.example.demo.dto.InspectionResponse;

public interface InspectionService {

    InspectionResponse createInspection(Long userId, Long bookingId);

    InspectionResponse startInspection(Long userId, Long inspectionId);

    InspectionResponse completeInspection(
            Long userId,
            Long inspectionId,
            InspectionRequest request
    );

    InspectionResponse getWorkerInspection(Long userId, Long inspectionId);

    InspectionResponse getCustomerInspection(Long userId, Long inspectionId);
}