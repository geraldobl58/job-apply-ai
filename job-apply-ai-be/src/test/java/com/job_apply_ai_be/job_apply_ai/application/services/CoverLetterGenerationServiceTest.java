package com.job_apply_ai_be.job_apply_ai.application.services;

import com.job_apply_ai_be.job_apply_ai.application.dto.CoverLetterContentDTO;
import com.job_apply_ai_be.job_apply_ai.common.ai.ClaudeClient;
import com.job_apply_ai_be.job_apply_ai.common.enums.Language;
import com.job_apply_ai_be.job_apply_ai.common.exceptions.AiGenerationException;
import com.job_apply_ai_be.job_apply_ai.job.entities.Job;
import com.job_apply_ai_be.job_apply_ai.profile.entities.Profile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/** ClaudeClient sempre mockado — nenhum teste aqui chama a API real (SPEC 32). */
@ExtendWith(MockitoExtension.class)
class CoverLetterGenerationServiceTest {

    @Mock
    private ClaudeClient claudeClient;

    private CoverLetterGenerationService coverLetterGenerationService;

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = JsonMapper.builder().build();
        coverLetterGenerationService = new CoverLetterGenerationService(claudeClient, objectMapper);
    }

    @Test
    void generateParsesTheJsonReturnedByClaudeIntoACoverLetterContentDTO() {
        when(claudeClient.generateJson(anyString(), anyString()))
                .thenReturn("""
                        {"paragraphs":["Paragrafo de introducao","Paragrafo de fechamento"]}
                        """);

        CoverLetterContentDTO content = coverLetterGenerationService.generate(profile(), job(), Language.PT);

        assertThat(content.paragraphs()).hasSize(2);
    }

    @Test
    void generateInstructsClaudeToWriteInPortugueseWhenLanguageIsPt() {
        when(claudeClient.generateJson(anyString(), anyString())).thenReturn(validCoverLetterJson());

        coverLetterGenerationService.generate(profile(), job(), Language.PT);

        ArgumentCaptor<String> systemPrompt = ArgumentCaptor.forClass(String.class);
        Mockito.verify(claudeClient).generateJson(systemPrompt.capture(), anyString());
        assertThat(systemPrompt.getValue()).contains("PORTUGUES");
    }

    @Test
    void generateInstructsClaudeToWriteInEnglishWhenLanguageIsEn() {
        when(claudeClient.generateJson(anyString(), anyString())).thenReturn(validCoverLetterJson());

        coverLetterGenerationService.generate(profile(), job(), Language.EN);

        ArgumentCaptor<String> systemPrompt = ArgumentCaptor.forClass(String.class);
        Mockito.verify(claudeClient).generateJson(systemPrompt.capture(), anyString());
        assertThat(systemPrompt.getValue()).contains("ENGLISH");
    }

    @Test
    void generateThrowsAiGenerationExceptionWhenClaudeRepliesWithInvalidJson() {
        when(claudeClient.generateJson(anyString(), anyString())).thenReturn("nao e json");

        assertThatThrownBy(() -> coverLetterGenerationService.generate(profile(), job(), Language.PT))
                .isInstanceOf(AiGenerationException.class);
    }

    private String validCoverLetterJson() {
        return """
                {"paragraphs":["Paragrafo unico"]}
                """;
    }

    private Profile profile() {
        Profile profile = new Profile();
        profile.setName("Geraldo Luiz");
        profile.setHeadline("Senior Software Engineer");
        profile.setDescription("Profissional com experiencia em backend");
        profile.setSkills(List.of("Java", "Spring"));
        return profile;
    }

    private Job job() {
        Job job = new Job();
        job.setTitle("Senior Backend Engineer");
        job.setCompany("Stripe");
        job.setDescription("Procuramos alguem com experiencia em Java e Spring");
        return job;
    }
}
