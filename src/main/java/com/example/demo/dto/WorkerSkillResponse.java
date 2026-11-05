package com.example.demo.dto;

public class WorkerSkillResponse {

    private Long skillId;
    private String skillName;
    private String description;
    private Integer experienceYears;

    public WorkerSkillResponse(
            Long skillId,
            String skillName,
            String description,
            Integer experienceYears) {
        this.skillId = skillId;
        this.skillName = skillName;
        this.description = description;
        this.experienceYears = experienceYears;
    }

    public Long getSkillId() { return skillId; }
    public String getSkillName() { return skillName; }
    public String getDescription() { return description; }
    public Integer getExperienceYears() { return experienceYears; }
}