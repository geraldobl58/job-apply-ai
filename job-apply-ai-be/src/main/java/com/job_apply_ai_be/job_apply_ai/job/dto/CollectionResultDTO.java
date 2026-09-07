package com.job_apply_ai_be.job_apply_ai.job.dto;

/**
 * Resumo de uma rodada de coleta. Vai pro log do scheduler e pro corpo da
 * resposta quando a coleta é disparada a mao.
 *
 * @param fetched    total recebido dos ATS
 * @param created    vagas novas gravadas
 * @param duplicates ja existiam (mesma url) e foram ignoradas
 */
public record CollectionResultDTO(int fetched, int created, int duplicates) {
}
