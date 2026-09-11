package com.job_apply_ai_be.job_apply_ai.job.services;

import com.job_apply_ai_be.job_apply_ai.common.enums.JobSource;
import com.job_apply_ai_be.job_apply_ai.common.scraping.CollectorProperties;
import com.job_apply_ai_be.job_apply_ai.common.scraping.JobBoardClient;
import com.job_apply_ai_be.job_apply_ai.common.scraping.JobText;
import com.job_apply_ai_be.job_apply_ai.common.scraping.RawJob;
import com.job_apply_ai_be.job_apply_ai.job.dto.CollectionResultDTO;
import com.job_apply_ai_be.job_apply_ai.job.entities.Job;
import com.job_apply_ai_be.job_apply_ai.job.mapper.IJobMapper;
import com.job_apply_ai_be.job_apply_ai.job.repositories.JobRepository;
import com.job_apply_ai_be.job_apply_ai.job.services.impl.IJobCollectorImpl;
import com.job_apply_ai_be.job_apply_ai.job.services.impl.IMatchImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Orquestra a coleta: pergunta pra cada ATS quais vagas existem, joga fora o
 * que ja esta no banco e grava o resto.
 *
 * Fica aqui e nao em common/scraping de proposito. Os clients de scraping nao
 * conhecem JPA — eles so sabem falar HTTP e devolver RawJob. Quem conhece a
 * entidade Job e o repositorio é a feature job. Assim common nunca depende de
 * uma feature, so o contrario.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class JobCollectorService implements IJobCollectorImpl {

    /**
     * O Spring injeta todos os @Component que implementam JobBoardClient.
     * Criar um client novo (Jobot, Wellfound...) basta pra ele entrar na
     * coleta — esta classe nao muda.
     */
    private final List<JobBoardClient> clients;

    private final CollectorProperties properties;
    private final JobRepository jobRepository;
    private final IJobMapper jobMapper;
    private final IMatchImpl matchService;

    /**
     * Sem @Transactional de proposito.
     *
     * A busca é HTTP e pode levar dezenas de segundos. Abrir a transacao antes
     * dela seguraria uma conexao do pool o tempo todo esperando a rede. Aqui a
     * transacao so existe dentro do saveAll, no fim.
     */
    @Override
    public CollectionResultDTO collect() {
        List<RawJob> rawJobs = fetchAll();
        return persistNew(rawJobs);
    }

    private List<RawJob> fetchAll() {
        List<RawJob> rawJobs = new ArrayList<>();

        for (JobBoardClient client : clients) {
            for (String board : boardsFor(client.source())) {
                rawJobs.addAll(client.fetch(board));
            }
        }

        return rawJobs;
    }

    private CollectionResultDTO persistNew(List<RawJob> rawJobs) {
        // Uma consulta so pra saber tudo que ja existe, em vez de um SELECT por vaga.
        Set<String> knownUrls = new HashSet<>(jobRepository.findAllUrls());

        List<Job> toCreate = new ArrayList<>();
        for (RawJob rawJob : rawJobs) {
            // O add devolve false quando a url ja estava no conjunto. Isso cobre
            // os dois casos de uma vez: vaga ja gravada em rodadas anteriores e
            // vaga repetida dentro da propria rodada (duas empresas, mesmo link).
            if (knownUrls.add(rawJob.url())) {
                Job job = jobMapper.toEntity(rawJob);
                job.setMatchScore(matchService.calculateScore(job));
                job.setRemoteEligibleLatam(
                        JobText.parseRemoteEligibility(job.getWorkMode(), job.getLocation(), job.getDescription())
                );
                toCreate.add(job);
            }
        }

        jobRepository.saveAll(toCreate);

        CollectionResultDTO result = new CollectionResultDTO(
                rawJobs.size(),
                toCreate.size(),
                rawJobs.size() - toCreate.size()
        );
        log.info("Coleta finalizada: {} recebidas, {} novas, {} duplicadas",
                result.fetched(), result.created(), result.duplicates());
        return result;
    }

    private List<String> boardsFor(JobSource source) {
        return switch (source) {
            case GREENHOUSE -> properties.getGreenhouse().getBoards();
            case LEVER -> properties.getLever().getBoards();
            case ASHBY -> properties.getAshby().getBoards();
            // Fontes sem client automatico ainda (cadastro manual, Fase 7).
            default -> List.of();
        };
    }
}
