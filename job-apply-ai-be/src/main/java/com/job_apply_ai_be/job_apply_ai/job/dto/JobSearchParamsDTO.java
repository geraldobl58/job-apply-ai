package com.job_apply_ai_be.job_apply_ai.job.dto;

import com.job_apply_ai_be.job_apply_ai.common.enums.JobSource;
import com.job_apply_ai_be.job_apply_ai.common.enums.WorkMode;
import org.springframework.data.domain.Sort;

/**
 * Filtros + paginacao de GET /api/v1/job (SPEC 11). Agrupados aqui porque a
 * lista de parametros soltos ja tinha passado de 2 (minScore, remoteOnly) pra
 * quase 10.
 */
public record JobSearchParamsDTO(
        Integer minScore,
        Boolean remoteOnly,
        Boolean saved,
        String company,
        String location,
        JobSource source,
        WorkMode workMode,
        int page,
        int size,
        JobSortField sortBy,
        Sort.Direction direction
) {
}
