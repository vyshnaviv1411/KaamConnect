package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.OpportunityInterest;

@Repository
public interface OpportunityInterestRepository
        extends JpaRepository<OpportunityInterest, Long> {

    List<OpportunityInterest>
    findByOpportunity_OpportunityIdOrderByCreatedAtDesc(
            Long opportunityId);

    Optional<OpportunityInterest>
    findByOpportunity_OpportunityIdAndWorkerProfile_WorkerProfileId(
            Long opportunityId,
            Long workerProfileId);

    List<OpportunityInterest>
    findByWorkerProfile_WorkerProfileIdOrderByCreatedAtDesc(
            Long workerProfileId);

    long countByOpportunity_OpportunityId(Long opportunityId);
    
    List<OpportunityInterest>
    findByOpportunity_OpportunityIdAndStatusOrderByCreatedAtDesc(
            Long opportunityId,
            com.example.demo.entity.OpportunityInterestStatus status
    );
}