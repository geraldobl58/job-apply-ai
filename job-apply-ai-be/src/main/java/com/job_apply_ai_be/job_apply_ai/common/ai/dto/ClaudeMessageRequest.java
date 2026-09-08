package com.job_apply_ai_be.job_apply_ai.common.ai.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** Corpo de POST /v1/messages da Anthropic. A API espera snake_case. */
public record ClaudeMessageRequest(
        String model,
        @JsonProperty("max_tokens") int maxTokens,
        String system,
        List<ClaudeMessage> messages
) {
}
