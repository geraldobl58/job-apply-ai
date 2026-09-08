package com.job_apply_ai_be.job_apply_ai.job.entities;

import com.job_apply_ai_be.job_apply_ai.common.enums.JobSource;
import com.job_apply_ai_be.job_apply_ai.common.enums.WorkMode;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "job",
        uniqueConstraints = {
                // Sem isso, cada rodada do coletor reinsere as mesmas vagas.
                @UniqueConstraint(name = "uk_job_url", columnNames = "url")
        },
        indexes = {
                @Index(name = "idx_job_source_external_id", columnList = "source, external_id"),
                @Index(name = "idx_job_created_at", columnList = "created_at"),
                @Index(name = "idx_job_match_score", columnList = "match_score")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "company", nullable = false)
    private String company;

    @Column(name = "description", columnDefinition = "TEXT", nullable = false)
    private String description;

    /** URL canonica da vaga — é a chave de deduplicacao do coletor. */
    @Column(name = "url", nullable = false, length = 1000)
    private String url;

    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false, length = 30)
    private JobSource source;

    /** Id da vaga no ATS de origem (Greenhouse/Lever/ETC). Nulo quando cadastrada a mao. */
    @Column(name = "external_id", length = 100)
    private String externalId;

    @Column(name = "location")
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(name = "work_mode", length = 20)
    private WorkMode workMode;

    /** Data de publicacao informada pela fonte — serve pra descartar vaga velha. */
    @Column(name = "posted_at")
    private LocalDate postedAt;

    /** Nulo enquanto a vaga nao passou pelo matching da Fase 3. */
    @Column(name = "match_score")
    private Double matchScore;

    /**
     * true = aceita Brasil/LATAM; false = restrita a outra regiao; null = nao
     * e REMOTE, ou e REMOTE mas nao achou nenhum sinal geografico no texto.
     */
    @Column(name = "remote_eligible_latam")
    private Boolean remoteEligibleLatam;

    @Column(name = "saved", nullable = false)
    private boolean saved;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
