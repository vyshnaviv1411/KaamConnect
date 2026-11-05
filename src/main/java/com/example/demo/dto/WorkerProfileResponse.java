package com.example.demo.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.example.demo.entity.IdentityVerificationStatus;
import com.example.demo.entity.SkillVerificationStatus;

public class WorkerProfileResponse {

    private Long workerProfileId;
    private Long userId;
    private String fullName;
    private String email;
    private String phone;

    private String profession;
    private String specialization;
    private Integer experienceYears;
    private String professionalDescription;
    private String residentialAddress;
    private String city;
    private String locality;
    private String profilePhoto;

    private IdentityVerificationStatus identityVerificationStatus;
    private SkillVerificationStatus skillVerificationStatus;

    private List<WorkerSkillResponse> skills;
    private List<WorkerQualificationResponse> qualifications;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public WorkerProfileResponse() {
    }

    public WorkerProfileResponse(
            Long workerProfileId,
            Long userId,
            String fullName,
            String email,
            String phone,
            String profession,
            String specialization,
            Integer experienceYears,
            String professionalDescription,
            String residentialAddress,
            String city,
            String locality,
            String profilePhoto,
            IdentityVerificationStatus identityVerificationStatus,
            SkillVerificationStatus skillVerificationStatus,
            List<WorkerSkillResponse> skills,
            List<WorkerQualificationResponse> qualifications,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {

        this.workerProfileId = workerProfileId;
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.profession = profession;
        this.specialization = specialization;
        this.experienceYears = experienceYears;
        this.professionalDescription = professionalDescription;
        this.residentialAddress = residentialAddress;
        this.city = city;
        this.locality = locality;
        this.profilePhoto = profilePhoto;
        this.identityVerificationStatus = identityVerificationStatus;
        this.skillVerificationStatus = skillVerificationStatus;
        this.skills = skills;
        this.qualifications = qualifications;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters

    public Long getWorkerProfileId() { return workerProfileId; }
    public void setWorkerProfileId(Long workerProfileId) { this.workerProfileId = workerProfileId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getProfession() { return profession; }
    public void setProfession(String profession) { this.profession = profession; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public Integer getExperienceYears() { return experienceYears; }
    public void setExperienceYears(Integer experienceYears) { this.experienceYears = experienceYears; }

    public String getProfessionalDescription() { return professionalDescription; }
    public void setProfessionalDescription(String professionalDescription) { this.professionalDescription = professionalDescription; }

    public String getResidentialAddress() { return residentialAddress; }
    public void setResidentialAddress(String residentialAddress) { this.residentialAddress = residentialAddress; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getLocality() { return locality; }
    public void setLocality(String locality) { this.locality = locality; }

    public String getProfilePhoto() { return profilePhoto; }
    public void setProfilePhoto(String profilePhoto) { this.profilePhoto = profilePhoto; }

    public IdentityVerificationStatus getIdentityVerificationStatus() { return identityVerificationStatus; }
    public void setIdentityVerificationStatus(IdentityVerificationStatus identityVerificationStatus) { this.identityVerificationStatus = identityVerificationStatus; }

    public SkillVerificationStatus getSkillVerificationStatus() { return skillVerificationStatus; }
    public void setSkillVerificationStatus(SkillVerificationStatus skillVerificationStatus) { this.skillVerificationStatus = skillVerificationStatus; }

    public List<WorkerSkillResponse> getSkills() { return skills; }
    public void setSkills(List<WorkerSkillResponse> skills) { this.skills = skills; }

    public List<WorkerQualificationResponse> getQualifications() { return qualifications; }
    public void setQualifications(List<WorkerQualificationResponse> qualifications) { this.qualifications = qualifications; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}