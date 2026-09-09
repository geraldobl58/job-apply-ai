package com.job_apply_ai_be.job_apply_ai.application.services;

import com.job_apply_ai_be.job_apply_ai.application.dto.ResumeContentDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.ResumeEducationDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.ResumeExperienceDTO;
import com.job_apply_ai_be.job_apply_ai.application.services.impl.IResumeDocxImpl;
import com.job_apply_ai_be.job_apply_ai.common.exceptions.AiGenerationException;
import com.job_apply_ai_be.job_apply_ai.job.entities.Job;
import com.job_apply_ai_be.job_apply_ai.profile.entities.Profile;
import org.apache.poi.xwpf.usermodel.UnderlinePatterns;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Renderiza o ResumeContentDTO num .docx de coluna unica, sem tabela, imagem
 * ou header/footer — checklist de ATS renderizavel (SPEC 10). Bullets sao
 * texto prefixado com "• ", nao lista numerada nativa do Word.
 */
@Service
public class ResumeDocxService implements IResumeDocxImpl {

    @Override
    public byte[] render(ResumeContentDTO content, Profile profile, Job job) {
        try (XWPFDocument document = new XWPFDocument()) {
            addName(document, profile.getName());
            addHeading(document, content.headline());
            addBody(document, content.summary());

            addSectionTitle(document, "Skills");
            addBody(document, String.join(", ", content.skills()));

            addSectionTitle(document, "Experience");
            for (ResumeExperienceDTO experience : content.experiences()) {
                addExperience(document, experience);
            }

            addSectionTitle(document, "Education");
            for (ResumeEducationDTO education : content.educations()) {
                addEducation(document, education);
            }

            return toBytes(document);
        } catch (IOException ex) {
            throw new AiGenerationException("Falha ao gerar o .docx do curriculo: " + ex.getMessage());
        }
    }

    private void addName(XWPFDocument document, String name) {
        XWPFParagraph paragraph = document.createParagraph();
        XWPFRun run = paragraph.createRun();
        run.setText(name);
        run.setBold(true);
        run.setFontSize(16);
    }

    private void addHeading(XWPFDocument document, String text) {
        XWPFParagraph paragraph = document.createParagraph();
        XWPFRun run = paragraph.createRun();
        run.setText(text);
        run.setBold(true);
        run.setFontSize(13);
    }

    private void addSectionTitle(XWPFDocument document, String title) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setSpacingBefore(200);
        XWPFRun run = paragraph.createRun();
        run.setText(title);
        run.setBold(true);
        run.setFontSize(12);
        run.setUnderline(UnderlinePatterns.SINGLE);
    }

    private void addBody(XWPFDocument document, String text) {
        XWPFParagraph paragraph = document.createParagraph();
        XWPFRun run = paragraph.createRun();
        run.setText(text);
    }

    private void addBullet(XWPFDocument document, String text) {
        XWPFParagraph paragraph = document.createParagraph();
        XWPFRun run = paragraph.createRun();
        run.setText("• " + text);
    }

    private void addExperience(XWPFDocument document, ResumeExperienceDTO experience) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setSpacingBefore(120);
        XWPFRun run = paragraph.createRun();
        run.setBold(true);
        run.setText(experience.title() + " — " + experience.company()
                + " (" + experience.startDate() + " – " + experience.endDate() + ")");

        for (String bullet : experience.bullets()) {
            addBullet(document, bullet);
        }
    }

    private void addEducation(XWPFDocument document, ResumeEducationDTO education) {
        addBody(document, education.degree() + ", " + education.institution() + " (" + education.period() + ")");
    }

    private byte[] toBytes(XWPFDocument document) throws IOException {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            document.write(out);
            return out.toByteArray();
        }
    }
}
