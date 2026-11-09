package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class InspectionRequest {

    @NotBlank(message = "Inspection findings are required")
    @Size(max = 3000, message = "Findings cannot exceed 3000 characters")
    private String inspectionFindings;

    @NotBlank(message = "Diagnosis is required")
    @Size(max = 2000, message = "Diagnosis cannot exceed 2000 characters")
    private String diagnosis;

    @NotBlank(message = "Recommended work is required")
    @Size(max = 2000, message = "Recommended work cannot exceed 2000 characters")
    private String recommendedWork;

    @Size(max = 2000, message = "Additional notes cannot exceed 2000 characters")
    private String additionalNotes;

    public String getInspectionFindings() {
        return inspectionFindings;
    }

    public void setInspectionFindings(String inspectionFindings) {
        this.inspectionFindings = inspectionFindings;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getRecommendedWork() {
        return recommendedWork;
    }

    public void setRecommendedWork(String recommendedWork) {
        this.recommendedWork = recommendedWork;
    }

    public String getAdditionalNotes() {
        return additionalNotes;
    }

    public void setAdditionalNotes(String additionalNotes) {
        this.additionalNotes = additionalNotes;
    }
}