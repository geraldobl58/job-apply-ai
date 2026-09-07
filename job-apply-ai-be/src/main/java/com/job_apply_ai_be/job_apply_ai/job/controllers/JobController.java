package com.job_apply_ai_be.job_apply_ai.job.controllers;

import com.job_apply_ai_be.job_apply_ai.job.dto.CollectionResultDTO;
import com.job_apply_ai_be.job_apply_ai.job.dto.JobRequestDTO;
import com.job_apply_ai_be.job_apply_ai.job.dto.JobResponseDTO;
import com.job_apply_ai_be.job_apply_ai.job.services.impl.IJobCollectorImpl;
import com.job_apply_ai_be.job_apply_ai.job.services.impl.IJobImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/job")
@RequiredArgsConstructor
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

    @PostMapping
    public ResponseEntity<JobResponseDTO> create(@Valid @RequestBody JobRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(jobService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<JobResponseDTO>> findAll() {
        return ResponseEntity.status(HttpStatus.OK).body(jobService.findAll());
    }

    @GetMapping("/saved")
    public ResponseEntity<List<JobResponseDTO>> findSaved() {
        return ResponseEntity.status(HttpStatus.OK).body(jobService.findSaved());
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
