package com.job_apply_ai_be.job_apply_ai.application.dto;

import java.util.List;
import java.util.UUID;

public record BatchApprovalResultDTO(
        List<UUID> approved,
        List<BatchApprovalErrorDTO> failed
) {
}
