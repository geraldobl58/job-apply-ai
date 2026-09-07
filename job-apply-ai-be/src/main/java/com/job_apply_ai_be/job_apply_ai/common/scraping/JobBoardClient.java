package com.job_apply_ai_be.job_apply_ai.common.scraping;

import com.job_apply_ai_be.job_apply_ai.common.enums.JobSource;

import java.util.List;

/**
 * Contrato de um ATS que publica vagas.
 *
 * Toda implementacao vira um @Component; o collector injeta a lista inteira
 * (List&lt;JobBoardClient&gt;) e itera. Adicionar uma fonte nova = criar uma classe
 * nova, sem tocar no collector nem no scheduler.
 */
public interface JobBoardClient {

    /** Qual fonte esse client representa — vai gravado em Job.source. */
    JobSource source();

    /**
     * Busca as vagas publicadas por uma empresa.
     *
     * @param board identificador publico da empresa no ATS (ex.: "stripe")
     * @return vagas normalizadas; lista vazia se a empresa nao existe ou a API falhou
     */
    List<RawJob> fetch(String board);
}
