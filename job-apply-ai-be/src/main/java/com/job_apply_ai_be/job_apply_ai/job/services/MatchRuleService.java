package com.job_apply_ai_be.job_apply_ai.job.services;

import com.job_apply_ai_be.job_apply_ai.job.dto.MatchRuleResponseDTO;
import com.job_apply_ai_be.job_apply_ai.job.dto.MatchRuleUpdateDTO;
import com.job_apply_ai_be.job_apply_ai.job.entities.MatchRule;
import com.job_apply_ai_be.job_apply_ai.job.mapper.IMatchRuleMapper;
import com.job_apply_ai_be.job_apply_ai.job.repositories.MatchRuleRepository;
import com.job_apply_ai_be.job_apply_ai.job.services.impl.IMatchRuleImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MatchRuleService implements IMatchRuleImpl {
    // 50% foi o valor inicial do roadmap; virou 10% na SPEC 34 pra compensar a
    // formula quebrada (denominador = todas as skills do perfil). A SPEC 38
    // colocou um teto de 10 skills relevantes no denominador do MatchService,
    // e o score maximo real observado subiu de 22.8% pra 80% — 30% volta a
    // ser um corte administravel (48 de 1368 vagas reais) sem herdar o
    // problema antigo.
    private static final int DEFAULT_THRESHOLD_PERCENTAGE = 30;

    private final MatchRuleRepository matchRuleRepository;
    private final IMatchRuleMapper matchRuleMapper;

    @Override
    @Transactional
    public MatchRuleResponseDTO getOrCreate() {
        return matchRuleMapper.toResponse(findOrCreateEntity());
    }

    @Override
    @Transactional
    public MatchRuleResponseDTO update(MatchRuleUpdateDTO request) {
        MatchRule rule = findOrCreateEntity();
        matchRuleMapper.updateEntity(request, rule);
        return matchRuleMapper.toResponse(matchRuleRepository.saveAndFlush(rule));
    }

    /** App e single-user: so existe (ou deveria existir) uma linha de MatchRule. */
    private MatchRule findOrCreateEntity() {
        return matchRuleRepository.findAll().stream().findFirst()
                .orElseGet(() -> {
                    MatchRule rule = new MatchRule();
                    rule.setThresholdPercentage(DEFAULT_THRESHOLD_PERCENTAGE);
                    return matchRuleRepository.saveAndFlush(rule);
                });
    }
}
