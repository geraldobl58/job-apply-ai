package com.job_apply_ai_be.job_apply_ai.common.scraping;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
@EnableConfigurationProperties(CollectorProperties.class)
public class ScrapingConfig {

    /**
     * RestClient dedicado a coleta, com timeout proprio.
     *
     * O default do Java é esperar pra sempre: um ATS que aceita a conexao e nao
     * responde seguraria a thread do scheduler indefinidamente, e a proxima
     * execucao do cron nunca aconteceria.
     *
     * Recebe o RestClient.Builder ja montado pelo Boot, entao herda os
     * conversores Jackson configurados na aplicacao.
     */
    @Bean
    RestClient collectorRestClient(RestClient.Builder builder, CollectorProperties properties) {
        Duration timeout = Duration.ofSeconds(properties.getTimeoutSeconds());

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(timeout);
        requestFactory.setReadTimeout(timeout);

        return builder.requestFactory(requestFactory).build();
    }
}
