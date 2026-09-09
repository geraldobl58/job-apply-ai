package com.job_apply_ai_be.job_apply_ai.application.services.impl;

import com.job_apply_ai_be.job_apply_ai.application.dto.CoverLetterContentDTO;
import com.job_apply_ai_be.job_apply_ai.job.entities.Job;
import com.job_apply_ai_be.job_apply_ai.profile.entities.Profile;

public interface ICoverLetterDocxImpl {

    /** Renderiza a carta de apresentacao num .docx: nome do candidato + um paragrafo por item, sem secoes. */
    byte[] render(CoverLetterContentDTO content, Profile profile, Job job);
}
