package com.job_apply_ai_be.job_apply_ai.mockinterview.services.impl;

import com.job_apply_ai_be.job_apply_ai.job.entities.Job;
import com.job_apply_ai_be.job_apply_ai.mockinterview.dto.MockInterviewQuestionDTO;

import java.util.List;

public interface IMockInterviewGenerationImpl {

    /** Chama a OpenAI e devolve as 5 perguntas geradas. Lanca AiGenerationException se falhar. */
    List<String> generateQuestions(Job job);

    /** Chama a OpenAI e devolve o feedback textual pra cada resposta, na mesma ordem recebida. */
    List<String> generateFeedback(List<MockInterviewQuestionDTO> answered);
}
