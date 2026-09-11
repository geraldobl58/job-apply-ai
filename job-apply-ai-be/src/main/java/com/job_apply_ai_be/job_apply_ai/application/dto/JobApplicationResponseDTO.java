package com.job_apply_ai_be.job_apply_ai.application.dto;

import com.job_apply_ai_be.job_apply_ai.application.entities.JobApplicationStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
public class JobApplicationResponseDTO {
    private UUID id;
    private UUID jobId;
    private JobApplicationStatus status;
    private ResumeContentDTO resumeContentPt;
    private ResumeContentDTO resumeContentEn;
    private CoverLetterContentDTO coverLetterContentPt;
    private CoverLetterContentDTO coverLetterContentEn;
    private List<String> atsWarnings;
    private LocalDateTime sentAt;
    private LocalDateTime respondedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
