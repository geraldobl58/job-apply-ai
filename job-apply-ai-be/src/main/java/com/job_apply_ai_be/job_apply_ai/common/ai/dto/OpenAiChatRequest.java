package com.job_apply_ai_be.job_apply_ai.common.ai.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** Corpo de POST /v1/chat/completions da OpenAI. A API espera snake_case. */
public record OpenAiChatRequest(
        String model,
        List<OpenAiChatMessage> messages,
        @JsonProperty("max_tokens") int maxTokens
) {
}
