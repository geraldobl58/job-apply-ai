package com.job_apply_ai_be.job_apply_ai.application.services.impl;

import com.job_apply_ai_be.job_apply_ai.application.dto.ApproveBatchRequestDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.BatchApprovalResultDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.CandidaturaResponseDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.CandidaturaSearchParamsDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.DocxFileDTO;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface IApplicationImpl {

    /** Gera (ou regenera, sobrescrevendo) o curriculo da vaga. 404 se a Job ou o Profile nao existirem. */
    CandidaturaResponseDTO generate(UUID jobId);

    /** Gera (ou regenera, sobrescrevendo) a carta de apresentacao. 404 se a Candidatura (curriculo) ainda nao existir. */
    CandidaturaResponseDTO generateCoverLetter(UUID jobId);

    /** 404 se a vaga ainda nao tem Candidatura gerada. */
    CandidaturaResponseDTO findByJobId(UUID jobId);

    /** Move GERADA -> AGUARDANDO_APROVACAO. 404 sem Candidatura, 409 se o status atual nao for GERADA. */
    CandidaturaResponseDTO submit(UUID jobId);

    /** Move AGUARDANDO_APROVACAO -> APROVADA. 404 sem Candidatura, 409 se o status atual nao for AGUARDANDO_APROVACAO. */
    CandidaturaResponseDTO approve(UUID jobId);

    /** Move qualquer status atual -> DESCARTADA, sem checar precondicao. 404 sem Candidatura. */
    CandidaturaResponseDTO discard(UUID jobId);

    /** Tenta aprovar cada jobId da lista; best-effort, um item invalido nao aborta os demais. */
    BatchApprovalResultDTO approveBatch(ApproveBatchRequestDTO request);

    /** Lista as Candidaturas paginadas; status == null devolve todas, senao filtra por esse status. */
    Page<CandidaturaResponseDTO> findAll(CandidaturaSearchParamsDTO params);

    /** Gera o .docx do curriculo. 404 sem Candidatura. */
    DocxFileDTO resumeDocx(UUID jobId);

    /** Gera o .docx da carta de apresentacao. 404 sem Candidatura ou se a carta ainda nao foi gerada. */
    DocxFileDTO coverLetterDocx(UUID jobId);
}
