package com.job_apply_ai_be.job_apply_ai.application.controllers;

import com.job_apply_ai_be.job_apply_ai.TestcontainersConfiguration;
import com.job_apply_ai_be.job_apply_ai.common.ai.ClaudeClient;
import com.job_apply_ai_be.job_apply_ai.job.entities.Job;
import com.job_apply_ai_be.job_apply_ai.job.repositories.JobRepository;
import com.job_apply_ai_be.job_apply_ai.profile.entities.Profile;
import com.job_apply_ai_be.job_apply_ai.profile.repositories.ProfileRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integracao real: Postgres via Testcontainers, mas ClaudeClient e sempre
 * mockado via @MockitoBean — nenhum teste aqui gasta chamada paga a API.
 * ResumeGenerationService/CoverLetterGenerationService/IApplicationMapper
 * (MapStruct de verdade, nao mockado) rodam de verdade, entao isso cobre a
 * serializacao/deserializacao JSON real que o teste de servico mockado
 * (JobApplicationServiceTest) nao alcanca.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class ApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @MockitoBean
    private ClaudeClient claudeClient;

    @Test
    void generateCreatesAJobApplicationWithBothLanguagesFromTheMockedClient() throws Exception {
        UUID jobId = persistJob();
        persistProfile();
        when(claudeClient.generateJson(anyString(), anyString())).thenReturn(validResumeJson());

        mockMvc.perform(post("/api/v1/application/" + jobId + "/generate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("GENERATED"))
                .andExpect(jsonPath("$.resumeContentPt.headline").value("Senior Backend Engineer"))
                .andExpect(jsonPath("$.resumeContentEn.headline").value("Senior Backend Engineer"))
                .andExpect(jsonPath("$.atsWarnings").isArray());
    }

    @Test
    void generateOnANonexistentJobReturns404() throws Exception {
        mockMvc.perform(post("/api/v1/application/" + UUID.randomUUID() + "/generate"))
                .andExpect(status().isNotFound());
    }

    @Test
    void generateWithoutAProfileReturns404() throws Exception {
        UUID jobId = persistJob();
        mockMvc.perform(post("/api/v1/application/" + jobId + "/generate"))
                .andExpect(status().isNotFound());
    }

    @Test
    void fullLifecycleFromGenerateToRespondedPersistsEachTransition() throws Exception {
        UUID jobId = persistJob();
        persistProfile();
        when(claudeClient.generateJson(anyString(), anyString()))
                .thenReturn(validResumeJson())
                .thenReturn(validResumeJson())
                .thenReturn(validCoverLetterJson())
                .thenReturn(validCoverLetterJson());

        mockMvc.perform(post("/api/v1/application/" + jobId + "/generate"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/application/" + jobId + "/generate-cover-letter"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coverLetterContentPt.paragraphs.length()").value(1));

        mockMvc.perform(post("/api/v1/application/" + jobId + "/submit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("AWAITING_APPROVAL"));

        mockMvc.perform(post("/api/v1/application/" + jobId + "/approve"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        // Aprovar de novo (ja esta APPROVED, nao AWAITING_APPROVAL) tem que ser
        // rejeitado — prova que a maquina de estados vale contra o status
        // persistido de verdade no banco, nao um mock de repositorio.
        mockMvc.perform(post("/api/v1/application/" + jobId + "/approve"))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/v1/application/" + jobId + "/mark-sent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SENT"))
                .andExpect(jsonPath("$.sentAt").exists());

        mockMvc.perform(post("/api/v1/application/" + jobId + "/mark-responded"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESPONDED"))
                .andExpect(jsonPath("$.respondedAt").exists());

        mockMvc.perform(get("/api/v1/application/" + jobId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESPONDED"));
    }

    @Test
    void resumeDocxDownloadsARealDocxFileInTheRequestedLanguage() throws Exception {
        UUID jobId = persistJob();
        persistProfile();
        when(claudeClient.generateJson(anyString(), anyString())).thenReturn(validResumeJson());

        mockMvc.perform(post("/api/v1/application/" + jobId + "/generate"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/application/" + jobId + "/resume.docx").param("lang", "EN"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document"));
    }

    private UUID persistJob() {
        Job job = new Job();
        job.setTitle("Senior Backend Engineer");
        job.setCompany("Acme");
        job.setDescription("Vaga de backend com Java e Spring");
        job.setUrl("https://boards.greenhouse.io/acme/jobs/application-" + System.nanoTime());
        job.setSource(com.job_apply_ai_be.job_apply_ai.common.enums.JobSource.GREENHOUSE);
        return jobRepository.saveAndFlush(job).getId();
    }

    private void persistProfile() {
        Profile profile = new Profile();
        profile.setName("Geraldo Luiz");
        profile.setEmail("geraldo-app-it-" + System.nanoTime() + "@example.com");
        profile.setDescription("Resumo profissional");
        profile.setSkills(List.of("Java", "Spring"));
        profileRepository.saveAndFlush(profile);
    }

    private String validResumeJson() {
        return """
                {"headline":"Senior Backend Engineer","summary":"Resumo","skills":["Java"],
                 "experiences":[{"title":"Engineer","company":"Acme","startDate":"01/2020","endDate":"Present","bullets":["fez X"]}],
                 "educations":[{"institution":"UFMG","degree":"Bacharelado","period":"2015 - 2019"}]}
                """;
    }

    private String validCoverLetterJson() {
        return """
                {"paragraphs":["Paragrafo unico"]}
                """;
    }
}
