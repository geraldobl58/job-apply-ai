package com.job_apply_ai_be.job_apply_ai.job.services.impl;

import com.job_apply_ai_be.job_apply_ai.job.dto.JobRequestDTO;
import com.job_apply_ai_be.job_apply_ai.job.dto.JobResponseDTO;
import com.job_apply_ai_be.job_apply_ai.job.dto.JobSearchParamsDTO;
import com.job_apply_ai_be.job_apply_ai.job.dto.MatchResultDTO;
import com.job_apply_ai_be.job_apply_ai.job.dto.RegionReprocessResultDTO;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface IJobImpl {
    JobResponseDTO create(JobRequestDTO request);

    /**
     * minScore ausente usa o limiar atual do MatchRule; presente, usa o valor informado.
     * remoteOnly=true so retorna vagas com remoteEligibleLatam = true. saved=true substitui
     * o antigo endpoint /saved (SPEC 11).
     */
    Page<JobResponseDTO> findAll(JobSearchParamsDTO params);
    JobResponseDTO findById(UUID id);
    JobResponseDTO update(UUID id, JobRequestDTO request);
    JobResponseDTO toggleSaved(UUID id);
    void delete(UUID id);

    /** Recalcula o matchScore de todas as vagas existentes (uso: depois de editar o Profile). */
    MatchResultDTO recalculateScores();

    /** Recalcula o remoteEligibleLatam de todas as vagas existentes, a partir do que ja esta salvo. */
    RegionReprocessResultDTO reprocessRegion();
}
