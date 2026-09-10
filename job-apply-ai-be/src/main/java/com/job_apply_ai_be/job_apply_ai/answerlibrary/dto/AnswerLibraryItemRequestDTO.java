package com.job_apply_ai_be.job_apply_ai.answerlibrary.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AnswerLibraryItemRequestDTO {
    @NotBlank(message = "Question is required")
    private String question;

    @NotBlank(message = "Answer is required")
    private String answer;
}
