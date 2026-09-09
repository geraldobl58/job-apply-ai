package com.job_apply_ai_be.job_apply_ai.application.dto;

/**
 * Campos permitidos pra ordenar GET /api/v1/application (SPEC 11). Travado
 * nesse enum em vez de aceitar nome de propriedade livre na query string.
 */
public enum JobApplicationSortField {
    CREATED_AT,
    UPDATED_AT,
    STATUS
}
