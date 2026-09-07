package com.job_apply_ai_be.job_apply_ai.common.config;

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.ext.javatime.ser.LocalDateSerializer;
import tools.jackson.databind.ext.javatime.ser.LocalDateTimeSerializer;
import tools.jackson.databind.module.SimpleModule;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Padroniza a serializacao JSON de toda a API.
 *
 * <p>O Spring Boot 4 usa Jackson 3, que passou a ordenar as propriedades em ordem
 * alfabetica por padrao. Aqui desligamos isso para o JSON sair na mesma ordem em
 * que os campos foram declarados no DTO.
 */
@Configuration
public class JacksonConfig {

    /** Datas sem hora: 2026-09-04 */
    public static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /** Datas com hora, ISO-8601 sem fracao de segundo: 2026-09-04T10:00:33 */
    public static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    @Bean
    JsonMapperBuilderCustomizer apiJsonCustomizer() {
        return builder -> {
            builder.disable(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY);

            SimpleModule dateFormats = new SimpleModule();
            dateFormats.addSerializer(LocalDate.class, new LocalDateSerializer(DATE_FORMAT));
            dateFormats.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(DATE_TIME_FORMAT));
            builder.addModule(dateFormats);
        };
    }
}
