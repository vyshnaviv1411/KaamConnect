package com.example.demo.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.*;

@Entity
@Table(name = "worker_profiles")
public class WorkerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long workerProfileId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(length = 100)
    private String profession;

    @Column(length = 100)
    private String specialization;

    @Column
    private Integer experienceYears;

    @Column(length = 1000)
    private String professionalDescription;

    @Column(length = 255)
    private String residentialAddress;

    @Column(length = 100)
    private String city;

    @Column(length = 100)
    private String locality;

    private String profilePhoto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private IdentityVerificationStatus identityVerificationStatus =
            IdentityVerificationStatus.NOT_SUBMITTED;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private SkillVerificationStatus skillVerificationStatus =
            SkillVerificationStatus.NOT_SUBMITTED;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @OneToMany(
        mappedBy = "workerProfile",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private List<WorkerSkill> skills = new ArrayList<>();

    @OneToMany(
        mappedBy = "workerProfile",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private List<WorkerQualification> qualifications = new ArrayList<>();

    /*
     * Worker service mappings.
     *
     * No REMOVE cascade or orphanRemoval:
     * mappings must be retained for historical purposes.
     */
    @OneToMany(mappedBy = "workerProfile")
    private List<WorkerServiceMapping> serviceMappings = new ArrayList<>();

    public WorkerProfile() {
    }

    public Long getWorkerProfileId() {
        return workerProfileId;
    }

    public void setWorkerProfileId(Long workerProfileId) {
        this.workerProfileId = workerProfileId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getProfession() {
        return profession;
    }

    public void setProfession(String profession) {
        this.profession = profession;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public Integer getExperienceYears() {
        return experienceYears;
    }

    public void setExperienceYears(Integer experienceYears) {
        this.experienceYears = experienceYears;
    }

    public String getProfessionalDescription() {
        return professionalDescription;
    }

    public void setProfessionalDescription(String professionalDescription) {
        this.professionalDescription = professionalDescription;
    }

    public String getResidentialAddress() {
        return residentialAddress;
    }

    public void setResidentialAddress(String residentialAddress) {
        this.residentialAddress = residentialAddress;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getLocality() {
        return locality;
    }

    public void setLocality(String locality) {
        this.locality = locality;
    }

    public String getProfilePhoto() {
        return profilePhoto;
    }

    public void setProfilePhoto(String profilePhoto) {
        this.profilePhoto = profilePhoto;
    }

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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public List<WorkerSkill> getSkills() {
        return skills;
    }

    public List<WorkerQualification> getQualifications() {
        return qualifications;
    }

    public List<WorkerServiceMapping> getServiceMappings() {
        return serviceMappings;
    }

    public void addSkill(WorkerSkill skill) {
        skills.add(skill);
        skill.setWorkerProfile(this);
    }

    public void addQualification(WorkerQualification qualification) {
        qualifications.add(qualification);
        qualification.setWorkerProfile(this);
    }

    public void addServiceMapping(WorkerServiceMapping mapping) {
        serviceMappings.add(mapping);
        mapping.setWorkerProfile(this);
    }
}