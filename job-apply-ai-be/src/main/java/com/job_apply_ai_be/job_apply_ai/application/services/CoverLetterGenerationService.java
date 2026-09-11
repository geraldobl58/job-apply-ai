package com.job_apply_ai_be.job_apply_ai.application.services;

import com.job_apply_ai_be.job_apply_ai.application.dto.CoverLetterContentDTO;
import com.job_apply_ai_be.job_apply_ai.application.services.impl.ICoverLetterGenerationImpl;
import com.job_apply_ai_be.job_apply_ai.common.ai.ClaudeClient;
import com.job_apply_ai_be.job_apply_ai.common.enums.Language;
import com.job_apply_ai_be.job_apply_ai.common.exceptions.AiGenerationException;
import com.job_apply_ai_be.job_apply_ai.job.entities.Job;
import com.job_apply_ai_be.job_apply_ai.profile.entities.Profile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class CoverLetterGenerationService implements ICoverLetterGenerationImpl {

    private static final String SYSTEM_PROMPT = """
            Voce e um redator especializado em cartas de apresentacao pra candidaturas
            de emprego. Dado o perfil profissional de um candidato e a descricao de
            uma vaga, escreva uma carta de apresentacao pra essa vaga especifica,
            seguindo estas regras:

            - IDIOMA: escreva a carta inteira em %s, traduzindo o que for preciso —
              independente do idioma dos dados de entrada do perfil ou da vaga.
            - Tom profissional, direto, em primeira pessoa.
            - Estrutura em paragrafos: introducao (quem e o candidato e pra qual vaga
              esta escrevendo), 1 ou 2 paragrafos de corpo relacionando as skills e
              experiencias do perfil com o que a descricao da vaga pede, e um
              paragrafo de fechamento.
            - Sem saudacao ("Prezados...") nem assinatura no final — so os paragrafos
              do corpo da carta.
            - Mencione o nome da empresa e o titulo da vaga naturalmente no texto.

            Responda APENAS com um JSON valido, sem markdown, sem explicacao, exatamente
            neste formato:
            {"paragraphs":["string"]}
            """;

    private final ClaudeClient claudeClient;
    private final ObjectMapper objectMapper;

    @Override
    public CoverLetterContentDTO generate(Profile profile, Job job, Language language) {
        String systemPrompt = SYSTEM_PROMPT.formatted(languageLabel(language));
        String raw = claudeClient.generateJson(systemPrompt, buildUserPrompt(profile, job));
        try {
            return objectMapper.readValue(raw, CoverLetterContentDTO.class);
        } catch (JacksonException ex) {
            throw new AiGenerationException("Nao foi possivel interpretar a carta de apresentacao gerada pela IA: " + ex.getMessage());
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

        prompt.append("\nVAGA\n");
        prompt.append("Titulo: ").append(job.getTitle()).append('\n');
        prompt.append("Empresa: ").append(job.getCompany()).append('\n');
        prompt.append("Descricao:\n").append(job.getDescription()).append('\n');

        return prompt.toString();
    }
}
