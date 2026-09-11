package com.job_apply_ai_be.job_apply_ai.common.enums;

/**
 * Idioma de geracao de curriculo/carta de apresentacao (SPEC 29). Vive em
 * common porque tanto ResumeGenerationService quanto CoverLetterGenerationService
 * (feature application) precisam dele.
 */
public enum Language {
    PT,
    EN
}
