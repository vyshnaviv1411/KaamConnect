package com.example.demo.dto;

public class WorkerQualificationResponse {

    private Long qualificationId;
    private String qualificationName;
    private String issuingOrganization;
    private Integer yearObtained;
    private String certificateReference;

    public WorkerQualificationResponse(
            Long qualificationId,
            String qualificationName,
            String issuingOrganization,
            Integer yearObtained,
            String certificateReference) {
        this.qualificationId = qualificationId;
        this.qualificationName = qualificationName;
        this.issuingOrganization = issuingOrganization;
        this.yearObtained = yearObtained;
        this.certificateReference = certificateReference;
    }

    public Long getQualificationId() { return qualificationId; }
    public String getQualificationName() { return qualificationName; }
    public String getIssuingOrganization() { return issuingOrganization; }
    public Integer getYearObtained() { return yearObtained; }
    public String getCertificateReference() { return certificateReference; }
}