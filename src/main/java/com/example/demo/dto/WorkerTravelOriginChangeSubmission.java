package com.example.demo.dto;

import jakarta.validation.constraints.NotNull;

public class WorkerTravelOriginChangeSubmission
        extends WorkerTravelOriginRequest {

    @NotNull
    private Long proofDocumentId;

    private String explanation;

    public Long getProofDocumentId() {
        return proofDocumentId;
    }

    public void setProofDocumentId(Long proofDocumentId) {
        this.proofDocumentId = proofDocumentId;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }
}
