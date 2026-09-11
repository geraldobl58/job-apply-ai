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
    // 50% foi o valor inicial do roadmap, mas na pratica nenhuma vaga real chega
    // perto disso quando o Profile tem uma stack ampla (ver MatchService: o
    // denominador e o total de skills do perfil, nao so as relevantes pra vaga).
    // 10% e o ponto real observado que ja filtra a maioria do ruido sem esconder
    // tudo (SPEC 33 — expansao de fontes revelou o problema).
    private static final int DEFAULT_THRESHOLD_PERCENTAGE = 10;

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
