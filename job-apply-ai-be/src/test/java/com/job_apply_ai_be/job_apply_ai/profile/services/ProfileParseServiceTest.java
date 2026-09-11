package com.job_apply_ai_be.job_apply_ai.profile.services;

import com.job_apply_ai_be.job_apply_ai.common.ai.ClaudeClient;
import com.job_apply_ai_be.job_apply_ai.common.exceptions.AiGenerationException;
import com.job_apply_ai_be.job_apply_ai.profile.dto.ProfileRequestDTO;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * ClaudeClient e sempre mockado — o teste exercita a extracao REAL de texto
 * via PDFBox (sem isso, o teste nao cobriria o motivo mais provavel de bug
 * real: um PDF que a lib nao consegue ler), mas nunca chama a API paga (SPEC 32).
 */
@ExtendWith(MockitoExtension.class)
class ProfileParseServiceTest {

    @Mock
    private ClaudeClient claudeClient;

    private ProfileParseService profileParseService;

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = JsonMapper.builder().build();
        profileParseService = new ProfileParseService(claudeClient, objectMapper);
    }

    @Test
    void parseExtractsTextFromTheRealPdfAndForwardsItToClaude() throws IOException {
        when(claudeClient.generateJson(anyString(), anyString())).thenReturn(validProfileJson());

        ProfileRequestDTO result = profileParseService.parse(pdfWithText("Geraldo Luiz - Senior Software Engineer"));

        assertThat(result.getName()).isEqualTo("Geraldo Luiz");

        ArgumentCaptor<String> userPrompt = ArgumentCaptor.forClass(String.class);
        verify(claudeClient).generateJson(anyString(), userPrompt.capture());
        assertThat(userPrompt.getValue()).contains("Geraldo Luiz - Senior Software Engineer");
    }

    @Test
    void parseThrowsAiGenerationExceptionWhenTheUploadedBytesAreNotARealPdf() {
        byte[] notAPdf = "isso nao e um pdf".getBytes();

        assertThatThrownBy(() -> profileParseService.parse(notAPdf))
                .isInstanceOf(AiGenerationException.class);
    }

    @Test
    void parseThrowsAiGenerationExceptionWhenClaudeRepliesWithInvalidJson() throws IOException {
        when(claudeClient.generateJson(anyString(), anyString())).thenReturn("nao e json");

        byte[] pdf = pdfWithText("Currilculo qualquer");

        assertThatThrownBy(() -> profileParseService.parse(pdf))
                .isInstanceOf(AiGenerationException.class);
    }

    private String validProfileJson() {
        return """
                {"name":"Geraldo Luiz","email":null,"headline":null,"location":null,"phone":null,
                 "linkedinUrl":null,"githubUrl":null,"portfolioUrl":null,"description":"Resumo",
                 "skills":["Java"],"experiences":[],"educations":[]}
                """;
    }

    private byte[] pdfWithText(String text) throws IOException {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);
            try (PDPageContentStream stream = new PDPageContentStream(document, page)) {
                stream.beginText();
                stream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                stream.newLineAtOffset(50, 700);
                stream.showText(text);
                stream.endText();
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.save(out);
            return out.toByteArray();
        }
    }
}
