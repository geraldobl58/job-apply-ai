package com.job_apply_ai_be.job_apply_ai.application.services.impl;

import com.job_apply_ai_be.job_apply_ai.application.dto.CandidaturaResponseDTO;

import java.util.UUID;

public interface IApplicationImpl {

    /** Gera (ou regenera, sobrescrevendo) o curriculo da vaga. 404 se a Job ou o Profile nao existirem. */
    CandidaturaResponseDTO generate(UUID jobId);

    /** Gera (ou regenera, sobrescrevendo) a carta de apresentacao. 404 se a Candidatura (curriculo) ainda nao existir. */
    CandidaturaResponseDTO generateCoverLetter(UUID jobId);

    /** 404 se a vaga ainda nao tem Candidatura gerada. */
    CandidaturaResponseDTO findByJobId(UUID jobId);
}
