package com.job_apply_ai_be.job_apply_ai.common.scraping;

import com.job_apply_ai_be.job_apply_ai.common.enums.JobSource;
import com.job_apply_ai_be.job_apply_ai.common.enums.WorkMode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;

/**
 * Le o board publico do Ashby.
 *
 * GET https://api.ashbyhq.com/posting-api/job-board/{board}
 *
 * Igual Greenhouse/Lever: API oficial e aberta, sem chave, sem login. Board
 * token e o mesmo slug que aparece em jobs.ashbyhq.com/{board}.
 *
 * Diferencas praticas em relacao aos outros dois:
 * - ja entrega descricao em texto puro (descriptionPlain), sem HTML pra limpar
 * - tem workplaceType explicito ("Remote"/"Hybrid"/"Onsite"), como o Lever
 * - nao manda nome da empresa (igual Lever) — o board token e a unica fonte
 */
@Component
@Slf4j
public class AshbyClient implements JobBoardClient {

    private static final String JOBS_URL = "https://api.ashbyhq.com/posting-api/job-board/{board}";

    private static final int LOCATION_MAX_LENGTH = 255;
    private static final int EXTERNAL_ID_MAX_LENGTH = 100;

    private final RestClient restClient;

    public AshbyClient(RestClient collectorRestClient) {
        this.restClient = collectorRestClient;
    }

    @Override
    public JobSource source() {
        return JobSource.ASHBY;
    }

    @Override
    public List<RawJob> fetch(String board) {
        AshbyResponse response;
        try {
            response = restClient.get()
                    .uri(JOBS_URL, board)
                    .retrieve()
                    .body(AshbyResponse.class);
        } catch (RestClientException ex) {
            log.warn("Ashby: falha ao buscar o board '{}': {}", board, ex.getMessage());
            return List.of();
        }

        if (response == null || response.jobs() == null) {
            log.warn("Ashby: board '{}' respondeu sem vagas", board);
            return List.of();
        }

        List<RawJob> jobs = response.jobs().stream()
                .map(job -> toRawJob(job, board))
                .filter(RawJob::isComplete)
                .toList();

        log.info("Ashby: board '{}' -> {} vagas validas de {} recebidas",
                board, jobs.size(), response.jobs().size());
        return jobs;
    }

    private RawJob toRawJob(AshbyJob job, String board) {
        return new RawJob(
                job.title(),
                capitalize(board),
                job.descriptionPlain(),
                job.jobUrl(),
                JobSource.ASHBY,
                JobText.truncate(job.id(), EXTERNAL_ID_MAX_LENGTH),
                JobText.truncate(job.location(), LOCATION_MAX_LENGTH),
                resolveWorkMode(job.workplaceType(), job.location()),
                toLocalDate(job.publishedAt())
        );
    }

    /**
     * O campo explicito manda; a heuristica de texto e so o plano B, pra quando
     * a empresa nao preencheu workplaceType.
     */
    private WorkMode resolveWorkMode(String workplaceType, String location) {
        if (workplaceType != null) {
            try {
                return WorkMode.valueOf(workplaceType.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ex) {
                log.debug("Ashby: workplaceType desconhecido '{}'", workplaceType);
            }
        }
        return JobText.parseWorkMode(location);
    }

    /** O Ashby manda ISO-8601 com offset e milissegundos ("...T20:13:45.158+00:00"). */
    private LocalDate toLocalDate(String isoOffsetDateTime) {
        if (isoOffsetDateTime == null || isoOffsetDateTime.isBlank()) {
            return null;
        }
        try {
            return OffsetDateTime.parse(isoOffsetDateTime).toLocalDate();
        } catch (RuntimeException ex) {
            log.debug("Ashby: data em formato inesperado '{}'", isoOffsetDateTime);
            return null;
        }
    }

    private String capitalize(String value) {
        if (value == null || value.isBlank()) {
            return value;
        }
        return value.substring(0, 1).toUpperCase(Locale.ROOT) + value.substring(1);
    }

    private record AshbyResponse(List<AshbyJob> jobs) {
    }

    private record AshbyJob(
            String id,
            String title,
            String location,
            String publishedAt,
            String workplaceType,
            String jobUrl,
            String descriptionPlain
    ) {
    }
}
