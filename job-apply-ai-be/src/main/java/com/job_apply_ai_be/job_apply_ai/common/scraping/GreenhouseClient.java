package com.job_apply_ai_be.job_apply_ai.common.scraping;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.job_apply_ai_be.job_apply_ai.common.enums.JobSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Le o board publico do Greenhouse.
 *
 * GET https://boards-api.greenhouse.io/v1/boards/{board}/jobs?content=true
 *
 * É API oficial e aberta — sem chave, sem login, sem risco de bloqueio por
 * automacao. Por isso o roadmap prioriza Greenhouse/Lever antes do LinkedIn.
 * O content=true traz a descricao junto; sem ele seria uma requisicao por vaga.
 */
@Component
@Slf4j
public class GreenhouseClient implements JobBoardClient {

    private static final String JOBS_URL =
            "https://boards-api.greenhouse.io/v1/boards/{board}/jobs?content=true";

    private static final int LOCATION_MAX_LENGTH = 255;
    private static final int EXTERNAL_ID_MAX_LENGTH = 100;

    private final RestClient restClient;

    public GreenhouseClient(RestClient collectorRestClient) {
        this.restClient = collectorRestClient;
    }

    @Override
    public JobSource source() {
        return JobSource.GREENHOUSE;
    }

    @Override
    public List<RawJob> fetch(String board) {
        GreenhouseResponse response;
        try {
            response = restClient.get()
                    .uri(JOBS_URL, board)
                    .retrieve()
                    .body(GreenhouseResponse.class);
        } catch (RestClientException ex) {
            // Uma empresa fora do ar nao pode derrubar a coleta das outras.
            log.warn("Greenhouse: falha ao buscar o board '{}': {}", board, ex.getMessage());
            return List.of();
        }

        if (response == null || response.jobs() == null) {
            log.warn("Greenhouse: board '{}' respondeu sem vagas", board);
            return List.of();
        }

        List<RawJob> jobs = response.jobs().stream()
                .map(job -> toRawJob(job, board))
                .filter(RawJob::isComplete)
                .toList();

        log.info("Greenhouse: board '{}' -> {} vagas validas de {} recebidas",
                board, jobs.size(), response.jobs().size());
        return jobs;
    }

    private RawJob toRawJob(GreenhouseJob job, String board) {
        String location = job.location() != null ? job.location().name() : null;

        return new RawJob(
                job.title(),
                // company_name nem sempre vem preenchido; o board token é o fallback.
                job.companyName() != null ? job.companyName() : board,
                JobText.htmlToPlainText(job.content()),
                job.absoluteUrl(),
                JobSource.GREENHOUSE,
                JobText.truncate(job.id(), EXTERNAL_ID_MAX_LENGTH),
                JobText.truncate(location, LOCATION_MAX_LENGTH),
                JobText.parseWorkMode(location, job.title()),
                toLocalDate(job.firstPublished())
        );
    }

    /** O Greenhouse manda "2026-09-03T13:30:34-04:00"; a Job guarda so a data. */
    private LocalDate toLocalDate(String isoOffsetDateTime) {
        if (isoOffsetDateTime == null || isoOffsetDateTime.isBlank()) {
            return null;
        }
        try {
            return OffsetDateTime.parse(isoOffsetDateTime).toLocalDate();
        } catch (RuntimeException ex) {
            log.debug("Greenhouse: data em formato inesperado '{}'", isoOffsetDateTime);
            return null;
        }
    }

    // Records espelhando so os campos usados. Os que sobram no JSON sao ignorados.
    private record GreenhouseResponse(List<GreenhouseJob> jobs) {
    }

    private record GreenhouseJob(
            String id,
            String title,
            String content,
            @JsonProperty("absolute_url") String absoluteUrl,
            @JsonProperty("company_name") String companyName,
            @JsonProperty("first_published") String firstPublished,
            GreenhouseLocation location
    ) {
    }

    private record GreenhouseLocation(String name) {
    }
}
