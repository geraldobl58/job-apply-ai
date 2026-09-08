package com.job_apply_ai_be.job_apply_ai.job.services.impl;

import com.job_apply_ai_be.job_apply_ai.job.dto.MatchRuleResponseDTO;
import com.job_apply_ai_be.job_apply_ai.job.dto.MatchRuleUpdateDTO;

public interface IMatchRuleImpl {

    /** Le a linha unica de configuracao, criando com o default (50%) se ainda nao existir. */
    MatchRuleResponseDTO getOrCreate();

    MatchRuleResponseDTO update(MatchRuleUpdateDTO request);
}
