package com.job_apply_ai_be.job_apply_ai.common.ai;

import com.job_apply_ai_be.job_apply_ai.common.ai.dto.ClaudeContentBlock;
import com.job_apply_ai_be.job_apply_ai.common.ai.dto.ClaudeMessage;
import com.job_apply_ai_be.job_apply_ai.common.ai.dto.ClaudeMessageRequest;
import com.job_apply_ai_be.job_apply_ai.common.ai.dto.ClaudeMessageResponse;
import com.job_apply_ai_be.job_apply_ai.common.exceptions.AiGenerationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

/** Cliente fino pra POST /v1/messages da Anthropic — so sabe mandar prompt e devolver texto. */
@Component
@Slf4j
public class ClaudeClient {

    private final RestClient restClient;
    private final ClaudeProperties properties;

    public ClaudeClient(RestClient claudeRestClient, ClaudeProperties properties) {
        this.restClient = claudeRestClient;
        this.properties = properties;
    }

    public String generateJson(String systemPrompt, String userPrompt) {
        ClaudeMessageRequest request = new ClaudeMessageRequest(
                properties.getModel(),
                properties.getMaxTokens(),
                systemPrompt,
                List.of(new ClaudeMessage("user", userPrompt))
        );

        ClaudeMessageResponse response;
        try {
            response = restClient.post()
                    .uri("/v1/messages")
                    .body(request)
                    .retrieve()
                    .body(ClaudeMessageResponse.class);
        } catch (RestClientException ex) {
            log.warn("Falha ao chamar a API da Claude: {}", ex.getMessage());
            throw new AiGenerationException("Falha ao chamar a API da Claude: " + ex.getMessage());
        }

        if (response == null || response.content() == null) {
            throw new AiGenerationException("A API da Claude respondeu sem conteudo");
        }

        // Modelos com extended thinking mandam um bloco "thinking" (sem texto)
        // antes do bloco "text" de verdade — nao da pra assumir que é o indice 0.
        String text = response.content().stream()
                .filter(block -> "text".equals(block.type()))
                .map(ClaudeContentBlock::text)
                .filter(value -> value != null && !value.isBlank())
                .findFirst()
                .orElseThrow(() -> new AiGenerationException("A API da Claude respondeu sem bloco de texto"));

        return stripMarkdownFences(text);
    }

    /** As vezes a IA responde com ```json ... ``` mesmo instruida a nao fazer isso. */
    private String stripMarkdownFences(String text) {
        String trimmed = text.trim();
        if (!trimmed.startsWith("```")) {
            return trimmed;
        }

        trimmed = trimmed.replaceFirst("^```(json)?", "").trim();
        if (trimmed.endsWith("```")) {
            trimmed = trimmed.substring(0, trimmed.length() - 3).trim();
        }
        return trimmed;
    }
}
