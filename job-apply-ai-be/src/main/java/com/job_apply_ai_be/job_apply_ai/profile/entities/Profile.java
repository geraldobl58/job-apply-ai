package com.job_apply_ai_be.job_apply_ai.profile.entities;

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
        name = "profile",
        uniqueConstraints = {
                // O email identifica o dono do CV. Sem isso, um POST repetido cria
                // um segundo perfil silenciosamente e o matching passa a ter dois donos.
                @UniqueConstraint(name = "uk_profile_email", columnNames = "email")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Profile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "email", nullable = false)
    private String email;

    /** "Senior Software Architect | Full Stack Developer" — o ATS le isso como cargo alvo. */
    @Column(name = "headline")
    private String headline;

    @Column(name = "location")
    private String location;

    @Column(name = "phone")
    private String phone;

    @Column(name = "linkedin_url")
    private String linkedinUrl;

    @Column(name = "github_url")
    private String githubUrl;

    @Column(name = "portfolio_url")
    private String portfolioUrl;

    /** Professional Summary. */
    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @ElementCollection
    @CollectionTable(
            name = "profile_skill",
            joinColumns = @JoinColumn(name = "profile_id")
    )
    @Column(name = "skill", nullable = false)
    @BatchSize(size = 20)
    private List<String> skills = new ArrayList<>();

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("startDate DESC")
    @BatchSize(size = 20)
    private List<Experience> experiences = new ArrayList<>();

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("endDate DESC")
    @BatchSize(size = 20)
    private List<Education> educations = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /** Mantem os dois lados da relacao em sincronia — sem isso profile_id fica nulo no insert. */
    public void addExperience(Experience experience) {
        experience.setProfile(this);
        this.experiences.add(experience);
    }

    public void addEducation(Education education) {
        education.setProfile(this);
        this.educations.add(education);
    }
}
