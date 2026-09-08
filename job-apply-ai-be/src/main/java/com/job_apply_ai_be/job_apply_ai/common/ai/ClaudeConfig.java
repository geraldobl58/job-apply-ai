package com.job_apply_ai_be.job_apply_ai.common.ai;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
@EnableConfigurationProperties(ClaudeProperties.class)
public class ClaudeConfig {

    private static final String ANTHROPIC_VERSION = "2023-06-01";

    /**
     * RestClient dedicado a Claude, com timeout proprio e os headers de auth
     * ja fixados — quem usa nao precisa saber que a Anthropic exige isso.
     */
    @Bean
    RestClient claudeRestClient(RestClient.Builder builder, ClaudeProperties properties) {
        Duration timeout = Duration.ofSeconds(properties.getTimeoutSeconds());

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(timeout);
        requestFactory.setReadTimeout(timeout);

        return builder
                .baseUrl("https://api.anthropic.com")
                .defaultHeader("x-api-key", properties.getApiKey())
                .defaultHeader("anthropic-version", ANTHROPIC_VERSION)
                .requestFactory(requestFactory)
                .build();
    }
}
