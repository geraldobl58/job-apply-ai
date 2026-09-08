package com.job_apply_ai_be.job_apply_ai.job.dto;

/**
 * Resumo de um recalculo manual de remoteEligibleLatam (POST /api/v1/job/reprocess-region).
 *
 * @param updated quantas vagas tiveram o remoteEligibleLatam recalculado
 */
public record RegionReprocessResultDTO(int updated) {
}
