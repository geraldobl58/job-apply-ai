package com.job_apply_ai_be.job_apply_ai.application.dto;

import java.util.List;

/**
 * Schema da carta de apresentacao gerada pela IA (SPEC 07). Usado tanto pra
 * fazer o parse da resposta da Claude quanto pra resposta da API — mesmo
 * shape, sem duplicar.
 */
public record CoverLetterContentDTO(
        List<String> paragraphs
) {
}
