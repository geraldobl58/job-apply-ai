package com.job_apply_ai_be.job_apply_ai.job.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class MatchRuleResponseDTO {
    private UUID id;
    private Integer thresholdPercentage;
    private LocalDateTime updatedAt;
}
