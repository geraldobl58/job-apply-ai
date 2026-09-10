package com.job_apply_ai_be.job_apply_ai.answerlibrary.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class AnswerLibraryItemResponseDTO {
    private UUID id;
    private String question;
    private String answer;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
