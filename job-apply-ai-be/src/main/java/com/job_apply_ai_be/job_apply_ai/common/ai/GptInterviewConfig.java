package com.job_apply_ai_be.job_apply_ai.common.ai;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
@EnableConfigurationProperties(GptInterviewProperties.class)
public class GptInterviewConfig {

    /**
     * RestClient dedicado a OpenAI, com timeout proprio e o header de auth ja
     * fixado — quem usa nao precisa saber que a OpenAI exige Bearer token.
     */
    @Bean
    RestClient gptInterviewRestClient(RestClient.Builder builder, GptInterviewProperties properties) {
        Duration timeout = Duration.ofSeconds(properties.getTimeoutSeconds());

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(timeout);
        requestFactory.setReadTimeout(timeout);

        return builder
                .baseUrl("https://api.openai.com")
                .defaultHeader("Authorization", "Bearer " + properties.getApiKey())
                .requestFactory(requestFactory)
                .build();
    }
}
