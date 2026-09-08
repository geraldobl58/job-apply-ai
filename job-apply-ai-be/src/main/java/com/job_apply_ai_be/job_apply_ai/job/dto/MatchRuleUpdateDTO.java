package com.job_apply_ai_be.job_apply_ai.job.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MatchRuleUpdateDTO {
    @NotNull(message = "Threshold percentage is required")
    @Min(value = 0, message = "Threshold percentage must be at least 0")
    @Max(value = 100, message = "Threshold percentage must be at most 100")
    private Integer thresholdPercentage;
}
