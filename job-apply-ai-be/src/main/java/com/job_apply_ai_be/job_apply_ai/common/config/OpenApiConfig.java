package com.job_apply_ai_be.job_apply_ai.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI jobApplyAiOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Job Apply AI API")
                .description("Ferramenta pessoal de automacao de candidaturas: coleta de vagas, matching e (futuramente) geracao de curriculo/carta via IA.")
                .version("v1"));
    }
}
