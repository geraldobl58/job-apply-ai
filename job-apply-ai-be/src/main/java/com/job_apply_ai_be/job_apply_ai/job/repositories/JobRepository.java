package com.job_apply_ai_be.job_apply_ai.job.repositories;

import com.job_apply_ai_be.job_apply_ai.common.enums.JobSource;
import com.job_apply_ai_be.job_apply_ai.common.enums.WorkMode;
import com.job_apply_ai_be.job_apply_ai.job.entities.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Set;
import java.util.UUID;

public interface JobRepository extends JpaRepository<Job, UUID> {
    // Deduplicacao do cadastro manual: a url é unique, entao checar antes evita o 500 do banco
    boolean existsByUrl(String url);

    // Deduplicacao do coletor. Uma rodada traz centenas de vagas; chamar
    // existsByUrl pra cada uma seriam centenas de SELECTs. Uma consulta so,
    // trazendo apenas a coluna url, resolve tudo em memoria.
    @Query("select j.url from Job j")
    Set<String> findAllUrls();

    // matchScore nulo (vaga ainda sem Profile pra comparar) nunca e filtrado.
    // remoteOnly=false não aplica o filtro de região (SPEC 05). Os demais
    // filtros sao opcionais — :param is null pula a condicao (SPEC 11).
    // Sem "order by": a ordenacao vem do Pageable, montado no service a
    // partir de JobSortField (nunca um nome de campo cru da query string).
    @Query("""
            select j from Job j
            where (j.matchScore is null or j.matchScore >= :minScore)
            and (:remoteOnly = false or j.remoteEligibleLatam = true)
            and (:saved is null or j.saved = :saved)
            and (:company is null or lower(j.company) like lower(concat('%', cast(:company as string), '%')))
            and (:location is null or lower(j.location) like lower(concat('%', cast(:location as string), '%')))
            and (:source is null or j.source = :source)
            and (:workMode is null or j.workMode = :workMode)
            """)
    Page<Job> findFiltered(
            @Param("minScore") double minScore,
            @Param("remoteOnly") boolean remoteOnly,
            @Param("saved") Boolean saved,
            @Param("company") String company,
            @Param("location") String location,
            @Param("source") JobSource source,
            @Param("workMode") WorkMode workMode,
            Pageable pageable);
}
