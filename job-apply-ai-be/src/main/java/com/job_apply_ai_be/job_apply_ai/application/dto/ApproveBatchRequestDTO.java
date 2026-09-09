package com.job_apply_ai_be.job_apply_ai.application.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.UUID;

public record ApproveBatchRequestDTO(
        @NotEmpty List<UUID> jobIds
) {
}
