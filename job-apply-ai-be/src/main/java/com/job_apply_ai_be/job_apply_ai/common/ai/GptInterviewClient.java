package com.job_apply_ai_be.job_apply_ai.common.ai;

import com.job_apply_ai_be.job_apply_ai.common.ai.dto.OpenAiChatMessage;
import com.job_apply_ai_be.job_apply_ai.common.ai.dto.OpenAiChatRequest;
import com.job_apply_ai_be.job_apply_ai.common.ai.dto.OpenAiChatResponse;
import com.job_apply_ai_be.job_apply_ai.common.exceptions.AiGenerationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

/** Cliente fino pra POST /v1/chat/completions da OpenAI — so sabe mandar prompt e devolver texto. */
@Component
@Slf4j
public class GptInterviewClient {

    private final RestClient restClient;
    private final GptInterviewProperties properties;

    public GptInterviewClient(RestClient gptInterviewRestClient, GptInterviewProperties properties) {
        this.restClient = gptInterviewRestClient;
        this.properties = properties;
    }

    public String generateJson(String systemPrompt, String userPrompt) {
        OpenAiChatRequest request = new OpenAiChatRequest(
                properties.getModel(),
                List.of(
                        new OpenAiChatMessage("system", systemPrompt),
                        new OpenAiChatMessage("user", userPrompt)
                ),
                properties.getMaxTokens()
        );

        OpenAiChatResponse response;
        try {
            response = restClient.post()
                    .uri("/v1/chat/completions")
                    .body(request)
                    .retrieve()
                    .body(OpenAiChatResponse.class);
        } catch (RestClientException ex) {
            log.warn("Falha ao chamar a API da OpenAI: {}", ex.getMessage());
            throw new AiGenerationException("Falha ao chamar a API da OpenAI: " + ex.getMessage());
        }

        if (response == null || response.choices() == null || response.choices().isEmpty()) {
            throw new AiGenerationException("A API da OpenAI respondeu sem conteudo");
        }

        String text = response.choices().get(0).message().content();
        if (text == null || text.isBlank()) {
            throw new AiGenerationException("A API da OpenAI respondeu sem texto");
        }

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
