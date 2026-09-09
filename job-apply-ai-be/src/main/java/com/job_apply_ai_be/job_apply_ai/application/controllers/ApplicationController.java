package com.job_apply_ai_be.job_apply_ai.application.controllers;

import com.job_apply_ai_be.job_apply_ai.application.dto.CandidaturaResponseDTO;
import com.job_apply_ai_be.job_apply_ai.application.services.impl.IApplicationImpl;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/application")
@RequiredArgsConstructor
@Tag(name = "Candidaturas", description = "Curriculo gerado por IA a partir do Profile e de cada Job")
public class ApplicationController {
    private final IApplicationImpl applicationService;

    /** Gera o curriculo pra essa vaga; se ja existir, sobrescreve. */
    @PostMapping("/{jobId}/generate")
    public ResponseEntity<CandidaturaResponseDTO> generate(@PathVariable UUID jobId) {
        return ResponseEntity.status(HttpStatus.OK).body(applicationService.generate(jobId));
    }

    /** Gera a carta de apresentacao pra essa vaga; se ja existir, sobrescreve. 404 se o curriculo ainda nao foi gerado. */
    @PostMapping("/{jobId}/generate-cover-letter")
    public ResponseEntity<CandidaturaResponseDTO> generateCoverLetter(@PathVariable UUID jobId) {
        return ResponseEntity.status(HttpStatus.OK).body(applicationService.generateCoverLetter(jobId));
    }

    @GetMapping("/{jobId}")
    public ResponseEntity<CandidaturaResponseDTO> findByJobId(@PathVariable UUID jobId) {
        return ResponseEntity.status(HttpStatus.OK).body(applicationService.findByJobId(jobId));
    }
}
