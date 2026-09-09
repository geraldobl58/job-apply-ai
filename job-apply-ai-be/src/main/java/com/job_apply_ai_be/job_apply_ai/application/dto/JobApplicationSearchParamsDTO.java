package com.job_apply_ai_be.job_apply_ai.application.dto;

import com.job_apply_ai_be.job_apply_ai.application.entities.JobApplicationStatus;
import org.springframework.data.domain.Sort;

/** Filtro + paginacao de GET /api/v1/application (SPEC 11). */
public record JobApplicationSearchParamsDTO(
        JobApplicationStatus status,
        int page,
        int size,
        JobApplicationSortField sortBy,
        Sort.Direction direction
) {
}
