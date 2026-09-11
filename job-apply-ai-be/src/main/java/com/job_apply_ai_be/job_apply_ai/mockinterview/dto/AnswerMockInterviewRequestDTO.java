package com.job_apply_ai_be.job_apply_ai.mockinterview.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record AnswerMockInterviewRequestDTO(
        @NotNull
        @Size(min = 5, max = 5, message = "Exactly 5 answers are required")
        List<@NotBlank String> answers
) {
}
