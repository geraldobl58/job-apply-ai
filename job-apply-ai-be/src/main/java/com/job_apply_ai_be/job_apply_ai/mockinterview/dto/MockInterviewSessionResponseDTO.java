package com.job_apply_ai_be.job_apply_ai.mockinterview.dto;

import com.job_apply_ai_be.job_apply_ai.mockinterview.entities.MockInterviewSessionStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
public class MockInterviewSessionResponseDTO {
    private UUID id;
    private UUID jobId;
    private MockInterviewSessionStatus status;
    private List<MockInterviewQuestionDTO> questions;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
