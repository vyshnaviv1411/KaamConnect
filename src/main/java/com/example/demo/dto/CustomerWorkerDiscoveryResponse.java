package com.example.demo.dto;

import com.example.demo.entity.IdentityVerificationStatus;
import com.example.demo.entity.SkillVerificationStatus;
import java.math.BigDecimal;
public class CustomerWorkerDiscoveryResponse {

    private Long workerProfileId;

    private String workerName;

    private String profession;

    private String specialization;

    private Integer experienceYears;

    private String professionalDescription;

    private String profilePhoto;

    private IdentityVerificationStatus identityVerificationStatus;

    private SkillVerificationStatus skillVerificationStatus;

    private Long categoryId;

    private String categoryName;

    private Long specialisationId;

    private String specialisationName;

    private String matchedLocality;

    private String matchedCity;

    private String matchedState;

    private String matchedPincode;

    private WorkerDailySlotsResponse dailyAvailability;
    private BigDecimal roadDistanceKm;

    private String distanceCategory;
    public CustomerWorkerDiscoveryResponse(
            Long workerProfileId,
            String workerName,
            String profession,
            String specialization,
            Integer experienceYears,
            String professionalDescription,
            String profilePhoto,
            IdentityVerificationStatus identityVerificationStatus,
            SkillVerificationStatus skillVerificationStatus,
            Long categoryId,
            String categoryName,
            Long specialisationId,
            String specialisationName,
            String matchedLocality,
            String matchedCity,
            String matchedState,
            String matchedPincode,
            WorkerDailySlotsResponse dailyAvailability,
            BigDecimal roadDistanceKm,
            String distanceCategory) {

        this.workerProfileId = workerProfileId;
        this.workerName = workerName;
        this.profession = profession;
        this.specialization = specialization;
        this.experienceYears = experienceYears;
        this.professionalDescription = professionalDescription;
        this.profilePhoto = profilePhoto;
        this.identityVerificationStatus = identityVerificationStatus;
        this.skillVerificationStatus = skillVerificationStatus;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.specialisationId = specialisationId;
        this.specialisationName = specialisationName;
        this.matchedLocality = matchedLocality;
        this.matchedCity = matchedCity;
        this.matchedState = matchedState;
        this.matchedPincode = matchedPincode;
        this.dailyAvailability = dailyAvailability;
        this.roadDistanceKm = roadDistanceKm;
        this.distanceCategory = distanceCategory;}

    public BigDecimal getRoadDistanceKm() {
        return roadDistanceKm;
    }

    public String getDistanceCategory() {
        return distanceCategory;
    }
    
    public Long getWorkerProfileId() {
        return workerProfileId;
    }

    public String getWorkerName() {
        return workerName;
    }

    public String getProfession() {
        return profession;
    }

    public String getSpecialization() {
        return specialization;
    }

    public Integer getExperienceYears() {
        return experienceYears;
    }

    public String getProfessionalDescription() {
        return professionalDescription;
    }

    public String getProfilePhoto() {
        return profilePhoto;
    }

    public IdentityVerificationStatus getIdentityVerificationStatus() {
        return identityVerificationStatus;
    }

    public SkillVerificationStatus getSkillVerificationStatus() {
        return skillVerificationStatus;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public Long getSpecialisationId() {
        return specialisationId;
    }

    public String getSpecialisationName() {
        return specialisationName;
    }

    public String getMatchedLocality() {
        return matchedLocality;
    }

    public String getMatchedCity() {
        return matchedCity;
    }

    public String getMatchedState() {
        return matchedState;
    }

    public String getMatchedPincode() {
        return matchedPincode;
    }

    public WorkerDailySlotsResponse getDailyAvailability() {
        return dailyAvailability;
    }
}