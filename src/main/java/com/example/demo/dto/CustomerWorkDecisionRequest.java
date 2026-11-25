package com.example.demo.dto;

import com.example.demo.entity.CustomerWorkDecision;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CustomerWorkDecisionRequest {

    @NotNull(message = "Decision is required")
    private CustomerWorkDecision decision;

    @Size(max = 500, message = "Issue description cannot exceed 500 characters")
    private String issueDescription;

    public CustomerWorkDecision getDecision() {
        return decision;
    }

    public void setDecision(CustomerWorkDecision decision) {
        this.decision = decision;
    }

    public String getIssueDescription() {
        return issueDescription;
    }

    public void setIssueDescription(String issueDescription) {
        this.issueDescription = issueDescription;
    }
}