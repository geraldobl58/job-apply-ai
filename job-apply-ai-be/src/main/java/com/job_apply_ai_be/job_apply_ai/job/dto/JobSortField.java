package com.job_apply_ai_be.job_apply_ai.job.dto;

/**
 * Campos permitidos pra ordenar GET /api/v1/job (SPEC 11). Travado nesse enum
 * em vez de aceitar nome de propriedade livre na query string — evita 500 por
 * PropertyReferenceException se o client mandar um campo que nao existe.
 */
public enum JobSortField {
    CREATED_AT,
    MATCH_SCORE,
    POSTED_AT,
    TITLE
}
