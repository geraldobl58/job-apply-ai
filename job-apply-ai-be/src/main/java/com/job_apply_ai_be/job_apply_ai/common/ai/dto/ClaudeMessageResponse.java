package com.job_apply_ai_be.job_apply_ai.common.ai.dto;

import java.util.List;

/** Resposta de POST /v1/messages. So mapeamos o que usamos: o texto gerado. */
public record ClaudeMessageResponse(List<ClaudeContentBlock> content) {
}
