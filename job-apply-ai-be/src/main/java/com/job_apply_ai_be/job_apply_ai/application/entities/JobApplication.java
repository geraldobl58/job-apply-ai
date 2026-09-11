package com.job_apply_ai_be.job_apply_ai.application.entities;

import com.job_apply_ai_be.job_apply_ai.job.entities.Job;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(
        name = "job_application",
        uniqueConstraints = {
                // 1 curriculo vigente por vaga — regenerar sobrescreve, nao duplica.
                @UniqueConstraint(name = "uk_job_application_job", columnNames = "job_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class JobApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "job_id", nullable = false, unique = true)
    private Job job;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private JobApplicationStatus status;

    /**
     * JSON serializado de ResumeContentDTO, um por idioma (SPEC 29). Nao
     * marcados nullable=false na JPA de proposito — toda geracao preenche os
     * dois juntos (ver JobApplicationService.generate), mas linhas antigas
     * migradas antes da SPEC 29 podem ter resumeContentEn nulo ate serem
     * regeneradas.
     */
    @Column(name = "resume_content_pt", columnDefinition = "TEXT")
    private String resumeContentPt;

    @Column(name = "resume_content_en", columnDefinition = "TEXT")
    private String resumeContentEn;

    /** JSON serializado de CoverLetterContentDTO (SPEC 07), um por idioma (SPEC 29) — null ate a 1a geracao da carta. */
    @Column(name = "cover_letter_content_pt", columnDefinition = "TEXT")
    private String coverLetterContentPt;

    @Column(name = "cover_letter_content_en", columnDefinition = "TEXT")
    private String coverLetterContentEn;

    @ElementCollection
    @CollectionTable(
            name = "job_application_ats_warning",
            joinColumns = @JoinColumn(name = "job_application_id")
    )
    @Column(name = "warning", nullable = false)
    @BatchSize(size = 20)
    private List<String> atsWarnings = new ArrayList<>();

    /** Preenchido pelo service no momento do POST /mark-sent. Null ate la (SPEC 12). */
    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    /** Preenchido pelo service no momento do POST /mark-responded. Null ate la (SPEC 12). */
    @Column(name = "responded_at")
    private LocalDateTime respondedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
