package com.job_apply_ai_be.job_apply_ai.job.controllers;

import com.job_apply_ai_be.job_apply_ai.TestcontainersConfiguration;
import com.job_apply_ai_be.job_apply_ai.profile.entities.Profile;
import com.job_apply_ai_be.job_apply_ai.profile.repositories.ProfileRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.hamcrest.Matchers.greaterThan;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integracao real: Postgres via Testcontainers, sem mock nenhum na camada de
 * persistencia — o objetivo e cobrir o que o teste unitario de JobService não
 * cobre (constraints reais do banco, a query JPQL de findFiltered rodando de
 * verdade). Nenhuma chamada de IA aqui — o matching não depende da Claude.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class JobControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProfileRepository profileRepository;

    @Test
    void createPersistsTheJobAndItCanBeFetchedById() throws Exception {
        String response = mockMvc.perform(post("/api/v1/job")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJobJson("https://boards.greenhouse.io/acme/jobs/1")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Senior Backend Engineer"))
                .andReturn().getResponse().getContentAsString();

        String id = com.jayway.jsonpath.JsonPath.read(response, "$.id");

        mockMvc.perform(get("/api/v1/job/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.company").value("Acme"));
    }

    @Test
    void createWithADuplicateUrlReturns409() throws Exception {
        String url = "https://boards.greenhouse.io/acme/jobs/2";
        mockMvc.perform(post("/api/v1/job")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJobJson(url)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/job")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJobJson(url)))
                .andExpect(status().isConflict());
    }

    @Test
    void createWithMissingRequiredFieldsReturns400() throws Exception {
        mockMvc.perform(post("/api/v1/job")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.title").exists())
                .andExpect(jsonPath("$.fields.url").exists());
    }

    @Test
    void findAllFiltersByMinScoreUsingTheRealMatchQueryAndARealProfile() throws Exception {
        Profile profile = new Profile();
        profile.setName("Geraldo Luiz");
        profile.setEmail("geraldo-it-" + System.nanoTime() + "@example.com");
        profile.setDescription("Resumo");
        profile.setSkills(List.of("Java"));
        profileRepository.saveAndFlush(profile);

        // Menciona a skill do perfil -> 1/1 = 100%.
        mockMvc.perform(post("/api/v1/job")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Match Job",
                                  "company": "Acme",
                                  "description": "Vaga que exige experiencia solida em Java",
                                  "url": "https://boards.greenhouse.io/acme/jobs/match",
                                  "source": "GREENHOUSE"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.matchScore").value(100.0));

        // Nao menciona nenhuma skill do perfil -> 0/1 = 0%.
        mockMvc.perform(post("/api/v1/job")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "No Match Job",
                                  "company": "Acme",
                                  "description": "Vaga de marketing digital, sem nada tecnico",
                                  "url": "https://boards.greenhouse.io/acme/jobs/no-match",
                                  "source": "GREENHOUSE"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.matchScore").value(0.0));

        mockMvc.perform(get("/api/v1/job")
                        .param("minScore", "50")
                        .param("size", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].title", org.hamcrest.Matchers.hasItem("Match Job")))
                .andExpect(jsonPath("$.content[*].title", org.hamcrest.Matchers.not(org.hamcrest.Matchers.hasItem("No Match Job"))))
                .andExpect(jsonPath("$.totalElements").value(greaterThan(0)));
    }

    @Test
    void toggleSavedFlipsTheFlag() throws Exception {
        String response = mockMvc.perform(post("/api/v1/job")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJobJson("https://boards.greenhouse.io/acme/jobs/saved")))
                .andReturn().getResponse().getContentAsString();
        String id = com.jayway.jsonpath.JsonPath.read(response, "$.id");

        mockMvc.perform(post("/api/v1/job/" + id + "/saved"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saved").value(true));

        mockMvc.perform(post("/api/v1/job/" + id + "/saved"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saved").value(false));
    }

    @Test
    void deleteRemovesTheJob() throws Exception {
        String response = mockMvc.perform(post("/api/v1/job")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJobJson("https://boards.greenhouse.io/acme/jobs/delete")))
                .andReturn().getResponse().getContentAsString();
        String id = com.jayway.jsonpath.JsonPath.read(response, "$.id");

        mockMvc.perform(delete("/api/v1/job/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/job/" + id))
                .andExpect(status().isNotFound());
    }

    private String validJobJson(String url) {
        return jobJsonWithDescription(url, "Vaga generica de backend");
    }

    private String jobJsonWithDescription(String url, String description) {
        return """
                {
                  "title": "Senior Backend Engineer",
                  "company": "Acme",
                  "description": "%s",
                  "url": "%s",
                  "source": "GREENHOUSE"
                }
                """.formatted(description, url);
    }
}
