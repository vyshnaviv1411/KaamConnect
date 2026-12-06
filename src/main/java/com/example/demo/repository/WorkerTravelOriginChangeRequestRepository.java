package com.example.demo.repository;

import java.util.List;
import java.util.Optional;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.WorkerTravelOriginChangeRequest;
import com.example.demo.entity.WorkerTravelOriginRequestStatus;

@Repository
public interface WorkerTravelOriginChangeRequestRepository
        extends JpaRepository<WorkerTravelOriginChangeRequest, Long> {

    List<WorkerTravelOriginChangeRequest>
    findByWorkerProfile_WorkerProfileIdOrderBySubmittedAtDesc(
            Long workerProfileId);

    List<WorkerTravelOriginChangeRequest>
    findByStatusOrderBySubmittedAtAsc(
            WorkerTravelOriginRequestStatus status);

    List<WorkerTravelOriginChangeRequest>
    findAllByOrderBySubmittedAtDesc();

    long countByStatus(WorkerTravelOriginRequestStatus status);
    boolean existsByWorkerProfile_WorkerProfileIdAndStatus(
            Long workerProfileId,
            WorkerTravelOriginRequestStatus status);

    boolean existsByProofDocument_DocumentId(Long documentId);

    @Query(value = """
            select * from worker_travel_origin_change_requests
            where request_id = :requestId
            for update
            """, nativeQuery = true)
    Optional<WorkerTravelOriginChangeRequest> findByIdForUpdate(
            @Param("requestId") Long requestId);
}
