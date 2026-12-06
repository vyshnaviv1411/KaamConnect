package com.example.demo.serviceimpl;

import com.example.demo.dto.*;
import com.example.demo.entity.*;
import com.example.demo.repository.*;
import com.example.demo.service.ComplaintService;
import com.example.demo.service.NotificationEventPublisher;
import com.example.demo.entity.NotificationType;

import jakarta.transaction.Transactional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class ComplaintServiceImpl implements ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final NotificationEventPublisher notificationEvents;

    public ComplaintServiceImpl(
            ComplaintRepository complaintRepository,
            JobRepository jobRepository,
            UserRepository userRepository,
            NotificationEventPublisher notificationEvents
    ) {
        this.complaintRepository = complaintRepository;
        this.jobRepository = jobRepository;
        this.userRepository = userRepository;
        this.notificationEvents = notificationEvents;
    }

    private User getActiveUser(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"
                ));

        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Your account is not active"
            );
        }

        return user;
    }

    private User getAdmin(Long userId) {

        User user = getActiveUser(userId);

        if (user.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Admin access required"
            );
        }

        return user;
    }

    @Override
    public ComplaintResponse createComplaint(
            Long userId,
            Long jobId,
            ComplaintRequest request,
            String reporterRole
    ) {

        User reporter = getActiveUser(userId);

        if (!reporter.getRole().name().equals(reporterRole)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You cannot perform this operation"
            );
        }

        if (!reporterRole.equals("CUSTOMER") &&
                !reporterRole.equals("WORKER")) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Invalid complaint reporter role"
            );
        }

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Job not found"
                ));

        Booking booking = job.getQuotation()
                .getInspection()
                .getBooking();

        User againstUser;

        if (reporterRole.equals("CUSTOMER")) {

            if (!booking.getCustomerProfile().getUser().getUserId()
                    .equals(userId)) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Job not found for this customer"
                );
            }

            againstUser = booking.getWorkerProfile().getUser();

        } else {

            if (!booking.getWorkerProfile().getUser().getUserId()
                    .equals(userId)) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Job not found for this worker"
                );
            }

            againstUser = booking.getCustomerProfile().getUser();
        }

        Complaint complaint = new Complaint();
        complaint.setJob(job);
        complaint.setReportedBy(reporter);
        complaint.setAgainstUser(againstUser);
        complaint.setSubject(request.subject().trim());
        complaint.setDescription(request.description().trim());
        complaint.setStatus(ComplaintStatus.OPEN);

        Complaint saved = complaintRepository.save(complaint);
        for (User admin : userRepository.findAllByRole(Role.ADMIN)) {
            notificationEvents.publish(
                    admin.getUserId(),
                    "New complaint",
                    "A user submitted complaint #" + saved.getComplaintId()
                            + ": " + saved.getSubject(),
                    NotificationType.COMPLAINT,
                    "COMPLAINT",
                    saved.getComplaintId(),
                    "complaint:" + saved.getComplaintId()
                            + ":created:admin:" + admin.getUserId());
        }
        return toResponse(saved);
    }

    @Override
    public List<ComplaintResponse> getMyComplaints(
            Long userId,
            String reporterRole
    ) {

        User user = getActiveUser(userId);

        if (!user.getRole().name().equals(reporterRole)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You cannot access these complaints"
            );
        }

        return complaintRepository
                .findByReportedBy_UserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<ComplaintResponse> getAllComplaints(Long adminUserId) {

        getAdmin(adminUserId);

        return complaintRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public ComplaintResponse getComplaintById(
            Long adminUserId,
            Long complaintId
    ) {

        getAdmin(adminUserId);

        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Complaint not found"
                ));

        return toResponse(complaint);
    }

    @Override
    public ComplaintResponse updateComplaintStatus(
            Long adminUserId,
            Long complaintId,
            ComplaintResolutionRequest request
    ) {

        User admin = getAdmin(adminUserId);

        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Complaint not found"
                ));

        if (complaint.getStatus() == ComplaintStatus.RESOLVED ||
                complaint.getStatus() == ComplaintStatus.REJECTED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This complaint has already been closed"
            );
        }

        if (request.status() == ComplaintStatus.OPEN) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Admin cannot reset a complaint to OPEN"
            );
        }

        complaint.setStatus(request.status());
        complaint.setResolutionNotes(
                request.resolutionNotes() == null
                        ? null
                        : request.resolutionNotes().trim()
        );
        complaint.setReviewedBy(admin);

        Complaint saved = complaintRepository.save(complaint);
        String title = saved.getStatus() == ComplaintStatus.RESOLVED
                ? "Complaint resolved" : "Complaint updated";
        String message = "Complaint #" + saved.getComplaintId()
                + " is now " + saved.getStatus().name().toLowerCase() + ".";
        notifyComplaintParty(saved, saved.getReportedBy().getUserId(),
                title, message, saved.getStatus().name().toLowerCase());
        if (!saved.getAgainstUser().getUserId()
                .equals(saved.getReportedBy().getUserId())) {
            notifyComplaintParty(saved, saved.getAgainstUser().getUserId(),
                    title, message, saved.getStatus().name().toLowerCase());
        }
        return toResponse(saved);
    }

    private void notifyComplaintParty(
            Complaint complaint,
            Long recipientId,
            String title,
            String message,
            String transition) {
        notificationEvents.publish(
                recipientId,
                title,
                message,
                NotificationType.COMPLAINT,
                "COMPLAINT",
                complaint.getComplaintId(),
                "complaint:" + complaint.getComplaintId() + ":"
                        + transition + ":user:" + recipientId);
    }

    private ComplaintResponse toResponse(Complaint complaint) {

        return new ComplaintResponse(
                complaint.getComplaintId(),
                complaint.getJob().getJobId(),
                complaint.getReportedBy().getUserId(),
                complaint.getReportedBy().getFullName(),
                complaint.getAgainstUser().getFullName(),
                complaint.getSubject(),
                complaint.getDescription(),
                complaint.getStatus(),
                complaint.getResolutionNotes(),
                complaint.getReviewedBy() == null
                        ? null
                        : complaint.getReviewedBy().getFullName(),
                complaint.getCreatedAt(),
                complaint.getUpdatedAt()
        );
    }
}
