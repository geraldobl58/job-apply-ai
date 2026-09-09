package com.job_apply_ai_be.job_apply_ai.application.services.impl;

import com.job_apply_ai_be.job_apply_ai.application.dto.ResumeContentDTO;
import com.job_apply_ai_be.job_apply_ai.job.entities.Job;
import com.job_apply_ai_be.job_apply_ai.profile.entities.Profile;

public interface IResumeDocxImpl {

    /** Renderiza o curriculo num .docx (coluna unica, sem tabela/imagem/header-footer). */
    byte[] render(ResumeContentDTO content, Profile profile, Job job);
}
