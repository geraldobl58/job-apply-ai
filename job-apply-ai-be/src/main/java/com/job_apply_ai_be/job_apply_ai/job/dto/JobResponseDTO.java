package com.job_apply_ai_be.job_apply_ai.job.dto;

import com.job_apply_ai_be.job_apply_ai.common.enums.JobSource;
import com.job_apply_ai_be.job_apply_ai.common.enums.WorkMode;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class JobResponseDTO {
    private UUID id;
    private String title;
    private String company;
    private String description;
    private String url;
    private JobSource source;
    private String externalId;
    private String location;
    private WorkMode workMode;
    private LocalDate postedAt;
    private Double matchScore;
    private Boolean remoteEligibleLatam;
    private boolean saved;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
