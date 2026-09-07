package com.job_apply_ai_be.job_apply_ai.common.enums;

/**
 * Modalidade de trabalho. Vive em common porque é o mesmo vocabulario nos dois
 * lados do matching: a Experience do perfil e a Job coletada. Duplicar o enum
 * por feature abriria a porta pra REMOTE de um lado nao ser REMOTE do outro.
 */
public enum WorkMode {
    REMOTE,
    HYBRID,
    ONSITE
}
