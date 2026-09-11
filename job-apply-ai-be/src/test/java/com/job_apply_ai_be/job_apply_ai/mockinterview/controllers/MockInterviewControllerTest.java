package com.job_apply_ai_be.job_apply_ai.mockinterview.controllers;

import com.job_apply_ai_be.job_apply_ai.TestcontainersConfiguration;
import com.job_apply_ai_be.job_apply_ai.common.ai.GptInterviewClient;
import com.job_apply_ai_be.job_apply_ai.job.entities.Job;
import com.job_apply_ai_be.job_apply_ai.job.repositories.JobRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integracao real: Postgres via Testcontainers, mas GptInterviewClient e
 * sempre mockado via @MockitoBean — nenhum teste aqui chama a API da OpenAI
 * de verdade. O que se ganha em relacao ao teste de servico (que nao existe
 * ainda pra essa feature): o fluxo HTTP completo, o IMockInterviewMapper real
 * (nao mockado) e a constraint/serializacao reais do banco.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class MockInterviewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JobRepository jobRepository;

    @MockitoBean
    private GptInterviewClient gptInterviewClient;

    @Test
    void startCreatesASessionWithFiveQuestionsFromTheMockedClient() throws Exception {
        UUID jobId = persistJob();
        when(gptInterviewClient.generateJson(anyString(), anyString())).thenReturn("""
                ["Pergunta 1","Pergunta 2","Pergunta 3","Pergunta 4","Pergunta 5"]
                """);

        mockMvc.perform(post("/api/v1/mock-interview/" + jobId + "/start"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.questions.length()").value(5))
                .andExpect(jsonPath("$.questions[0].question").value("Pergunta 1"))
                .andExpect(jsonPath("$.questions[0].answer").doesNotExist());
    }

    @Test
    void startOnANonexistentJobReturns404() throws Exception {
        mockMvc.perform(post("/api/v1/mock-interview/" + UUID.randomUUID() + "/start"))
                .andExpect(status().isNotFound());
    }

    @Test
    void answerCompletesTheSessionWithFeedbackFromTheMockedClient() throws Exception {
        UUID jobId = persistJob();
        when(gptInterviewClient.generateJson(anyString(), anyString())).thenReturn("""
                ["Q1","Q2","Q3","Q4","Q5"]
                """);
        String startResponse = mockMvc.perform(post("/api/v1/mock-interview/" + jobId + "/start"))
                .andReturn().getResponse().getContentAsString();
        String sessionId = com.jayway.jsonpath.JsonPath.read(startResponse, "$.id");

        when(gptInterviewClient.generateJson(anyString(), anyString())).thenReturn("""
                ["Feedback 1","Feedback 2","Feedback 3","Feedback 4","Feedback 5"]
                """);

        mockMvc.perform(post("/api/v1/mock-interview/session/" + sessionId + "/answer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"answers":["R1","R2","R3","R4","R5"]}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.questions[0].answer").value("R1"))
                .andExpect(jsonPath("$.questions[0].feedback").value("Feedback 1"));
    }

    @Test
    void answerWithFewerThanFiveAnswersReturns400() throws Exception {
        UUID jobId = persistJob();
        when(gptInterviewClient.generateJson(anyString(), anyString())).thenReturn("""
                ["Q1","Q2","Q3","Q4","Q5"]
                """);
        String startResponse = mockMvc.perform(post("/api/v1/mock-interview/" + jobId + "/start"))
                .andReturn().getResponse().getContentAsString();
        String sessionId = com.jayway.jsonpath.JsonPath.read(startResponse, "$.id");

        mockMvc.perform(post("/api/v1/mock-interview/session/" + sessionId + "/answer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"answers":["R1","R2"]}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void answeringAnAlreadyCompletedSessionReturns409() throws Exception {
        UUID jobId = persistJob();
        when(gptInterviewClient.generateJson(anyString(), anyString())).thenReturn("""
                ["Q1","Q2","Q3","Q4","Q5"]
                """);
        String startResponse = mockMvc.perform(post("/api/v1/mock-interview/" + jobId + "/start"))
                .andReturn().getResponse().getContentAsString();
        String sessionId = com.jayway.jsonpath.JsonPath.read(startResponse, "$.id");

        when(gptInterviewClient.generateJson(anyString(), anyString())).thenReturn("""
                ["F1","F2","F3","F4","F5"]
                """);
        String answers = """
                {"answers":["R1","R2","R3","R4","R5"]}
                """;
        mockMvc.perform(post("/api/v1/mock-interview/session/" + sessionId + "/answer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(answers))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/mock-interview/session/" + sessionId + "/answer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(answers))
                .andExpect(status().isConflict());
    }

    @Test
    void findByJobIdListsSessionsForThatJob() throws Exception {
        UUID jobId = persistJob();
        when(gptInterviewClient.generateJson(anyString(), anyString())).thenReturn("""
                ["Q1","Q2","Q3","Q4","Q5"]
                """);

        mockMvc.perform(post("/api/v1/mock-interview/" + jobId + "/start"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/mock-interview/" + jobId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].jobId").value(jobId.toString()));
    }

    private UUID persistJob() {
        Job job = new Job();
        job.setTitle("Senior Backend Engineer");
        job.setCompany("Acme");
        job.setDescription("Vaga de backend com Java e Spring");
        job.setUrl("https://boards.greenhouse.io/acme/jobs/mock-interview-" + System.nanoTime());
        job.setSource(com.job_apply_ai_be.job_apply_ai.common.enums.JobSource.GREENHOUSE);
        return jobRepository.saveAndFlush(job).getId();
    }
}
