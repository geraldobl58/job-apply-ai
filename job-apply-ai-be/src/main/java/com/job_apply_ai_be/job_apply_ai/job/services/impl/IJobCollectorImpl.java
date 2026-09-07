package com.job_apply_ai_be.job_apply_ai.job.services.impl;

import com.job_apply_ai_be.job_apply_ai.job.dto.CollectionResultDTO;

public interface IJobCollectorImpl {

    /** Varre todos os boards configurados e grava as vagas ainda nao conhecidas. */
    CollectionResultDTO collect();
}
