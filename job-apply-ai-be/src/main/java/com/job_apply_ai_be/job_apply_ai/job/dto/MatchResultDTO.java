package com.job_apply_ai_be.job_apply_ai.job.dto;

/**
 * Resumo de um recalculo manual de matchScore (POST /api/v1/job/match).
 *
 * @param updated quantas vagas tiveram o matchScore recalculado
 */
public record MatchResultDTO(int updated) {
}
