package com.job_apply_ai_be.job_apply_ai.application.entities;

/**
 * Vocabulario completo do fluxo do roadmap ja reservado aqui (mesmo raciocinio
 * do JobSource na SPEC 03), mesmo que so GERADA tenha transicao nesta spec.
 * COLETADA nunca e persistida: a ausencia de Candidatura pra um Job ja
 * significa "coletada, ainda sem curriculo gerado".
 */
public enum CandidaturaStatus {
    COLETADA,
    GERADA,
    AGUARDANDO_APROVACAO,
    APROVADA,
    ENVIADA,
    RESPONDIDA,
    DESCARTADA
}
