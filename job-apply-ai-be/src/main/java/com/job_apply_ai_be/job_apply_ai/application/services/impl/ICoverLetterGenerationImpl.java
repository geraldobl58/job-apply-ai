package com.job_apply_ai_be.job_apply_ai.application.services.impl;

import com.job_apply_ai_be.job_apply_ai.application.dto.CoverLetterContentDTO;
import com.job_apply_ai_be.job_apply_ai.common.enums.Language;
import com.job_apply_ai_be.job_apply_ai.job.entities.Job;
import com.job_apply_ai_be.job_apply_ai.profile.entities.Profile;

public interface ICoverLetterGenerationImpl {

    /** Chama a Claude e devolve a carta de apresentacao ja parseada, no idioma pedido. Lanca AiGenerationException se falhar. */
    CoverLetterContentDTO generate(Profile profile, Job job, Language language);
}
