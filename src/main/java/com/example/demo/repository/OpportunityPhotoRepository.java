package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.OpportunityPhoto;

public interface OpportunityPhotoRepository
        extends JpaRepository<OpportunityPhoto, Long> {

    List<OpportunityPhoto>
    findByOpportunity_OpportunityIdOrderByUploadedAtAsc(
            Long opportunityId);

    Optional<OpportunityPhoto>
    findByPhotoIdAndOpportunity_OpportunityId(
            Long photoId,
            Long opportunityId);

    long countByOpportunity_OpportunityId(Long opportunityId);
}