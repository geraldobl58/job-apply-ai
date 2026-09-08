package com.job_apply_ai_be.job_apply_ai.job.services.impl;

import com.job_apply_ai_be.job_apply_ai.job.dto.JobRequestDTO;
import com.job_apply_ai_be.job_apply_ai.job.dto.JobResponseDTO;
import com.job_apply_ai_be.job_apply_ai.job.dto.MatchResultDTO;

import java.util.List;
import java.util.UUID;

public interface IJobImpl {
    JobResponseDTO create(JobRequestDTO request);

    /** minScore ausente usa o limiar atual do MatchRule; presente, usa o valor informado. */
    List<JobResponseDTO> findAll(Integer minScore);
    JobResponseDTO findById(UUID id);
    List<JobResponseDTO> findSaved();
    JobResponseDTO update(UUID id, JobRequestDTO request);
    JobResponseDTO toggleSaved(UUID id);
    void delete(UUID id);

    /** Recalcula o matchScore de todas as vagas existentes (uso: depois de editar o Profile). */
    MatchResultDTO recalculateScores();
}
