package com.job_apply_ai_be.job_apply_ai.application.services.impl;

import com.job_apply_ai_be.job_apply_ai.application.dto.ResumeContentDTO;
import com.job_apply_ai_be.job_apply_ai.common.enums.Language;
import com.job_apply_ai_be.job_apply_ai.job.entities.Job;
import com.job_apply_ai_be.job_apply_ai.profile.entities.Profile;

public interface IResumeGenerationImpl {

    /** Chama a Claude e devolve o curriculo ja parseado, no idioma pedido. Lanca AiGenerationException se falhar. */
    ResumeContentDTO generate(Profile profile, Job job, Language language);
}
