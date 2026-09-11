package com.job_apply_ai_be.job_apply_ai.profile.services;

import com.job_apply_ai_be.job_apply_ai.common.ai.ClaudeClient;
import com.job_apply_ai_be.job_apply_ai.common.exceptions.AiGenerationException;
import com.job_apply_ai_be.job_apply_ai.profile.dto.ProfileRequestDTO;
import com.job_apply_ai_be.job_apply_ai.profile.services.impl.IProfileParseImpl;
import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

@Service
@RequiredArgsConstructor
public class ProfileParseService implements IProfileParseImpl {

    private static final String SYSTEM_PROMPT = """
            Voce extrai dados estruturados de um curriculo em texto puro (extraido
            de um PDF) e devolve um perfil profissional pronto pra preencher um
            formulario. Regras:

            - Datas sempre no formato ISO "yyyy-MM-dd". Se o curriculo so tiver
              mes/ano, use o dia 01 (ex.: "Mar 2021" vira "2021-03-01"). Se so tiver
              o ano, use "01-01" (ex.: "2021" vira "2021-01-01").
            - endDate de uma experiencia atual (ex.: "Present", "Atual", "até o
              momento") deve ser null, nunca a data de hoje.
            - workMode e um destes valores exatos, ou null se o curriculo nao deixar
              claro: "REMOTE", "HYBRID", "ONSITE".
            - Campos que o curriculo nao mencionar (telefone, LinkedIn, GitHub,
              portfolio, localizacao) devem ser null, nunca string vazia nem
              inventados.
            - skills e uma lista curta das tecnologias/competencias mais relevantes
              mencionadas no curriculo inteiro, sem duplicar.
            - responsibilities de cada experiencia sao os bullets/responsabilidades
              daquele cargo, como aparecem no curriculo.
            - description e um resumo profissional curto (2-4 frases), gerado a
              partir do curriculo inteiro caso ele nao tenha um resumo explicito.
            - Mantenha o mesmo idioma do curriculo original.

            Responda APENAS com um JSON valido, sem markdown, sem explicacao,
            exatamente neste formato:
            {"name":"string","email":"string ou null","headline":"string ou null","location":"string ou null","phone":"string ou null","linkedinUrl":"string ou null","githubUrl":"string ou null","portfolioUrl":"string ou null","description":"string","skills":["string"],"experiences":[{"title":"string","company":"string","location":"string ou null","workMode":"REMOTE, HYBRID, ONSITE ou null","startDate":"yyyy-MM-dd","endDate":"yyyy-MM-dd ou null","responsibilities":["string"]}],"educations":[{"institution":"string","degree":"string","fieldOfStudy":"string ou null","startDate":"yyyy-MM-dd ou null","endDate":"yyyy-MM-dd ou null","inProgress":boolean,"description":"string ou null"}]}
            """;

    private final ClaudeClient claudeClient;
    private final ObjectMapper objectMapper;

    @Override
    public ProfileRequestDTO parse(byte[] pdfBytes) {
        String text = extractText(pdfBytes);
        String raw = claudeClient.generateJson(SYSTEM_PROMPT, text);
        try {
            return objectMapper.readValue(raw, ProfileRequestDTO.class);
        } catch (JacksonException ex) {
            throw new AiGenerationException(
                    "Nao foi possivel interpretar o perfil extraido do curriculo: " + ex.getMessage()
            );
        }
    }

    private String extractText(byte[] pdfBytes) {
        try (PDDocument document = Loader.loadPDF(pdfBytes)) {
            return new PDFTextStripper().getText(document);
        } catch (IOException ex) {
            throw new AiGenerationException("Nao foi possivel ler o PDF enviado: " + ex.getMessage());
        }
    }
}
