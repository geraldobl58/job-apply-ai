package com.job_apply_ai_be.job_apply_ai.job.controllers;

import com.job_apply_ai_be.job_apply_ai.common.enums.JobSource;
import com.job_apply_ai_be.job_apply_ai.common.enums.WorkMode;
import com.job_apply_ai_be.job_apply_ai.job.dto.CollectionResultDTO;
import com.job_apply_ai_be.job_apply_ai.job.dto.JobRequestDTO;
import com.job_apply_ai_be.job_apply_ai.job.dto.JobResponseDTO;
import com.job_apply_ai_be.job_apply_ai.job.dto.JobSearchParamsDTO;
import com.job_apply_ai_be.job_apply_ai.job.dto.JobSortField;
import com.job_apply_ai_be.job_apply_ai.job.dto.MatchResultDTO;
import com.job_apply_ai_be.job_apply_ai.job.dto.RegionReprocessResultDTO;
import com.job_apply_ai_be.job_apply_ai.job.services.impl.IJobCollectorImpl;
import com.job_apply_ai_be.job_apply_ai.job.services.impl.IJobImpl;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/job")
@RequiredArgsConstructor
@Tag(name = "Vagas", description = "Vagas coletadas dos ATS ou cadastradas a mao, matching e coleta sob demanda")
public class JobController {
    private final IJobImpl jobService;
    private final IJobCollectorImpl jobCollector;

    /**
     * Dispara a coleta na hora, sem esperar o cron. Serve pra testar um board
     * novo e pra popular o banco na primeira execucao.
     */
    @PostMapping("/collect")
    public ResponseEntity<CollectionResultDTO> collect() {
        return ResponseEntity.status(HttpStatus.OK).body(jobCollector.collect());
    }

    /** Recalcula o matchScore de todas as vagas, sob demanda (ex.: depois de editar o Profile). */
    @PostMapping("/match")
    public ResponseEntity<MatchResultDTO> recalculateScores() {
        return ResponseEntity.status(HttpStatus.OK).body(jobService.recalculateScores());
    }

    /** Recalcula o remoteEligibleLatam de todas as vagas, a partir do location/description ja salvos. */
    @PostMapping("/reprocess-region")
    public ResponseEntity<RegionReprocessResultDTO> reprocessRegion() {
        return ResponseEntity.status(HttpStatus.OK).body(jobService.reprocessRegion());
    }

    @PostMapping
    public ResponseEntity<JobResponseDTO> create(@Valid @RequestBody JobRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(jobService.create(request));
    }

    @GetMapping
    public ResponseEntity<Page<JobResponseDTO>> findAll(
            @RequestParam(required = false)
            @Parameter(description = "Score minimo (0-100) pra aparecer na lista. Sem informar, usa o limiar atual do MatchRule.")
            Integer minScore,
            @RequestParam(required = false)
            @Parameter(description = "true = so vagas REMOTE elegiveis pra Brasil/LATAM.")
            Boolean remoteOnly,
            @RequestParam(required = false)
            @Parameter(description = "true = so vagas salvas, false = so nao salvas. Substitui o antigo GET /saved.")
            Boolean saved,
            @RequestParam(required = false)
            @Parameter(description = "Filtra por nome da empresa (contains, case-insensitive).")
            String company,
            @RequestParam(required = false)
            @Parameter(description = "Filtra pelo campo location (contains, case-insensitive). Ex.: 'Brasil', 'Sao Paulo'.")
            String location,
            @RequestParam(required = false) JobSource source,
            @RequestParam(required = false) WorkMode workMode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "CREATED_AT") JobSortField sortBy,
            @RequestParam(defaultValue = "DESC") Sort.Direction direction) {
        JobSearchParamsDTO params = new JobSearchParamsDTO(
                minScore, remoteOnly, saved, company, location, source, workMode, page, size, sortBy, direction
        );
        return ResponseEntity.status(HttpStatus.OK).body(jobService.findAll(params));
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobResponseDTO> findById(@PathVariable UUID id) {
        return ResponseEntity.status(HttpStatus.OK).body(jobService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<JobResponseDTO> update(
            @PathVariable UUID id,
            @Valid @RequestBody JobRequestDTO request) {
        return ResponseEntity.status(HttpStatus.OK).body(jobService.update(id, request));
    }

    @PostMapping("/{id}/saved")
    public ResponseEntity<JobResponseDTO> toggleSaved(@PathVariable UUID id) {
        return ResponseEntity.status(HttpStatus.OK).body(jobService.toggleSaved(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        jobService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
