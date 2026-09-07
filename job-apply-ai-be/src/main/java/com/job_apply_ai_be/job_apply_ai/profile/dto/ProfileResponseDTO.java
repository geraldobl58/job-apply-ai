package com.job_apply_ai_be.job_apply_ai.profile.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
public class ProfileResponseDTO {
    private UUID id;
    private String name;
    private String email;
    private String headline;
    private String location;
    private String phone;
    private String linkedinUrl;
    private String githubUrl;
    private String portfolioUrl;
    private String description;
    private List<String> skills;
    private List<ExperienceResponseDTO> experiences;
    private List<EducationResponseDTO> educations;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
