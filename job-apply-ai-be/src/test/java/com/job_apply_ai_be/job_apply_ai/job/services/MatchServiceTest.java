package com.job_apply_ai_be.job_apply_ai.job.services;

import com.job_apply_ai_be.job_apply_ai.job.entities.Job;
import com.job_apply_ai_be.job_apply_ai.profile.entities.Profile;
import com.job_apply_ai_be.job_apply_ai.profile.repositories.ProfileRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MatchServiceTest {

    @Mock
    private ProfileRepository profileRepository;

    @InjectMocks
    private MatchService matchService;

    @Test
    void calculateScoreReturnsNullWhenNoProfileExists() {
        when(profileRepository.findAll()).thenReturn(List.of());

        Double score = matchService.calculateScore(jobWithDescription("Vaga de React e Node"));

        assertThat(score).isNull();
    }

    @Test
    void calculateScoreReturnsNullWhenProfileHasNoSkills() {
        when(profileRepository.findAll()).thenReturn(List.of(profileWithSkills(List.of())));

        Double score = matchService.calculateScore(jobWithDescription("Vaga de React e Node"));

        assertThat(score).isNull();
    }

    @Test
    void calculateScoreIsThePercentageOfProfileSkillsFoundInTheJobDescription() {
        when(profileRepository.findAll())
                .thenReturn(List.of(profileWithSkills(List.of("React", "Node", "Kubernetes", "Go"))));

        // 2 das 4 skills (React, Node) aparecem na descricao -> 50%.
        Double score = matchService.calculateScore(jobWithDescription("Vaga de React e Node.js pra time backend"));

        assertThat(score).isEqualTo(50.0);
    }

    @Test
    void calculateScoreMatchesSkillsThroughSynonymNormalization() {
        // "React.js" no perfil e "ReactJS" na vaga sao a mesma skill normalizada.
        when(profileRepository.findAll()).thenReturn(List.of(profileWithSkills(List.of("React.js"))));

        Double score = matchService.calculateScore(jobWithDescription("Procuramos alguem com experiencia em ReactJS"));

        assertThat(score).isEqualTo(100.0);
    }

    @Test
    void calculateScoreIsZeroWhenNoSkillMatches() {
        when(profileRepository.findAll()).thenReturn(List.of(profileWithSkills(List.of("Rust"))));

        Double score = matchService.calculateScore(jobWithDescription("Vaga de React e Node"));

        assertThat(score).isEqualTo(0.0);
    }

    private Profile profileWithSkills(List<String> skills) {
        Profile profile = new Profile();
        profile.setSkills(skills);
        return profile;
    }

    private Job jobWithDescription(String description) {
        Job job = new Job();
        job.setDescription(description);
        return job;
    }
}
