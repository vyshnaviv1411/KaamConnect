
package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.IdentityVerificationStatus;
import com.example.demo.entity.SkillVerificationStatus;
import com.example.demo.entity.WorkerDocument;
import com.example.demo.entity.WorkerDocumentType;

@Repository
public interface WorkerDocumentRepository
        extends JpaRepository<WorkerDocument, Long> {

    List<WorkerDocument> findByWorkerProfileWorkerProfileId(
            Long workerProfileId);

    Optional<WorkerDocument>
    findByDocumentIdAndWorkerProfileWorkerProfileId(
            Long documentId,
            Long workerProfileId);

    Optional<WorkerDocument>
    findByDocumentIdAndDocumentType(
            Long documentId,
            WorkerDocumentType documentType);

    Optional<WorkerDocument>
    findByWorkerProfileWorkerProfileIdAndDocumentType(
            Long workerProfileId,
            WorkerDocumentType documentType);

    Optional<WorkerDocument>
    findTopByWorkerProfileWorkerProfileIdAndDocumentTypeOrderByUploadedAtDesc(
            Long workerProfileId,
            WorkerDocumentType documentType);

    // Pending identity documents
    @Query("""
            SELECT d FROM WorkerDocument d
            JOIN FETCH d.workerProfile wp
            JOIN FETCH wp.user u
            WHERE d.documentType = :documentType
            AND wp.identityVerificationStatus = :status
            ORDER BY d.uploadedAt ASC
            """)
    List<WorkerDocument> findPendingIdentityDocuments(
            @Param("documentType") WorkerDocumentType documentType,
            @Param("status") IdentityVerificationStatus status);

    // Pending skill certificates
    @Query("""
            SELECT d FROM WorkerDocument d
            JOIN FETCH d.workerProfile wp
            JOIN FETCH wp.user u
            WHERE d.documentType = :documentType
            AND wp.skillVerificationStatus = :status
            ORDER BY d.uploadedAt ASC
            """)
    List<WorkerDocument> findPendingSkillDocuments(
            @Param("documentType") WorkerDocumentType documentType,
            @Param("status") SkillVerificationStatus status);
}
