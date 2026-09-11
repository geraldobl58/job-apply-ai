package com.job_apply_ai_be.job_apply_ai.mockinterview.services;

import com.job_apply_ai_be.job_apply_ai.common.ai.GptInterviewClient;
import com.job_apply_ai_be.job_apply_ai.common.exceptions.AiGenerationException;
import com.job_apply_ai_be.job_apply_ai.job.entities.Job;
import com.job_apply_ai_be.job_apply_ai.mockinterview.dto.MockInterviewQuestionDTO;
import com.job_apply_ai_be.job_apply_ai.mockinterview.services.impl.IMockInterviewGenerationImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MockInterviewGenerationService implements IMockInterviewGenerationImpl {

    private static final String QUESTIONS_SYSTEM_PROMPT = """
            Voce e um entrevistador tecnico experiente. Dado o titulo e a descricao
            de uma vaga, gere exatamente 5 perguntas de entrevista relevantes pra
            essa vaga especifica, misturando perguntas tecnicas e comportamentais.

            Responda no mesmo idioma da descricao da vaga.

            Responda APENAS com um JSON array valido de exatamente 5 strings, sem
            markdown, sem explicacao, exatamente neste formato:
            ["pergunta 1","pergunta 2","pergunta 3","pergunta 4","pergunta 5"]
            """;

    private static final String FEEDBACK_SYSTEM_PROMPT = """
            Voce e um entrevistador tecnico experiente dando feedback construtivo.
            Dado um conjunto de perguntas de entrevista e as respostas de um
            candidato, escreva um feedback textual curto e especifico pra cada
            resposta — o que foi bem e o que poderia melhorar.

            Nao atribua nota ou score numerico, so texto.
            Responda no mesmo idioma das perguntas e respostas.

            Responda APENAS com um JSON array valido de strings, na mesma ordem das
            perguntas recebidas, sem markdown, sem explicacao, exatamente neste
            formato:
            ["feedback 1","feedback 2","feedback 3","feedback 4","feedback 5"]
            """;

    private final GptInterviewClient gptInterviewClient;
    private final ObjectMapper objectMapper;

    @Override
    public List<String> generateQuestions(Job job) {
        String raw = gptInterviewClient.generateJson(QUESTIONS_SYSTEM_PROMPT, buildQuestionsPrompt(job));
        return parseStringArray(raw, "as perguntas geradas pela IA");
    }

    @Override
    public List<String> generateFeedback(List<MockInterviewQuestionDTO> answered) {
        String raw = gptInterviewClient.generateJson(FEEDBACK_SYSTEM_PROMPT, buildFeedbackPrompt(answered));
        return parseStringArray(raw, "o feedback gerado pela IA");
    }

    private List<String> parseStringArray(String raw, String context) {
        try {
            return Arrays.asList(objectMapper.readValue(raw, String[].class));
        } catch (JacksonException ex) {
            throw new AiGenerationException("Nao foi possivel interpretar " + context + ": " + ex.getMessage());
        }
    }

    private String buildQuestionsPrompt(Job job) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("VAGA\n");
        prompt.append("Titulo: ").append(job.getTitle()).append('\n');
        prompt.append("Empresa: ").append(job.getCompany()).append('\n');
        prompt.append("Descricao:\n").append(job.getDescription()).append('\n');
        return prompt.toString();
    }

    private String buildFeedbackPrompt(List<MockInterviewQuestionDTO> answered) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("PERGUNTAS E RESPOSTAS\n");
        for (int i = 0; i < answered.size(); i++) {
            MockInterviewQuestionDTO item = answered.get(i);
            prompt.append(i + 1).append(". Pergunta: ").append(item.question()).append('\n');
            prompt.append("   Resposta: ").append(item.answer()).append('\n');
        }
        return prompt.toString();
    }
}
