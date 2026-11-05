
package com.example.demo.service;

import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.dto.WorkerDocumentResponse;
import com.example.demo.entity.WorkerDocumentType;

public interface WorkerDocumentService {

    WorkerDocumentResponse uploadDocument(
            Long userId,
            WorkerDocumentType documentType,
            MultipartFile file,
            String description);

    List<WorkerDocumentResponse> getMyDocuments(Long userId);

    Resource getMyDocument(Long userId, Long documentId);

    void deleteMyDocument(Long userId, Long documentId);

    Resource getDocumentForAdmin(
            Long documentId,
            WorkerDocumentType expectedType);

    String getDocumentContentTypeForAdmin(
            Long documentId,
            WorkerDocumentType expectedType);
}
