package com.example.demo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "worker_qualifications")
public class WorkerQualification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long qualificationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "worker_profile_id", nullable = false)
    private WorkerProfile workerProfile;

    @Column(nullable = false, length = 150)
    private String qualificationName;

    @Column(length = 150)
    private String issuingOrganization;

    private Integer yearObtained;

    @Column(length = 255)
    private String certificateReference;

    public WorkerQualification() {
    }

    public Long getQualificationId() {
        return qualificationId;
    }

    public void setQualificationId(Long qualificationId) {
        this.qualificationId = qualificationId;
    }

    public WorkerProfile getWorkerProfile() {
        return workerProfile;
    }

    public void setWorkerProfile(WorkerProfile workerProfile) {
        this.workerProfile = workerProfile;
    }

    public String getQualificationName() {
        return qualificationName;
    }

    public void setQualificationName(String qualificationName) {
        this.qualificationName = qualificationName;
    }

    public String getIssuingOrganization() {
        return issuingOrganization;
    }

    public void setIssuingOrganization(String issuingOrganization) {
        this.issuingOrganization = issuingOrganization;
    }

    public Integer getYearObtained() {
        return yearObtained;
    }

    public void setYearObtained(Integer yearObtained) {
        this.yearObtained = yearObtained;
    }

    public String getCertificateReference() {
        return certificateReference;
    }

    public void setCertificateReference(String certificateReference) {
        this.certificateReference = certificateReference;
    }
}