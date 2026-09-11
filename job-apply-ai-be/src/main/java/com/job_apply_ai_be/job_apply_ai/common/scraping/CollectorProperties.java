package com.job_apply_ai_be.job_apply_ai.common.scraping;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * Espelha o bloco "collector" do application.yaml.
 *
 * Usar @ConfigurationProperties em vez de varios @Value dá tipagem (boolean,
 * int, List) e um lugar unico pra saber o que é configuravel na coleta.
 */
@ConfigurationProperties(prefix = "collector")
@Getter
@Setter
public class CollectorProperties {

    /** Liga/desliga o agendamento. O endpoint manual continua funcionando. */
    private boolean enabled = true;

    /** Expressao cron do Spring: segundo minuto hora dia mes dia-da-semana. */
    private String cron = "0 0 7 * * *";

    /** Corta conexao e leitura. Sem isso um ATS lento trava a thread do scheduler. */
    private int timeoutSeconds = 30;

    private Board greenhouse = new Board();
    private Board lever = new Board();
    private Board ashby = new Board();

    @Getter
    @Setter
    public static class Board {
        /** Identificadores publicos das empresas nesse ATS. */
        private List<String> boards = new ArrayList<>();
    }
}
