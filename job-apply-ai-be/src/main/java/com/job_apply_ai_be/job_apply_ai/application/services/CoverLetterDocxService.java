package com.job_apply_ai_be.job_apply_ai.application.services;

import com.job_apply_ai_be.job_apply_ai.application.dto.CoverLetterContentDTO;
import com.job_apply_ai_be.job_apply_ai.application.services.impl.ICoverLetterDocxImpl;
import com.job_apply_ai_be.job_apply_ai.common.exceptions.AiGenerationException;
import com.job_apply_ai_be.job_apply_ai.job.entities.Job;
import com.job_apply_ai_be.job_apply_ai.profile.entities.Profile;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Renderiza o CoverLetterContentDTO num .docx: nome do candidato + um
 * paragrafo por item de paragraphs(), sem cabecalho de secao (e uma carta
 * corrida, nao um documento seccionado como o curriculo).
 */
@Service
public class CoverLetterDocxService implements ICoverLetterDocxImpl {

    @Override
    public byte[] render(CoverLetterContentDTO content, Profile profile, Job job) {
        try (XWPFDocument document = new XWPFDocument()) {
            addName(document, profile.getName());

            for (String paragraph : content.paragraphs()) {
                addParagraph(document, paragraph);
            }

            return toBytes(document);
        } catch (IOException ex) {
            throw new AiGenerationException("Falha ao gerar o .docx da carta de apresentacao: " + ex.getMessage());
        }
    }

    private void addName(XWPFDocument document, String name) {
        XWPFParagraph paragraph = document.createParagraph();
        XWPFRun run = paragraph.createRun();
        run.setText(name);
        run.setBold(true);
        run.setFontSize(16);
    }

    private void addParagraph(XWPFDocument document, String text) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setSpacingBefore(120);
        XWPFRun run = paragraph.createRun();
        run.setText(text);
    }

    private byte[] toBytes(XWPFDocument document) throws IOException {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            document.write(out);
            return out.toByteArray();
        }
    }
}
