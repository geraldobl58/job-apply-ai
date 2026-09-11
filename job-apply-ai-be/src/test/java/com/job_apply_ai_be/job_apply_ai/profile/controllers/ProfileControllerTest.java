package com.job_apply_ai_be.job_apply_ai.profile.controllers;

import com.job_apply_ai_be.job_apply_ai.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integracao real: Postgres via Testcontainers. Cobre principalmente a
 * constraint uk_profile_email, que so uma chamada real ao banco valida de
 * verdade (o teste de servico mockado nunca chegaria a testar a constraint
 * em si, so o codigo Java que a antecede).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class ProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createPersistsTheProfileAndItAppearsInFindAll() throws Exception {
        mockMvc.perform(post("/api/v1/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validProfileJson("geraldo-it-1@example.com")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Geraldo Luiz"))
                .andExpect(jsonPath("$.experiences[0].title").value("Senior Software Engineer"));

        mockMvc.perform(get("/api/v1/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.email == 'geraldo-it-1@example.com')]").exists());
    }

    @Test
    void createWithADuplicateEmailReturns409() throws Exception {
        mockMvc.perform(post("/api/v1/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validProfileJson("geraldo-it-2@example.com")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validProfileJson("geraldo-it-2@example.com")))
                .andExpect(status().isConflict());
    }

    @Test
    void createWithMissingRequiredFieldsReturns400() throws Exception {
        mockMvc.perform(post("/api/v1/profile")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.name").exists())
                .andExpect(jsonPath("$.fields.email").exists())
                .andExpect(jsonPath("$.fields.description").exists());
    }

    private String validProfileJson(String email) {
        return """
                {
                  "name": "Geraldo Luiz",
                  "email": "%s",
                  "description": "Resumo profissional",
                  "skills": ["Java", "Spring"],
                  "experiences": [{
                    "title": "Senior Software Engineer",
                    "company": "Acme",
                    "startDate": "2020-01-01",
                    "responsibilities": ["Liderou o time de backend"]
                  }],
                  "educations": [{
                    "institution": "UFMG",
                    "degree": "Bacharelado em Ciencia da Computacao"
                  }]
                }
                """.formatted(email);
    }
}
