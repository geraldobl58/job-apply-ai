package com.job_apply_ai_be.job_apply_ai.common.scraping;

import com.job_apply_ai_be.job_apply_ai.common.enums.JobSource;
import com.job_apply_ai_be.job_apply_ai.common.enums.WorkMode;

import java.time.LocalDate;

/**
 * Vaga ja normalizada, saindo de qualquer ATS.
 *
 * Existe pra isolar o resto do sistema do formato de cada fonte: o Greenhouse
 * chama o titulo de "title" e o Lever chama de "text"; a partir daqui os dois
 * viram RawJob e ninguem mais precisa saber a diferenca.
 *
 * É um record (imutavel, sem setters) porque é dado de passagem — nasce no
 * client, morre no collector. Nada aqui é gravavel depois de criado.
 */
public record RawJob(
        String title,
        String company,
        String description,
        String url,
        JobSource source,
        String externalId,
        String location,
        WorkMode workMode,
        LocalDate postedAt
) {
    /**
     * A Job tem title/company/description/url como NOT NULL. Um anuncio que
     * chega sem algum deles é descartado antes de virar INSERT, senao o
     * coletor inteiro quebra por causa de uma vaga mal formada.
     */
    public boolean isComplete() {
        return hasText(title) && hasText(company) && hasText(description) && hasText(url);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
