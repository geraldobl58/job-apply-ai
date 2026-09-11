package com.job_apply_ai_be.job_apply_ai.application.services;

import com.job_apply_ai_be.job_apply_ai.application.dto.ResumeContentDTO;
import com.job_apply_ai_be.job_apply_ai.application.services.impl.IResumeGenerationImpl;
import com.job_apply_ai_be.job_apply_ai.common.ai.ClaudeClient;
import com.job_apply_ai_be.job_apply_ai.common.enums.Language;
import com.job_apply_ai_be.job_apply_ai.common.exceptions.AiGenerationException;
import com.job_apply_ai_be.job_apply_ai.job.entities.Job;
import com.job_apply_ai_be.job_apply_ai.profile.entities.Education;
import com.job_apply_ai_be.job_apply_ai.profile.entities.Experience;
import com.job_apply_ai_be.job_apply_ai.profile.entities.Profile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class ResumeGenerationService implements IResumeGenerationImpl {

    private static final String SYSTEM_PROMPT = """
            Voce e um redator de curriculos especializado em otimizacao para ATS
            (Applicant Tracking System). Dado o perfil profissional de um candidato
            e a descricao de uma vaga, reescreva o curriculo do candidato pra essa
            vaga especifica, seguindo estas regras:

            - IDIOMA: escreva TODO o conteudo (headline, summary, skills, bullets,
              nomes de cargo/instituicao) em %s, traduzindo o que for preciso —
              independente do idioma dos dados de entrada do perfil ou da vaga.
            - Coluna unica, sem tabelas, sem elementos visuais.
            - Datas no formato MM/yyyy (ex.: "03/2021"). Se o cargo for atual, use "Present" no endDate.
            - Bullets curtos e objetivos, comecando com verbo de acao.
            - Inclua naturalmente, no summary e nos bullets, as skills do candidato que tambem aparecem na descricao da vaga.
            - Abreviacoes grafadas por extenso na primeira mencao.

            Responda APENAS com um JSON valido, sem markdown, sem explicacao, exatamente neste formato:
            {"headline":"string","summary":"string","skills":["string"],"experiences":[{"title":"string","company":"string","startDate":"MM/yyyy","endDate":"MM/yyyy ou Present","bullets":["string"]}],"educations":[{"institution":"string","degree":"string","period":"string"}]}
            """;

    private final ClaudeClient claudeClient;
    private final ObjectMapper objectMapper;

    @Override
    public ResumeContentDTO generate(Profile profile, Job job, Language language) {
        String systemPrompt = SYSTEM_PROMPT.formatted(languageLabel(language));
        String raw = claudeClient.generateJson(systemPrompt, buildUserPrompt(profile, job));
        try {
            return objectMapper.readValue(raw, ResumeContentDTO.class);
        } catch (JacksonException ex) {
            throw new AiGenerationException("Nao foi possivel interpretar o curriculo gerado pela IA: " + ex.getMessage());
        }
    }

    private String languageLabel(Language language) {
        return switch (language) {
            case PT -> "PORTUGUES (pt-BR)";
            case EN -> "ENGLISH (en-US)";
        };
    }

    private String buildUserPrompt(Profile profile, Job job) {
        StringBuilder prompt = new StringBuilder();

        prompt.append("PERFIL DO CANDIDATO\n");
        prompt.append("Nome: ").append(profile.getName()).append('\n');
        if (profile.getHeadline() != null) {
            prompt.append("Headline atual: ").append(profile.getHeadline()).append('\n');
        }
        prompt.append("Resumo: ").append(profile.getDescription()).append('\n');
        prompt.append("Skills: ").append(String.join(", ", profile.getSkills())).append('\n');

        prompt.append("Experiencias:\n");
        for (Experience experience : profile.getExperiences()) {
            prompt.append("- ").append(experience.getTitle())
                    .append(" @ ").append(experience.getCompany())
                    .append(" (").append(experience.getDuration()).append(")\n");
            for (String responsibility : experience.getResponsibilities()) {
                prompt.append("  * ").append(responsibility).append('\n');
            }
        }

        prompt.append("Formacao:\n");
        for (Education education : profile.getEducations()) {
            prompt.append("- ").append(education.getDegree())
                    .append(", ").append(education.getInstitution()).append('\n');
        }

        prompt.append("\nVAGA\n");
        prompt.append("Titulo: ").append(job.getTitle()).append('\n');
        prompt.append("Empresa: ").append(job.getCompany()).append('\n');
        prompt.append("Descricao:\n").append(job.getDescription()).append('\n');

        return prompt.toString();
    }
}
