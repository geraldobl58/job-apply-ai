package com.job_apply_ai_be.job_apply_ai.application.entities;

/**
 * Vocabulario completo do fluxo do roadmap ja reservado aqui (mesmo raciocinio
 * do JobSource na SPEC 03), mesmo que so GENERATED tenha transicao nesta spec.
 * COLLECTED nunca e persistida: a ausencia de JobApplication pra um Job ja
 * significa "coletada, ainda sem curriculo gerado".
 */
public enum JobApplicationStatus {
    COLLECTED,
    GENERATED,
    AWAITING_APPROVAL,
    APPROVED,
    SENT,
    RESPONDED,
    DISCARDED
}
