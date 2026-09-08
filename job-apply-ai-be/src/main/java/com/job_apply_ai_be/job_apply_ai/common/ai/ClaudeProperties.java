package com.job_apply_ai_be.job_apply_ai.common.ai;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Espelha o bloco "claude" do application.yaml. */
@ConfigurationProperties(prefix = "claude")
@Getter
@Setter
public class ClaudeProperties {

    /** Chave da API da Anthropic. Sem ela toda chamada falha com 401. */
    private String apiKey;

    private String model = "claude-sonnet-5";

    private int maxTokens = 4096;

    /** Corta conexao e leitura. Geracao de curriculo e sob demanda, nao pode travar a request. */
    private int timeoutSeconds = 60;
}
