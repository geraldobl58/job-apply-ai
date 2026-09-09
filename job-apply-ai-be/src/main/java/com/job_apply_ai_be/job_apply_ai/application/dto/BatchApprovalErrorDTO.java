package com.job_apply_ai_be.job_apply_ai.application.dto;

import java.util.UUID;

public record BatchApprovalErrorDTO(
        UUID jobId,
        String reason
) {
}
