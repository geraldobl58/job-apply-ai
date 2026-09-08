package com.job_apply_ai_be.job_apply_ai.job.controllers;

import com.job_apply_ai_be.job_apply_ai.job.dto.MatchRuleResponseDTO;
import com.job_apply_ai_be.job_apply_ai.job.dto.MatchRuleUpdateDTO;
import com.job_apply_ai_be.job_apply_ai.job.services.impl.IMatchRuleImpl;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/match-rule")
@RequiredArgsConstructor
@Tag(name = "Regra de matching", description = "Limiar percentual usado pra filtrar vagas por compatibilidade")
public class MatchRuleController {
    private final IMatchRuleImpl matchRuleService;

    @GetMapping
    public ResponseEntity<MatchRuleResponseDTO> get() {
        return ResponseEntity.status(HttpStatus.OK).body(matchRuleService.getOrCreate());
    }

    @PutMapping
    public ResponseEntity<MatchRuleResponseDTO> update(@Valid @RequestBody MatchRuleUpdateDTO request) {
        return ResponseEntity.status(HttpStatus.OK).body(matchRuleService.update(request));
    }
}
