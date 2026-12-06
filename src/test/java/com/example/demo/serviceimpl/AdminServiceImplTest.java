package com.example.demo.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import com.example.demo.entity.AccountStatus;
import com.example.demo.entity.BookingStatus;
import com.example.demo.entity.ComplaintStatus;
import com.example.demo.entity.OpportunityStatus;
import com.example.demo.entity.IdentityVerificationStatus;
import com.example.demo.entity.SkillVerificationStatus;
import com.example.demo.entity.WorkerTravelOriginRequestStatus;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.repository.AdminAccountActionRepository;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.ComplaintRepository;
import com.example.demo.repository.InspectionFeeConfigurationRepository;
import com.example.demo.repository.InspectionRepository;
import com.example.demo.repository.JobRepository;
import com.example.demo.repository.OpportunityRepository;
import com.example.demo.repository.QuotationRepository;
import com.example.demo.repository.ReviewRepository;
import com.example.demo.repository.SupportRequestRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.WorkerProfileRepository;
import com.example.demo.repository.WorkerTravelOriginChangeRequestRepository;
import com.example.demo.service.AdminProfilePhotoStorageService;

class AdminServiceImplTest {

    private UserRepository users;
    private AdminProfilePhotoStorageService photoStorage;
    private BookingRepository bookings;
    private OpportunityRepository opportunities;
    private ComplaintRepository complaints;
    private ReviewRepository reviews;
    private AdminServiceImpl service;

    @BeforeEach
    void setUp() {
        users = mock(UserRepository.class);
        photoStorage = mock(AdminProfilePhotoStorageService.class);
        bookings = mock(BookingRepository.class);
        opportunities = mock(OpportunityRepository.class);
        complaints = mock(ComplaintRepository.class);
        reviews = mock(ReviewRepository.class);
        service = new AdminServiceImpl(
                users,
                mock(AdminAccountActionRepository.class),
                mock(InspectionFeeConfigurationRepository.class),
                photoStorage,
                bookings,
                opportunities,
                complaints,
                reviews,
                mock(InspectionRepository.class),
                mock(QuotationRepository.class),
                mock(JobRepository.class),
                mock(WorkerProfileRepository.class),
                mock(WorkerTravelOriginChangeRequestRepository.class),
                mock(SupportRequestRepository.class));
    }

