package com.job_apply_ai_be.job_apply_ai.application.dto;

import java.util.List;

/**
 * Schema do curriculo gerado pela IA. Usado tanto pra fazer o parse da
 * resposta da Claude quanto pra resposta da API — mesmo shape, sem duplicar.
 */
public record ResumeContentDTO(
        String headline,
        String summary,
        List<String> skills,
        List<ResumeExperienceDTO> experiences,
        List<ResumeEducationDTO> educations
) {
}
