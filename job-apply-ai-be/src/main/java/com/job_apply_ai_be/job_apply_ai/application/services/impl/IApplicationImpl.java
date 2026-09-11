package com.job_apply_ai_be.job_apply_ai.application.services.impl;

import com.job_apply_ai_be.job_apply_ai.application.dto.ApproveBatchRequestDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.BatchApprovalResultDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.DocxFileDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.JobApplicationResponseDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.JobApplicationSearchParamsDTO;
import com.job_apply_ai_be.job_apply_ai.common.enums.Language;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface IApplicationImpl {

    /** Gera (ou regenera, sobrescrevendo) o curriculo da vaga. 404 se a Job ou o Profile nao existirem. */
    JobApplicationResponseDTO generate(UUID jobId);

    /** Gera (ou regenera, sobrescrevendo) a carta de apresentacao. 404 se a JobApplication (curriculo) ainda nao existir. */
    JobApplicationResponseDTO generateCoverLetter(UUID jobId);

    /** 404 se a vaga ainda nao tem JobApplication gerada. */
    JobApplicationResponseDTO findByJobId(UUID jobId);

    /** Move GENERATED -> AWAITING_APPROVAL. 404 sem JobApplication, 409 se o status atual nao for GENERATED. */
    JobApplicationResponseDTO submit(UUID jobId);

    /** Move AWAITING_APPROVAL -> APPROVED. 404 sem JobApplication, 409 se o status atual nao for AWAITING_APPROVAL. */
    JobApplicationResponseDTO approve(UUID jobId);

    /** Move qualquer status atual -> DISCARDED, sem checar precondicao. 404 sem JobApplication. */
    JobApplicationResponseDTO discard(UUID jobId);

    /** Move APPROVED -> SENT, preenche sentAt. 404 sem JobApplication, 409 se o status atual nao for APPROVED. */
    JobApplicationResponseDTO markSent(UUID jobId);

    /** Move SENT -> RESPONDED, preenche respondedAt. 404 sem JobApplication, 409 se o status atual nao for SENT. */
    JobApplicationResponseDTO markResponded(UUID jobId);

    /** Tenta aprovar cada jobId da lista; best-effort, um item invalido nao aborta os demais. */
    BatchApprovalResultDTO approveBatch(ApproveBatchRequestDTO request);

    /** Lista as JobApplications paginadas; status == null devolve todas, senao filtra por esse status. */
    Page<JobApplicationResponseDTO> findAll(JobApplicationSearchParamsDTO params);

    /** Gera o .docx do curriculo no idioma pedido. 404 sem JobApplication ou se esse idioma ainda nao foi gerado. */
    DocxFileDTO resumeDocx(UUID jobId, Language language);

    /** Gera o .docx da carta de apresentacao no idioma pedido. 404 sem JobApplication ou se a carta nesse idioma ainda nao foi gerada. */
    DocxFileDTO coverLetterDocx(UUID jobId, Language language);
}