    @Test
    void dashboardStatisticsIncludeMarketplaceActivity() {
        when(users.count()).thenReturn(12L);
        when(users.countByRole(Role.CUSTOMER)).thenReturn(8L);
        when(users.countByRole(Role.WORKER)).thenReturn(3L);
        when(users.countByRole(Role.ADMIN)).thenReturn(1L);
        when(bookings.count()).thenReturn(20L);
        when(bookings.countByBookingStatus(BookingStatus.COMPLETED))
                .thenReturn(7L);
        when(opportunities.countByStatus(OpportunityStatus.OPEN))
                .thenReturn(4L);
        when(complaints.countByStatus(ComplaintStatus.OPEN))
                .thenReturn(2L);
        when(reviews.count()).thenReturn(9L);
        InspectionRepository inspections = mock(InspectionRepository.class);
        QuotationRepository quotations = mock(QuotationRepository.class);
        JobRepository jobs = mock(JobRepository.class);
        WorkerProfileRepository workerProfiles =
                mock(WorkerProfileRepository.class);
        WorkerTravelOriginChangeRequestRepository travelRequests =
                mock(WorkerTravelOriginChangeRequestRepository.class);
        SupportRequestRepository supportRequests =
                mock(SupportRequestRepository.class);
        when(inspections.count()).thenReturn(11L);
        when(inspections.countByInspectionStatusIn(
                org.mockito.ArgumentMatchers.anyCollection()))
                .thenReturn(2L);
        when(quotations.count()).thenReturn(10L);
        when(quotations.countByQuotationStatusIn(
                org.mockito.ArgumentMatchers.anyCollection()))
                .thenReturn(3L);
        when(jobs.countByJobStatusIn(org.mockito.ArgumentMatchers.anyCollection()))
                .thenReturn(6L, 9L);
        when(workerProfiles.countByIdentityVerificationStatus(
                IdentityVerificationStatus.PENDING)).thenReturn(2L);
        when(workerProfiles.countBySkillVerificationStatus(
                SkillVerificationStatus.PENDING)).thenReturn(3L);
        when(travelRequests.countByStatus(
                WorkerTravelOriginRequestStatus.PENDING)).thenReturn(4L);
        when(supportRequests.countByStatusIn(
                org.mockito.ArgumentMatchers.anyCollection())).thenReturn(5L);

        service = new AdminServiceImpl(
                users,
                mock(AdminAccountActionRepository.class),
                mock(InspectionFeeConfigurationRepository.class),
                photoStorage,
                bookings,
                opportunities,
                complaints,
                reviews,
                inspections,
                quotations,
                jobs,
                workerProfiles,
                travelRequests,
                supportRequests);

        var stats = service.getDashboardStatistics();

        assertEquals(20, stats.getTotalBookings());
        assertEquals(7, stats.getCompletedBookings());
        assertEquals(4, stats.getOpenOpportunities());
        assertEquals(2, stats.getOpenComplaints());
        assertEquals(9, stats.getTotalReviews());
        assertEquals(11, stats.getTotalInspections());
        assertEquals(10, stats.getTotalQuotations());
        assertEquals(6, stats.getActiveJobs());
        assertEquals(9, stats.getCompletedJobs());
        assertEquals(2, stats.getPendingInspections());
        assertEquals(3, stats.getPendingQuotations());
        assertEquals(2, stats.getPendingIdentityVerifications());
        assertEquals(3, stats.getPendingSkillVerifications());
        assertEquals(4, stats.getPendingTravelOriginRequests());
        assertEquals(5, stats.getOpenSupportRequests());
    }

    @Test
    void adminPhotoUploadReplacesAndRemovesOldPhotoOnlyAfterSave() {
        User admin = user(Role.ADMIN, "old-photo.jpg");
        when(users.findByEmail("admin@example.test"))
                .thenReturn(Optional.of(admin));
        when(photoStorage.store(org.mockito.ArgumentMatchers.any()))
                .thenReturn("new-photo.png");
        MockMultipartFile file = new MockMultipartFile(
                "file", "photo.png", "image/png", new byte[] {1});

        service.uploadProfilePhoto("admin@example.test", file);

        assertEquals("new-photo.png", admin.getAdminProfilePhoto());
        verify(users).saveAndFlush(admin);
        verify(photoStorage).delete("old-photo.jpg");
    }

    @Test
    void nonAdminCannotUploadAdminProfilePhoto() {
        when(users.findByEmail("customer@example.test"))
                .thenReturn(Optional.of(user(Role.CUSTOMER, null)));

        assertThrows(IllegalArgumentException.class,
                () -> service.uploadProfilePhoto(
                        "customer@example.test",
                        new MockMultipartFile(
                                "file", "photo.png", "image/png",
                                new byte[] {1})));

        verify(photoStorage, never())
                .store(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void failedAdminPhotoPersistenceDeletesTheNewFile() {
        User admin = user(Role.ADMIN, "old-photo.jpg");
        when(users.findByEmail("admin@example.test"))
                .thenReturn(Optional.of(admin));
        when(photoStorage.store(org.mockito.ArgumentMatchers.any()))
                .thenReturn("new-photo.png");
        when(users.saveAndFlush(admin))
                .thenThrow(new IllegalStateException("database failure"));

        assertThrows(IllegalStateException.class,
                () -> service.uploadProfilePhoto(
                        "admin@example.test",
                        new MockMultipartFile(
                                "file", "photo.png", "image/png",
                                new byte[] {1})));

        verify(photoStorage).delete("new-photo.png");
        verify(photoStorage, never()).delete("old-photo.jpg");
    }

    private User user(Role role, String photo) {
        User user = new User();
        user.setUserId(3L);
        user.setRole(role);
        user.setAccountStatus(AccountStatus.ACTIVE);
        user.setAdminProfilePhoto(photo);
        return user;
    }
}
