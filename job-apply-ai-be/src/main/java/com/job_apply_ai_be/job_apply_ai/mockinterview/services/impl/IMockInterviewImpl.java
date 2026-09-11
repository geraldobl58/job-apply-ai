package com.job_apply_ai_be.job_apply_ai.mockinterview.services.impl;

import com.job_apply_ai_be.job_apply_ai.mockinterview.dto.AnswerMockInterviewRequestDTO;
import com.job_apply_ai_be.job_apply_ai.mockinterview.dto.MockInterviewSessionResponseDTO;

import java.util.List;
import java.util.UUID;

public interface IMockInterviewImpl {

    /** Gera 5 perguntas a partir da vaga e cria uma nova sessao IN_PROGRESS. 404 se a Job nao existir. */
    MockInterviewSessionResponseDTO start(UUID jobId);

    /** Preenche as 5 respostas, gera feedback e marca COMPLETED. 404 sem sessao, 409 se ja nao estiver IN_PROGRESS. */
    MockInterviewSessionResponseDTO answer(UUID sessionId, AnswerMockInterviewRequestDTO request);

    /** 404 se a sessao nao existir. */
    MockInterviewSessionResponseDTO findById(UUID sessionId);

    /** Lista todas as sessoes daquela vaga, mais recente primeiro. Lista vazia se nao houver nenhuma. */
    List<MockInterviewSessionResponseDTO> findByJobId(UUID jobId);
}
