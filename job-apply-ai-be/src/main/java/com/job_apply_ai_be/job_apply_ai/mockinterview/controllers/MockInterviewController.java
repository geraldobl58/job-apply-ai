package com.job_apply_ai_be.job_apply_ai.mockinterview.controllers;

import com.job_apply_ai_be.job_apply_ai.mockinterview.dto.AnswerMockInterviewRequestDTO;
import com.job_apply_ai_be.job_apply_ai.mockinterview.dto.MockInterviewSessionResponseDTO;
import com.job_apply_ai_be.job_apply_ai.mockinterview.services.impl.IMockInterviewImpl;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/mock-interview")
@RequiredArgsConstructor
@Tag(name = "Mock Interview", description = "Pratica de entrevista via IA (OpenAI), contextualizada por uma vaga")
public class MockInterviewController {
    private final IMockInterviewImpl mockInterviewService;

    /** Gera 5 perguntas a partir da vaga e cria uma nova sessao. Varias sessoes por vaga sao permitidas. */
    @PostMapping("/{jobId}/start")
    public ResponseEntity<MockInterviewSessionResponseDTO> start(@PathVariable UUID jobId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mockInterviewService.start(jobId));
    }

    /** Lista todas as sessoes daquela vaga, mais recente primeiro. */
    @GetMapping("/{jobId}")
    public ResponseEntity<List<MockInterviewSessionResponseDTO>> findByJobId(@PathVariable UUID jobId) {
        return ResponseEntity.status(HttpStatus.OK).body(mockInterviewService.findByJobId(jobId));
    }

    @GetMapping("/session/{sessionId}")
    public ResponseEntity<MockInterviewSessionResponseDTO> findById(@PathVariable UUID sessionId) {
        return ResponseEntity.status(HttpStatus.OK).body(mockInterviewService.findById(sessionId));
    }

    /** Recebe as 5 respostas de uma vez, gera feedback e marca a sessao como COMPLETED. 409 se ja nao estiver IN_PROGRESS. */
    @PostMapping("/session/{sessionId}/answer")
    public ResponseEntity<MockInterviewSessionResponseDTO> answer(
            @PathVariable UUID sessionId,
            @Valid @RequestBody AnswerMockInterviewRequestDTO request) {
        return ResponseEntity.status(HttpStatus.OK).body(mockInterviewService.answer(sessionId, request));
    }
}
