package com.example.demo.service;

import java.util.List;

import com.example.demo.dto.OpportunityRequest;
import com.example.demo.dto.OpportunityResponse;
import com.example.demo.dto.OpportunityInterestRequest;
import com.example.demo.dto.OpportunityInterestResponse;
import com.example.demo.dto.OpportunityRepostRequest;
public interface OpportunityService {

    OpportunityResponse createOpportunity(
            Long userId, OpportunityRequest request);

    List<OpportunityResponse> getCustomerOpportunities(Long userId);

    OpportunityResponse getCustomerOpportunity(
            Long userId, Long opportunityId);

    OpportunityResponse updateOpportunity(
            Long userId, Long opportunityId,
            OpportunityRequest request);

    OpportunityResponse closeOpportunity(
            Long userId, Long opportunityId);

    List<OpportunityResponse> getWorkerOpportunityFeed(Long userId);

    OpportunityResponse getWorkerOpportunity(
            Long userId, Long opportunityId);

    OpportunityInterestResponse expressInterest(
            Long userId, Long opportunityId,
            OpportunityInterestRequest request);

    List<OpportunityInterestResponse> getWorkerInterests(Long userId);
    
    List<OpportunityInterestResponse> getCustomerOpportunityInterests(
            Long userId,
            Long opportunityId
    );

    OpportunityInterestResponse acceptOpportunityInterest(
            Long userId,
            Long opportunityId,
            Long interestId
    );

    OpportunityInterestResponse rejectOpportunityInterest(
            Long userId,
            Long opportunityId,
            Long interestId
    );
    
    OpportunityResponse repostExpiredOpportunity(
            Long userId,
            Long opportunityId,
            OpportunityRepostRequest request
    );
}