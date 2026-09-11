package com.job_apply_ai_be.job_apply_ai.mockinterview.dto;

/** Item da lista serializada em MockInterviewSession.questionsContent. */
public record MockInterviewQuestionDTO(String question, String answer, String feedback) {
}
