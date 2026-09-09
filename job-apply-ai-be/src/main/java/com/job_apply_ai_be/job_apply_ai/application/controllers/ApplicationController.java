package com.job_apply_ai_be.job_apply_ai.application.controllers;

import com.job_apply_ai_be.job_apply_ai.application.dto.ApproveBatchRequestDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.BatchApprovalResultDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.CandidaturaResponseDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.CandidaturaSearchParamsDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.CandidaturaSortField;
import com.job_apply_ai_be.job_apply_ai.application.dto.DocxFileDTO;
import com.job_apply_ai_be.job_apply_ai.application.entities.CandidaturaStatus;
import com.job_apply_ai_be.job_apply_ai.application.services.impl.IApplicationImpl;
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

    /** Move GERADA -> AGUARDANDO_APROVACAO. 409 se o status atual nao for GERADA. */
    @PostMapping("/{jobId}/submit")
    public ResponseEntity<CandidaturaResponseDTO> submit(@PathVariable UUID jobId) {
        return ResponseEntity.status(HttpStatus.OK).body(applicationService.submit(jobId));
    }

    /** Move AGUARDANDO_APROVACAO -> APROVADA. 409 se o status atual nao for AGUARDANDO_APROVACAO. */
    @PostMapping("/{jobId}/approve")
    public ResponseEntity<CandidaturaResponseDTO> approve(@PathVariable UUID jobId) {
        return ResponseEntity.status(HttpStatus.OK).body(applicationService.approve(jobId));
    }

    /** Move qualquer status atual -> DESCARTADA, sem precondicao. */
    @PostMapping("/{jobId}/discard")
    public ResponseEntity<CandidaturaResponseDTO> discard(@PathVariable UUID jobId) {
        return ResponseEntity.status(HttpStatus.OK).body(applicationService.discard(jobId));
    }

    /** Tenta aprovar cada jobId da lista; best-effort, um item invalido nao aborta os demais. */
    @PostMapping("/approve-batch")
    public ResponseEntity<BatchApprovalResultDTO> approveBatch(@Valid @RequestBody ApproveBatchRequestDTO request) {
        return ResponseEntity.status(HttpStatus.OK).body(applicationService.approveBatch(request));
    }

    /** Lista as Candidaturas paginadas; com ?status=X, filtra por esse status. */
    @GetMapping
    public ResponseEntity<Page<CandidaturaResponseDTO>> findAll(
            @RequestParam(required = false) CandidaturaStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "CREATED_AT") CandidaturaSortField sortBy,
            @RequestParam(defaultValue = "DESC") Sort.Direction direction) {
        CandidaturaSearchParamsDTO params = new CandidaturaSearchParamsDTO(status, page, size, sortBy, direction);
        return ResponseEntity.status(HttpStatus.OK).body(applicationService.findAll(params));
    }

    /** Gera e devolve o .docx do curriculo. Disponivel em qualquer status da Candidatura. */
    @GetMapping("/{jobId}/resume.docx")
    public ResponseEntity<byte[]> resumeDocx(@PathVariable UUID jobId) {
        return docxResponse(applicationService.resumeDocx(jobId));
    }

    /** Gera e devolve o .docx da carta de apresentacao. 404 se a carta ainda nao foi gerada. */
    @GetMapping("/{jobId}/cover-letter.docx")
    public ResponseEntity<byte[]> coverLetterDocx(@PathVariable UUID jobId) {
        return docxResponse(applicationService.coverLetterDocx(jobId));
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
