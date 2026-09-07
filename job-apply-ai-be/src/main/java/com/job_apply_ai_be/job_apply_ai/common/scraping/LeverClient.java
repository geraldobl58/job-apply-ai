package com.job_apply_ai_be.job_apply_ai.common.scraping;

import com.job_apply_ai_be.job_apply_ai.common.enums.JobSource;
import com.job_apply_ai_be.job_apply_ai.common.enums.WorkMode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;

/**
 * Le o board publico do Lever.
 *
 * GET https://api.lever.co/v0/postings/{board}?mode=json
 *
 * Diferencas praticas em relacao ao Greenhouse:
 * - devolve um array na raiz, nao um objeto com "jobs"
 * - ja entrega a descricao em texto puro (descriptionPlain), sem HTML pra limpar
 * - tem workplaceType explicito ("remote"/"hybrid"/"onsite"), entao nao precisa adivinhar
 * - nao manda o nome da empresa: o board token é a unica fonte
 */
@Component
@Slf4j
public class LeverClient implements JobBoardClient {

    private static final String POSTINGS_URL = "https://api.lever.co/v0/postings/{board}?mode=json";

    private static final int LOCATION_MAX_LENGTH = 255;
    private static final int EXTERNAL_ID_MAX_LENGTH = 100;

    private final RestClient restClient;

    public LeverClient(RestClient collectorRestClient) {
        this.restClient = collectorRestClient;
    }

    @Override
    public JobSource source() {
        return JobSource.LEVER;
    }

    @Override
    public List<RawJob> fetch(String board) {
        List<LeverPosting> postings;
        try {
            postings = restClient.get()
                    .uri(POSTINGS_URL, board)
                    .retrieve()
                    // O JSON é um array na raiz. Sem o ParameterizedTypeReference o
                    // generic se perde no runtime e o Jackson devolveria List<Map>.
                    .body(new ParameterizedTypeReference<List<LeverPosting>>() {
                    });
        } catch (RestClientException ex) {
            log.warn("Lever: falha ao buscar o board '{}': {}", board, ex.getMessage());
            return List.of();
        }

        if (postings == null) {
            log.warn("Lever: board '{}' respondeu sem vagas", board);
            return List.of();
        }

        List<RawJob> jobs = postings.stream()
                .map(posting -> toRawJob(posting, board))
                .filter(RawJob::isComplete)
                .toList();

        log.info("Lever: board '{}' -> {} vagas validas de {} recebidas",
                board, jobs.size(), postings.size());
        return jobs;
    }

    private RawJob toRawJob(LeverPosting posting, String board) {
        String location = posting.categories() != null ? posting.categories().location() : null;
        String commitment = posting.categories() != null ? posting.categories().commitment() : null;

        return new RawJob(
                posting.text(),
                capitalize(board),
                posting.descriptionPlain(),
                posting.hostedUrl(),
                JobSource.LEVER,
                JobText.truncate(posting.id(), EXTERNAL_ID_MAX_LENGTH),
                JobText.truncate(location, LOCATION_MAX_LENGTH),
                resolveWorkMode(posting.workplaceType(), location, commitment),
                toLocalDate(posting.createdAt())
        );
    }

    /**
     * O campo explicito manda; a heuristica de texto é so o plano B, pra quando
     * a empresa nao preencheu workplaceType.
     */
    private WorkMode resolveWorkMode(String workplaceType, String location, String commitment) {
        if (workplaceType != null) {
            try {
                return WorkMode.valueOf(workplaceType.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ex) {
                // Ex.: "unspecified" — cai na heuristica abaixo.
                log.debug("Lever: workplaceType desconhecido '{}'", workplaceType);
            }
        }
        return JobText.parseWorkMode(location, commitment);
    }

    /** O Lever manda a data como epoch em milissegundos. */
    private LocalDate toLocalDate(Long epochMillis) {
        if (epochMillis == null) {
            return null;
        }
        return Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private String capitalize(String value) {
        if (value == null || value.isBlank()) {
            return value;
        }
        return value.substring(0, 1).toUpperCase(Locale.ROOT) + value.substring(1);
    }

    private record LeverPosting(
            String id,
            /** No Lever o titulo da vaga se chama "text". */
            String text,
            String descriptionPlain,
            String hostedUrl,
            String workplaceType,
            Long createdAt,
            LeverCategories categories
    ) {
    }

    private record LeverCategories(String location, String commitment, String team) {
    }
}
