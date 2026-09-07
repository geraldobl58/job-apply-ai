package com.job_apply_ai_be.job_apply_ai.profile.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class EducationResponseDTO {
    private UUID id;
    private String institution;
    private String degree;
    private String fieldOfStudy;
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean inProgress;
    private String description;
}
