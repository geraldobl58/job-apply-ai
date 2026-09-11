package com.job_apply_ai_be.job_apply_ai.common.enums;

/**
 * GREENHOUSE, LEVER e ASHBY tem client de scraping de verdade (GreenhouseClient/
 * LeverClient/AshbyClient); MANUAL e cadastro a mao (POST /api/v1/job). Chegou
 * a ter mais valores aqui (JOBOT, VAGASPJ, OSTRIDER, GUN, XTEAM, ARC, UPWORK,
 * WELLFOUND) de um scaffolding inicial que nunca ganhou implementacao —
 * removidos pra nao aparecerem como opcao morta no filtro de fonte do frontend.
 */
public enum JobSource {
    GREENHOUSE,
    LEVER,
    ASHBY,
    MANUAL
}
