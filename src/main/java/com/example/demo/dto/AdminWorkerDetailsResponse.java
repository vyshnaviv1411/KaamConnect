package com.example.demo.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.example.demo.entity.AccountStatus;
import com.example.demo.entity.IdentityVerificationStatus;
import com.example.demo.entity.SkillVerificationStatus;

public class AdminWorkerDetailsResponse {

    private Long userId;
    private String fullName;
    private String email;
    private String phone;
    private AccountStatus accountStatus;
    private LocalDateTime registeredAt;

    private boolean profileExists;

    private String profession;
    private String specialization;
    private Integer experienceYears;
    private String professionalDescription;
    private String city;
    private String locality;

    private IdentityVerificationStatus identityVerificationStatus;
    private SkillVerificationStatus skillVerificationStatus;

    private List<AdminWorkerSkillResponse> skills;
    private List<AdminWorkerQualificationResponse> qualifications;
    private List<AdminWorkerPortfolioResponse> portfolio;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public AccountStatus getAccountStatus() { return accountStatus; }
    public void setAccountStatus(AccountStatus accountStatus) {
        this.accountStatus = accountStatus;
    }

    public LocalDateTime getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(LocalDateTime registeredAt) {
        this.registeredAt = registeredAt;
    }

    public boolean isProfileExists() { return profileExists; }
    public void setProfileExists(boolean profileExists) {
        this.profileExists = profileExists;
    }

    public String getProfession() { return profession; }
    public void setProfession(String profession) { this.profession = profession; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public Integer getExperienceYears() { return experienceYears; }
    public void setExperienceYears(Integer experienceYears) {
        this.experienceYears = experienceYears;
    }

    public String getProfessionalDescription() { return professionalDescription; }
    public void setProfessionalDescription(String professionalDescription) {
        this.professionalDescription = professionalDescription;
    }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getLocality() { return locality; }
    public void setLocality(String locality) { this.locality = locality; }

    public IdentityVerificationStatus getIdentityVerificationStatus() {
        return identityVerificationStatus;
    }

    public void setIdentityVerificationStatus(
            IdentityVerificationStatus identityVerificationStatus) {
        this.identityVerificationStatus = identityVerificationStatus;
    }

    public SkillVerificationStatus getSkillVerificationStatus() {
        return skillVerificationStatus;
    }

    public void setSkillVerificationStatus(
            SkillVerificationStatus skillVerificationStatus) {
        this.skillVerificationStatus = skillVerificationStatus;
    }

    public List<AdminWorkerSkillResponse> getSkills() { return skills; }
    public void setSkills(List<AdminWorkerSkillResponse> skills) {
        this.skills = skills;
    }

    public List<AdminWorkerQualificationResponse> getQualifications() {
        return qualifications;
    }

    public void setQualifications(
            List<AdminWorkerQualificationResponse> qualifications) {
        this.qualifications = qualifications;
    }

    public List<AdminWorkerPortfolioResponse> getPortfolio() {
        return portfolio;
    }

    public void setPortfolio(List<AdminWorkerPortfolioResponse> portfolio) {
        this.portfolio = portfolio;
    }
}