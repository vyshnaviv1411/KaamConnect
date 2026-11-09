package com.example.demo.serviceimpl;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import com.example.demo.repository.CustomerProfileRepository;
import com.example.demo.dto.MaterialBillDownloadResponse;
import com.example.demo.entity.CustomerProfile;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.MaterialBillResponse;
import com.example.demo.entity.AccountStatus;
import com.example.demo.entity.Job;
import com.example.demo.entity.JobStatus;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.entity.WorkerProfile;
import com.example.demo.entity.IdentityVerificationStatus;
import com.example.demo.entity.SkillVerificationStatus;

import com.example.demo.repository.JobRepository;
import com.example.demo.repository.MaterialBillRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WorkerProfileRepository;

import com.example.demo.entity.MaterialBill;
import com.example.demo.service.MaterialBillService;

@Service
public class MaterialBillServiceImpl
        implements MaterialBillService {

    private final MaterialBillRepository materialBillRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final WorkerProfileRepository workerProfileRepository;
    private final CustomerProfileRepository customerProfileRepository;
    @Value("${app.upload.material-bill-dir:uploads/private-material-bills}")
    private String uploadDirectory;

    @Value("${app.upload.material-bill-max-size:5242880}")
    private long maxFileSize;

    public MaterialBillServiceImpl(
            MaterialBillRepository materialBillRepository,
            JobRepository jobRepository,
            UserRepository userRepository,
            WorkerProfileRepository workerProfileRepository,
            CustomerProfileRepository customerProfileRepository) {

        this.materialBillRepository = materialBillRepository;
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
        this.workerProfileRepository = workerProfileRepository;
        this.customerProfileRepository = customerProfileRepository;
    }

    // =====================================================
    // UPLOAD MATERIAL BILL
    // =====================================================

    @Override
    @Transactional
    public MaterialBillResponse uploadMaterialBill(
            Long userId,
            Long jobId,
            MultipartFile file) {

        // 1. Validate worker
        WorkerProfile worker = getActiveWorker(userId);

        // 2. Find job assigned to worker
        Job job = jobRepository
                .findByJobIdAndQuotation_Inspection_Booking_WorkerProfile_WorkerProfileId(
                        jobId,
                        worker.getWorkerProfileId())
                .orElseThrow(() ->
                        notFound("Job not found"));

        // 3. Don't allow uploads to finished/cancelled jobs
        if (job.getJobStatus() == JobStatus.COMPLETED
                || job.getJobStatus() == JobStatus.CANCELLED) {

            throw conflict(
                    "Material bills cannot be uploaded to completed or cancelled jobs");
        }

        // 4. Validate file
        validateFile(file);

        // 5. Get original filename safely
        String originalFileName =
                Paths.get(file.getOriginalFilename())
                        .getFileName()
                        .toString();

        // 6. Determine actual file type from file signature
        String contentType = detectContentType(file);

        String extension = getExtension(contentType);

        // 7. Generate unique server filename
        String storedFileName =
                UUID.randomUUID() + extension;

        Path directory = Paths.get(uploadDirectory)
                .toAbsolutePath()
                .normalize();

        Path targetPath = directory
                .resolve(storedFileName)
                .normalize();

        if (!targetPath.startsWith(directory)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid file path");
        }

        boolean fileStored = false;

        try {

            // 8. Create private directory
            Files.createDirectories(directory);

            // 9. Store file
            try (InputStream inputStream = file.getInputStream()) {

                Files.copy(
                        inputStream,
                        targetPath,
                        StandardCopyOption.REPLACE_EXISTING);
            }

            fileStored = true;

            // 10. Create database record
            MaterialBill materialBill = new MaterialBill();

            materialBill.setJob(job);
            materialBill.setOriginalFileName(originalFileName);
            materialBill.setStoredFileName(storedFileName);
            materialBill.setContentType(contentType);
            materialBill.setFileSize(file.getSize());
            materialBill.setUploadedByUserId(userId);

            MaterialBill savedBill =
                    materialBillRepository.saveAndFlush(materialBill);

            return convertToResponse(savedBill);

        } catch (IOException exception) {

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to store material bill",
                    exception);

        } catch (RuntimeException exception) {

            // File system is not part of the database transaction.
            // Remove the file if the database operation fails.
            if (fileStored) {
                try {
                    Files.deleteIfExists(targetPath);
                } catch (IOException cleanupException) {
                    exception.addSuppressed(cleanupException);
                }
            }

            throw exception;
        }
    }

    // =====================================================
    // FILE VALIDATION
    // =====================================================

    private void validateFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please select a material bill file");
        }

        if (file.getSize() > maxFileSize) {

            throw new ResponseStatusException(
                    HttpStatus.PAYLOAD_TOO_LARGE,
                    "File size cannot exceed 5 MB");
        }

        if (file.getOriginalFilename() == null
                || file.getOriginalFilename().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid file name");
        }
    }

    // =====================================================
    // DETECT FILE TYPE USING FILE SIGNATURE
    // =====================================================

    private String detectContentType(MultipartFile file) {

        byte[] header = new byte[8];

        try (InputStream inputStream = file.getInputStream()) {

            int bytesRead = inputStream.read(header);

            // PDF: %PDF-
            if (bytesRead >= 5
                    && header[0] == 0x25
                    && header[1] == 0x50
                    && header[2] == 0x44
                    && header[3] == 0x46
                    && header[4] == 0x2D) {

                return "application/pdf";
            }

            // PNG signature
            if (bytesRead >= 8
                    && (header[0] & 0xFF) == 0x89
                    && header[1] == 0x50
                    && header[2] == 0x4E
                    && header[3] == 0x47
                    && header[4] == 0x0D
                    && header[5] == 0x0A
                    && header[6] == 0x1A
                    && header[7] == 0x0A) {

                return "image/png";
            }

            // JPEG signature
            if (bytesRead >= 3
                    && (header[0] & 0xFF) == 0xFF
                    && (header[1] & 0xFF) == 0xD8
                    && (header[2] & 0xFF) == 0xFF) {

                return "image/jpeg";
            }

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only genuine PDF, JPG and PNG files are allowed");

        } catch (IOException exception) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unable to read uploaded file",
                    exception);
        }
    }

    // =====================================================
    // FILE EXTENSION
    // =====================================================

    private String getExtension(String contentType) {

        return switch (contentType) {
            case "application/pdf" -> ".pdf";
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unsupported file type");
        };
    }

    // =====================================================
    // WORKER VALIDATION
    // =====================================================

    private WorkerProfile getActiveWorker(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        notFound("Worker account not found"));

        if (user.getRole() != Role.WORKER
                || user.getAccountStatus() != AccountStatus.ACTIVE) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only active workers can upload material bills");
        }

        WorkerProfile worker = workerProfileRepository
                .findByUserUserId(userId)
                .orElseThrow(() ->
                        notFound("Worker profile not found"));

        if (worker.getIdentityVerificationStatus()
                != IdentityVerificationStatus.VERIFIED
                || worker.getSkillVerificationStatus()
                        != SkillVerificationStatus.VERIFIED) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Worker verification is required");
        }

        return worker;
    }

    // =====================================================
    // RESPONSE MAPPING
    // =====================================================

    private MaterialBillResponse convertToResponse(
            MaterialBill materialBill) {

        return new MaterialBillResponse(
                materialBill.getMaterialBillId(),
                materialBill.getJob().getJobId(),
                materialBill.getOriginalFileName(),
                materialBill.getContentType(),
                materialBill.getFileSize(),
                materialBill.getUploadedAt());
    }

    // =====================================================
    // EXCEPTION HELPERS
    // =====================================================

    private ResponseStatusException notFound(String message) {

        return new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                message);
    }

    private ResponseStatusException conflict(String message) {

        return new ResponseStatusException(
                HttpStatus.CONFLICT,
                message);
    }
    
 // =====================================================
 // WORKER VIEWS MATERIAL BILLS FOR A JOB
 // =====================================================

 @Override
 @Transactional(readOnly = true)
 public List<MaterialBillResponse> getWorkerMaterialBills(
         Long userId,
         Long jobId) {

     WorkerProfile worker = getActiveWorker(userId);

     Job job = jobRepository
             .findByJobIdAndQuotation_Inspection_Booking_WorkerProfile_WorkerProfileId(
                     jobId,
                     worker.getWorkerProfileId())
             .orElseThrow(() ->
                     notFound("Job not found"));

     return materialBillRepository
             .findByJob_JobIdOrderByUploadedAtDesc(job.getJobId())
             .stream()
             .map(this::convertToResponse)
             .toList();
 }
 
