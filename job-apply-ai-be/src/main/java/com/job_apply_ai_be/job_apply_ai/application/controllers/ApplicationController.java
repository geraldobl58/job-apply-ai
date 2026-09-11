package com.job_apply_ai_be.job_apply_ai.application.controllers;

import com.job_apply_ai_be.job_apply_ai.application.dto.ApproveBatchRequestDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.BatchApprovalResultDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.DocxFileDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.JobApplicationResponseDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.JobApplicationSearchParamsDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.JobApplicationSortField;
import com.job_apply_ai_be.job_apply_ai.application.entities.JobApplicationStatus;
import com.job_apply_ai_be.job_apply_ai.application.services.impl.IApplicationImpl;
import com.job_apply_ai_be.job_apply_ai.common.enums.Language;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
    public ResponseEntity<JobApplicationResponseDTO> generate(@PathVariable UUID jobId) {
        return ResponseEntity.status(HttpStatus.OK).body(applicationService.generate(jobId));
    }

    /** Gera a carta de apresentacao pra essa vaga; se ja existir, sobrescreve. 404 se o curriculo ainda nao foi gerado. */
    @PostMapping("/{jobId}/generate-cover-letter")
    public ResponseEntity<JobApplicationResponseDTO> generateCoverLetter(@PathVariable UUID jobId) {
        return ResponseEntity.status(HttpStatus.OK).body(applicationService.generateCoverLetter(jobId));
    }

    @GetMapping("/{jobId}")
    public ResponseEntity<JobApplicationResponseDTO> findByJobId(@PathVariable UUID jobId) {
        return ResponseEntity.status(HttpStatus.OK).body(applicationService.findByJobId(jobId));
    }

    /** Move GENERATED -> AWAITING_APPROVAL. 409 se o status atual nao for GENERATED. */
    @PostMapping("/{jobId}/submit")
    public ResponseEntity<JobApplicationResponseDTO> submit(@PathVariable UUID jobId) {
        return ResponseEntity.status(HttpStatus.OK).body(applicationService.submit(jobId));
    }

    /** Move AWAITING_APPROVAL -> APPROVED. 409 se o status atual nao for AWAITING_APPROVAL. */
    @PostMapping("/{jobId}/approve")
    public ResponseEntity<JobApplicationResponseDTO> approve(@PathVariable UUID jobId) {
        return ResponseEntity.status(HttpStatus.OK).body(applicationService.approve(jobId));
    }

    /** Move qualquer status atual -> DISCARDED, sem precondicao. */
    @PostMapping("/{jobId}/discard")
    public ResponseEntity<JobApplicationResponseDTO> discard(@PathVariable UUID jobId) {
        return ResponseEntity.status(HttpStatus.OK).body(applicationService.discard(jobId));
    }

    /** Move APPROVED -> SENT, preenche sentAt. 409 se o status atual nao for APPROVED. */
    @PostMapping("/{jobId}/mark-sent")
    public ResponseEntity<JobApplicationResponseDTO> markSent(@PathVariable UUID jobId) {
        return ResponseEntity.status(HttpStatus.OK).body(applicationService.markSent(jobId));
    }

    /** Move SENT -> RESPONDED, preenche respondedAt. 409 se o status atual nao for SENT. */
    @PostMapping("/{jobId}/mark-responded")
    public ResponseEntity<JobApplicationResponseDTO> markResponded(@PathVariable UUID jobId) {
        return ResponseEntity.status(HttpStatus.OK).body(applicationService.markResponded(jobId));
    }

    /** Tenta aprovar cada jobId da lista; best-effort, um item invalido nao aborta os demais. */
    @PostMapping("/approve-batch")
    public ResponseEntity<BatchApprovalResultDTO> approveBatch(@Valid @RequestBody ApproveBatchRequestDTO request) {
        return ResponseEntity.status(HttpStatus.OK).body(applicationService.approveBatch(request));
    }

    /** Lista as JobApplications paginadas; com ?status=X, filtra por esse status. */
    @GetMapping
    public ResponseEntity<Page<JobApplicationResponseDTO>> findAll(
            @RequestParam(required = false) JobApplicationStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "CREATED_AT") JobApplicationSortField sortBy,
            @RequestParam(defaultValue = "DESC") Sort.Direction direction) {
        JobApplicationSearchParamsDTO params = new JobApplicationSearchParamsDTO(status, page, size, sortBy, direction);
        return ResponseEntity.status(HttpStatus.OK).body(applicationService.findAll(params));
    }

    /** Gera e devolve o .docx do curriculo, no idioma pedido (default PT). Disponivel em qualquer status da JobApplication. */
    @GetMapping("/{jobId}/resume.docx")
    public ResponseEntity<byte[]> resumeDocx(
            @PathVariable UUID jobId,
            @RequestParam(defaultValue = "PT") Language lang) {
        return docxResponse(applicationService.resumeDocx(jobId, lang));
    }

    /** Gera e devolve o .docx da carta de apresentacao, no idioma pedido (default PT). 404 se a carta nesse idioma ainda nao foi gerada. */
    @GetMapping("/{jobId}/cover-letter.docx")
    public ResponseEntity<byte[]> coverLetterDocx(
            @PathVariable UUID jobId,
            @RequestParam(defaultValue = "PT") Language lang) {
        return docxResponse(applicationService.coverLetterDocx(jobId, lang));
    }

    private ResponseEntity<byte[]> docxResponse(DocxFileDTO file) {
        return ResponseEntity.status(HttpStatus.OK)
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(file.filename()).build().toString())
                .body(file.content());
    }
}
