package com.job_apply_ai_be.job_apply_ai.common.scheduler;

import com.job_apply_ai_be.job_apply_ai.job.services.impl.IJobCollectorImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Dispara a coleta no horario configurado em collector.cron.
 *
 * O bean inteiro so existe se collector.enabled=true. Isso é diferente de um
 * "if (enabled) return" dentro do metodo: com @ConditionalOnProperty o Spring
 * nem registra o agendamento, entao desligar a coleta em dev nao deixa uma
 * tarefa fantasma rodando.
 *
 * A classe nao sabe coletar nada — so sabe *quando* chamar quem coleta. Toda a
 * regra vive no JobCollectorService, que continua testavel sem esperar o cron.
 */
@Component
@ConditionalOnProperty(prefix = "collector", name = "enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class JobCollectionScheduler {

    private final IJobCollectorImpl jobCollector;

    @Scheduled(cron = "${collector.cron}")
    public void collect() {
        log.info("Coleta agendada: iniciando");
        try {
            jobCollector.collect();
        } catch (RuntimeException ex) {
            // Excecao que escapa de um @Scheduled some no log do executor.
            // Capturar aqui garante o registro e mantem o agendamento vivo.
            log.error("Coleta agendada falhou", ex);
        }
    }
}
