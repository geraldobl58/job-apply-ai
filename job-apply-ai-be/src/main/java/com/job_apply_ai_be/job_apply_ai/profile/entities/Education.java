package com.job_apply_ai_be.job_apply_ai.profile.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "education")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Education {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profile_id", nullable = false)
    private Profile profile;

    /** "Rocketseat", "Senac SP", "4Linux". */
    @Column(name = "institution", nullable = false)
    private String institution;

    /** "Associate Degree in AI and Digital Automation". */
    @Column(name = "degree", nullable = false)
    private String degree;

    /** "Artificial Intelligence", "Web Development". */
    @Column(name = "field_of_study")
    private String fieldOfStudy;

    @Column(name = "start_date")
    private LocalDate startDate;

    /** Data de conclusao; nula enquanto o curso estiver em andamento. */
    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "in_progress", nullable = false)
    private boolean inProgress;

    /** Detalhes livres: "Docker, K8s, Terraform, AWS". */
    @Column(name = "description", length = 1000)
    private String description;
}
