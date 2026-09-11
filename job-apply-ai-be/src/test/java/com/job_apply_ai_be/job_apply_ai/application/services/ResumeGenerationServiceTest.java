package com.job_apply_ai_be.job_apply_ai.application.services;

import com.job_apply_ai_be.job_apply_ai.application.dto.ResumeContentDTO;
import com.job_apply_ai_be.job_apply_ai.common.ai.ClaudeClient;
import com.job_apply_ai_be.job_apply_ai.common.enums.Language;
import com.job_apply_ai_be.job_apply_ai.common.exceptions.AiGenerationException;
import com.job_apply_ai_be.job_apply_ai.job.entities.Job;
import com.job_apply_ai_be.job_apply_ai.profile.entities.Experience;
import com.job_apply_ai_be.job_apply_ai.profile.entities.Profile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * ClaudeClient e sempre mockado aqui — nenhum teste desta classe chama a API real,
 * exatamente o ponto da SPEC 32 (testar a camada de geracao sem gastar dinheiro).
 */
@ExtendWith(MockitoExtension.class)
class ResumeGenerationServiceTest {

    @Mock
    private ClaudeClient claudeClient;

    private ResumeGenerationService resumeGenerationService;

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = JsonMapper.builder().build();
        resumeGenerationService = new ResumeGenerationService(claudeClient, objectMapper);
    }

    @Test
    void generateParsesTheJsonReturnedByClaudeIntoAResumeContentDTO() {
        when(claudeClient.generateJson(anyString(), anyString())).thenReturn("""
                {"headline":"Senior Backend Engineer","summary":"Resumo","skills":["Java"],
                 "experiences":[{"title":"Engineer","company":"Acme","startDate":"01/2020","endDate":"Present","bullets":["fez X"]}],
                 "educations":[{"institution":"UFMG","degree":"Bacharelado","period":"2015 - 2019"}]}
                """);

        ResumeContentDTO content = resumeGenerationService.generate(profile(), job(), Language.PT);

        assertThat(content.headline()).isEqualTo("Senior Backend Engineer");
        assertThat(content.experiences()).hasSize(1);
        assertThat(content.experiences().getFirst().company()).isEqualTo("Acme");
    }

    @Test
    void generateInstructsClaudeToWriteInPortugueseWhenLanguageIsPt() {
        when(claudeClient.generateJson(anyString(), anyString())).thenReturn(validResumeJson());

        resumeGenerationService.generate(profile(), job(), Language.PT);

        ArgumentCaptor<String> systemPrompt = ArgumentCaptor.forClass(String.class);
        org.mockito.Mockito.verify(claudeClient).generateJson(systemPrompt.capture(), anyString());
        assertThat(systemPrompt.getValue()).contains("PORTUGUES");
    }

    @Test
    void generateInstructsClaudeToWriteInEnglishWhenLanguageIsEn() {
        when(claudeClient.generateJson(anyString(), anyString())).thenReturn(validResumeJson());

        resumeGenerationService.generate(profile(), job(), Language.EN);

        ArgumentCaptor<String> systemPrompt = ArgumentCaptor.forClass(String.class);
        org.mockito.Mockito.verify(claudeClient).generateJson(systemPrompt.capture(), anyString());
        assertThat(systemPrompt.getValue()).contains("ENGLISH");
    }

    @Test
    void generateThrowsAiGenerationExceptionWhenClaudeRepliesWithInvalidJson() {
        when(claudeClient.generateJson(anyString(), anyString())).thenReturn("isso nao e um JSON");

        assertThatThrownBy(() -> resumeGenerationService.generate(profile(), job(), Language.PT))
                .isInstanceOf(AiGenerationException.class);
    }

    private String validResumeJson() {
        return """
                {"headline":"H","summary":"S","skills":["Java"],
                 "experiences":[{"title":"Engineer","company":"Acme","startDate":"01/2020","endDate":"Present","bullets":["x"]}],
                 "educations":[{"institution":"UFMG","degree":"Bacharelado","period":"2015 - 2019"}]}
                """;
    }

    private Profile profile() {
        Profile profile = new Profile();
        profile.setName("Geraldo Luiz");
        profile.setHeadline("Senior Software Engineer");
        profile.setDescription("Profissional com experiencia em backend");
        profile.setSkills(List.of("Java", "Spring"));

        Experience experience = new Experience();
        experience.setTitle("Backend Engineer");
        experience.setCompany("Acme");
        experience.setStartDate(LocalDate.of(2020, 1, 1));
        experience.setResponsibilities(List.of("Liderou o time de backend"));
        profile.addExperience(experience);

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
