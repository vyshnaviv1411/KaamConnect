package com.example.demo.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.entity.WorkerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Opportunity;
import com.example.demo.entity.OpportunityStatus;

@Repository
public interface OpportunityRepository
        extends JpaRepository<Opportunity, Long> {

    List<Opportunity>
    findByCustomerProfile_ProfileIdOrderByCreatedAtDesc(
            Long customerProfileId);

    Optional<Opportunity>
    findByOpportunityIdAndCustomerProfile_ProfileId(
            Long opportunityId,
            Long customerProfileId);

    List<Opportunity>
    findByStatusAndCityIgnoreCaseOrderByCreatedAtDesc(
            OpportunityStatus status,
            String city);

    List<Opportunity>
    findByStatusAndCityIgnoreCaseAndServiceCategory_CategoryIdInOrderByCreatedAtDesc(
            OpportunityStatus status,
            String city,
            List<Long> categoryIds);
    
    @Modifying(flushAutomatically = true)
    @Query("""
        UPDATE Opportunity o
        SET o.status = com.example.demo.entity.OpportunityStatus.FILLED,
            o.selectedWorkerProfile = :worker
        WHERE o.opportunityId = :opportunityId
          AND o.customerProfile.profileId = :customerProfileId
          AND o.status = com.example.demo.entity.OpportunityStatus.OPEN
    """)
    int assignWorkerIfOpen(
            @Param("opportunityId") Long opportunityId,
            @Param("customerProfileId") Long customerProfileId,
            @Param("worker") WorkerProfile worker
    );
    
    List<Opportunity> findByStatusAndPreferredDateIsNotNull(
            OpportunityStatus status
    );

    long countByStatus(OpportunityStatus status);

    long countByCustomerProfile_ProfileIdAndStatus(
            Long customerProfileId,
            OpportunityStatus status);
}