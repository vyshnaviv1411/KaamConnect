
package com.example.demo.serviceimpl;

import java.nio.file.Path;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.WorkerDocumentResponse;

import com.example.demo.entity.IdentityVerificationStatus;
import com.example.demo.entity.SkillVerificationStatus;
import com.example.demo.entity.WorkerDocument;
import com.example.demo.entity.WorkerDocumentType;
import com.example.demo.entity.WorkerProfile;
import com.example.demo.repository.WorkerDocumentRepository;
import com.example.demo.repository.WorkerProfileRepository;
import com.example.demo.repository.WorkerTravelOriginChangeRequestRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.WorkerDocumentService;
import com.example.demo.service.WorkerDocumentStorageService;
import com.example.demo.service.NotificationEventPublisher;
import com.example.demo.entity.NotificationType;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;

@Service
@Transactional
public class WorkerDocumentServiceImpl
        implements WorkerDocumentService {

    private final WorkerDocumentRepository documentRepository;
    private final WorkerProfileRepository workerProfileRepository;
    private final WorkerDocumentStorageService storageService;
    private final WorkerTravelOriginChangeRequestRepository
            travelOriginRequestRepository;
    private final UserRepository userRepository;
    private final NotificationEventPublisher notificationEvents;

    public WorkerDocumentServiceImpl(
            WorkerDocumentRepository documentRepository,
            WorkerProfileRepository workerProfileRepository,
            WorkerDocumentStorageService storageService,
            WorkerTravelOriginChangeRequestRepository
                    travelOriginRequestRepository,
            UserRepository userRepository,
            NotificationEventPublisher notificationEvents) {

        this.documentRepository = documentRepository;
        this.workerProfileRepository = workerProfileRepository;
        this.storageService = storageService;
        this.travelOriginRequestRepository = travelOriginRequestRepository;
        this.userRepository = userRepository;
        this.notificationEvents = notificationEvents;
    }

    private WorkerProfile getWorkerProfile(Long userId) {

        return workerProfileRepository.findByUserUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Worker profile not found"));
    }

    @Override
    public WorkerDocumentResponse uploadDocument(
            Long userId,
            WorkerDocumentType documentType,
            MultipartFile file,
            String description) {

        WorkerProfile profile = getWorkerProfile(userId);

        if (documentType == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Document type is required");
        }

        WorkerDocument oldDocument = null;

        // Keep one current Aadhaar document per worker.
        if (documentType == WorkerDocumentType.AADHAAR) {
            oldDocument = documentRepository
                    .findByWorkerProfileWorkerProfileIdAndDocumentType(
                            profile.getWorkerProfileId(),
                            documentType)
                    .orElse(null);
        }

        String storedName = storageService.store(file);

        try {
            WorkerDocument document = new WorkerDocument();

            document.setWorkerProfile(profile);
            document.setDocumentType(documentType);
            document.setOriginalFileName(file.getOriginalFilename());
            document.setStoredFileName(storedName);
            document.setContentType(detectContentType(storedName));
            document.setFileSize(file.getSize());
            document.setDescription(description);

            WorkerDocument saved =
                    documentRepository.saveAndFlush(document);

            if (oldDocument != null) {
                documentRepository.delete(oldDocument);
                documentRepository.flush();
                storageService.delete(oldDocument.getStoredFileName());
            }

            // Only identity documents affect identity verification.
            if (documentType == WorkerDocumentType.AADHAAR) {
                profile.setIdentityVerificationStatus(
                        IdentityVerificationStatus.PENDING);
            }

            // Only skill certificates affect skill verification.
            else if (documentType
                    == WorkerDocumentType.SKILL_CERTIFICATE) {

                profile.setSkillVerificationStatus(
                        SkillVerificationStatus.PENDING);
            }

            // QUALIFICATION_CERTIFICATE is independent supporting evidence.

            workerProfileRepository.save(profile);

            if (documentType == WorkerDocumentType.AADHAAR
                    || documentType
                            == WorkerDocumentType.SKILL_CERTIFICATE) {
                String reviewKind = documentType == WorkerDocumentType.AADHAAR
                        ? "identity" : "skill";
                for (User admin : userRepository.findAllByRole(Role.ADMIN)) {
                    notificationEvents.publish(
                            admin.getUserId(),
                            "Worker verification submitted",
                            profile.getUser().getFullName()
                                    + " submitted a " + reviewKind
                                    + " verification document.",
                            NotificationType.VERIFICATION,
                            "WORKER_DOCUMENT",
                            saved.getDocumentId(),
                            "worker-document:" + saved.getDocumentId()
                                    + ":submitted:admin:" + admin.getUserId());
                }
            }

            return convert(saved);

        } catch (RuntimeException e) {
            storageService.delete(storedName);
            throw e;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkerDocumentResponse> getMyDocuments(Long userId) {

        WorkerProfile profile = getWorkerProfile(userId);

        return documentRepository
                .findByWorkerProfileWorkerProfileId(
                        profile.getWorkerProfileId())
                .stream()
                .map(this::convert)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Resource getMyDocument(Long userId, Long documentId) {

        WorkerProfile profile = getWorkerProfile(userId);

        WorkerDocument document = documentRepository
                .findByDocumentIdAndWorkerProfileWorkerProfileId(
                        documentId,
                        profile.getWorkerProfileId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Document not found"));

        return loadResource(document.getStoredFileName());
    }

    @Override
    public void deleteMyDocument(Long userId, Long documentId) {

        WorkerProfile profile = getWorkerProfile(userId);

        WorkerDocument document = documentRepository
                .findByDocumentIdAndWorkerProfileWorkerProfileId(
                        documentId,
                        profile.getWorkerProfileId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Document not found"));

        if (travelOriginRequestRepository
                .existsByProofDocument_DocumentId(documentId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Address proof linked to a travel-origin review cannot be deleted.");
        }

        WorkerDocumentType type = document.getDocumentType();
        String storedFileName = document.getStoredFileName();

        documentRepository.delete(document);
        documentRepository.flush();

        storageService.delete(storedFileName);

        if (type == WorkerDocumentType.AADHAAR) {
            profile.setIdentityVerificationStatus(
                    IdentityVerificationStatus.NOT_SUBMITTED);
        } else if (type == WorkerDocumentType.SKILL_CERTIFICATE) {
            profile.setSkillVerificationStatus(
                    SkillVerificationStatus.NOT_SUBMITTED);
        }

        // Deleting a qualification certificate does not change
        // either verification status.

        workerProfileRepository.save(profile);
    }

    @Override
    @Transactional(readOnly = true)
    public Resource getDocumentForAdmin(
            Long documentId,
            WorkerDocumentType expectedType) {

        WorkerDocument document =
                getDocumentForAdminByType(documentId, expectedType);

        return loadResource(document.getStoredFileName());
    }

    @Override
    @Transactional(readOnly = true)
    public String getDocumentContentTypeForAdmin(
            Long documentId,
            WorkerDocumentType expectedType) {

        WorkerDocument document =
                getDocumentForAdminByType(documentId, expectedType);

        return document.getContentType();
    }

    private WorkerDocument getDocumentForAdminByType(
            Long documentId,
            WorkerDocumentType expectedType) {

        if (documentId == null || documentId <= 0
                || expectedType == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Valid document ID and document type are required");
        }

        return documentRepository
                .findByDocumentIdAndDocumentType(
                        documentId, expectedType)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Document not found"));
    }

    private Resource loadResource(String fileName) {

        try {
            Path path = storageService.load(fileName);

            Resource resource = new UrlResource(path.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Document file not found");
            }

            return resource;

        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Document file not found");
        }
    }

    private String detectContentType(String fileName) {

        if (fileName.endsWith(".png")) {
            return "image/png";
        }

        if (fileName.endsWith(".jpg")) {
            return "image/jpeg";
        }

        if (fileName.endsWith(".pdf")) {
            return "application/pdf";
        }

        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Unsupported document format");
    }

    private WorkerDocumentResponse convert(WorkerDocument document) {

        return new WorkerDocumentResponse(
                document.getDocumentId(),
                document.getDocumentType(),
                document.getOriginalFileName(),
                document.getContentType(),
                document.getFileSize(),
                document.getDescription(),
                document.getUploadedAt());
    }
}
