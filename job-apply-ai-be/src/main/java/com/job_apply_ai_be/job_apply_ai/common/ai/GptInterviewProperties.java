package com.job_apply_ai_be.job_apply_ai.common.ai;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Espelha o bloco "openai" do application.yaml. */
@ConfigurationProperties(prefix = "openai")
@Getter
@Setter
public class GptInterviewProperties {

    /** Chave da API da OpenAI. Sem ela toda chamada falha com 401. */
    private String apiKey;

    private String model = "gpt-4o-mini";

    private int maxTokens = 2048;

    /** Corta conexao e leitura. Mock interview e sob demanda, nao pode travar a request. */
    private int timeoutSeconds = 60;
}