//=====================================================
//CUSTOMER VIEWS MATERIAL BILLS FOR A JOB
//=====================================================

@Override
@Transactional(readOnly = true)
public List<MaterialBillResponse> getCustomerMaterialBills(
      Long userId,
      Long jobId) {

  CustomerProfile customer = getActiveCustomer(userId);

  Job job = jobRepository
          .findByJobIdAndQuotation_Inspection_Booking_CustomerProfile_ProfileId(
                  jobId,
                  customer.getProfileId())
          .orElseThrow(() ->
                  notFound("Job not found"));

  return materialBillRepository
          .findByJob_JobIdOrderByUploadedAtDesc(job.getJobId())
          .stream()
          .map(this::convertToResponse)
          .toList();
}


//=====================================================
//WORKER DOWNLOADS MATERIAL BILL
//=====================================================

@Override
@Transactional(readOnly = true)
public MaterialBillDownloadResponse downloadWorkerMaterialBill(
     Long userId,
     Long materialBillId) {

 WorkerProfile worker = getActiveWorker(userId);

 MaterialBill bill = materialBillRepository
         .findById(materialBillId)
         .orElseThrow(() ->
                 notFound("Material bill not found"));

 Long jobId = bill.getJob().getJobId();

 jobRepository
         .findByJobIdAndQuotation_Inspection_Booking_WorkerProfile_WorkerProfileId(
                 jobId,
                 worker.getWorkerProfileId())
         .orElseThrow(() ->
                 notFound("Material bill not found"));

 return loadMaterialBillFile(bill);
}

