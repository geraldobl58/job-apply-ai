package com.job_apply_ai_be.job_apply_ai.job.repositories;

import com.job_apply_ai_be.job_apply_ai.job.entities.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface JobRepository extends JpaRepository<Job, UUID> {
    // Alimenta a tela "Saved Jobs"
    List<Job> findBySavedTrueOrderByCreatedAtDesc();

    // Deduplicacao do cadastro manual: a url é unique, entao checar antes evita o 500 do banco
    boolean existsByUrl(String url);

    // Deduplicacao do coletor. Uma rodada traz centenas de vagas; chamar
    // existsByUrl pra cada uma seriam centenas de SELECTs. Uma consulta so,
    // trazendo apenas a coluna url, resolve tudo em memoria.
    @Query("select j.url from Job j")
    Set<String> findAllUrls();

    // matchScore nulo (vaga ainda sem Profile pra comparar) nunca e filtrado.
    // remoteOnly=false não aplica o filtro de região (SPEC 05).
    @Query("""
            select j from Job j
            where (j.matchScore is null or j.matchScore >= :minScore)
            and (:remoteOnly = false or j.remoteEligibleLatam = true)
            order by j.createdAt desc
            """)
    List<Job> findAllByMinScoreAndRemoteOnly(@Param("minScore") double minScore, @Param("remoteOnly") boolean remoteOnly);
}
