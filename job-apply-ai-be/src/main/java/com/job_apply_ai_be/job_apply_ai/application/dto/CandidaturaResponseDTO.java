package com.job_apply_ai_be.job_apply_ai.application.dto;

import com.job_apply_ai_be.job_apply_ai.application.entities.CandidaturaStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
public class CandidaturaResponseDTO {
    private UUID id;
    private UUID jobId;
    private CandidaturaStatus status;
    private ResumeContentDTO resumeContent;
    private CoverLetterContentDTO coverLetterContent;
    private List<String> atsWarnings;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