//=====================================================
//CUSTOMER DOWNLOADS MATERIAL BILL
//=====================================================

@Override
@Transactional(readOnly = true)
public MaterialBillDownloadResponse downloadCustomerMaterialBill(
     Long userId,
     Long materialBillId) {

 CustomerProfile customer = getActiveCustomer(userId);

 MaterialBill bill = materialBillRepository
         .findById(materialBillId)
         .orElseThrow(() ->
                 notFound("Material bill not found"));

 Long jobId = bill.getJob().getJobId();

 jobRepository
         .findByJobIdAndQuotation_Inspection_Booking_CustomerProfile_ProfileId(
                 jobId,
                 customer.getProfileId())
         .orElseThrow(() ->
                 notFound("Material bill not found"));

 return loadMaterialBillFile(bill);
}


//=====================================================
//LOAD FILE SECURELY
//=====================================================

private MaterialBillDownloadResponse loadMaterialBillFile(
     MaterialBill bill) {

 try {

     Path directory = Paths.get(uploadDirectory)
             .toAbsolutePath()
             .normalize();

     Path filePath = directory
             .resolve(bill.getStoredFileName())
             .normalize();

     if (!filePath.startsWith(directory)) {
         throw new ResponseStatusException(
                 HttpStatus.FORBIDDEN,
                 "Invalid file path");
     }

     if (!Files.exists(filePath)
             || !Files.isRegularFile(filePath)
             || !Files.isReadable(filePath)) {

         throw new ResponseStatusException(
                 HttpStatus.NOT_FOUND,
                 "Material bill file not found on server");
     }

     Resource resource = new UrlResource(
             filePath.toUri());

     if (!resource.exists() || !resource.isReadable()) {
         throw new ResponseStatusException(
                 HttpStatus.NOT_FOUND,
                 "Material bill file is unavailable");
     }

     return new MaterialBillDownloadResponse(
             resource,
             bill.getOriginalFileName(),
             bill.getContentType());

 } catch (IOException exception) {

     throw new ResponseStatusException(
             HttpStatus.INTERNAL_SERVER_ERROR,
             "Unable to read material bill",
             exception);
 }
}

//=====================================================
//CUSTOMER VALIDATION
//=====================================================

private CustomerProfile getActiveCustomer(Long userId) {

 User user = userRepository.findById(userId)
         .orElseThrow(() ->
                 notFound("Customer account not found"));

 if (user.getRole() != Role.CUSTOMER
         || user.getAccountStatus() != AccountStatus.ACTIVE) {

     throw new ResponseStatusException(
             HttpStatus.FORBIDDEN,
             "Only active customers can access material bills");
 }

 return customerProfileRepository
         .findByUserUserId(userId)
         .orElseThrow(() ->
                 notFound("Customer profile not found"));
}
}