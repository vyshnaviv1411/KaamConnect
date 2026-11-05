package com.example.demo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class WorkerQualificationRequest {

    @NotBlank(message = "Qualification name is required")
    @Size(max = 150)
    private String qualificationName;

    @Size(max = 150)
    private String issuingOrganization;

    @Min(1950)
    @Max(2100)
    private Integer yearObtained;

    @Size(max = 255)
    private String certificateReference;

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