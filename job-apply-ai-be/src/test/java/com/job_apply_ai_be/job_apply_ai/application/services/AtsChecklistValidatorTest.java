package com.job_apply_ai_be.job_apply_ai.application.services;

import com.job_apply_ai_be.job_apply_ai.application.dto.ResumeContentDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.ResumeEducationDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.ResumeExperienceDTO;
import com.job_apply_ai_be.job_apply_ai.job.entities.Job;
import com.job_apply_ai_be.job_apply_ai.profile.entities.Profile;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AtsChecklistValidatorTest {

    @Test
    void validateReturnsNoWarningsForAWellFormedResume() {
        ResumeContentDTO content = new ResumeContentDTO(
                "Senior Backend Engineer",
                "Resumo profissional completo.",
                List.of("Java", "Spring"),
                List.of(new ResumeExperienceDTO(
                        "Backend Engineer", "Acme", "01/2020", "Present",
                        List.of("Liderou a migracao pra microsservicos com Java e Spring")
                )),
                List.of(new ResumeEducationDTO("UFMG", "Bacharelado em Ciencia da Computacao", "2015 - 2019"))
        );

        List<String> warnings = AtsChecklistValidator.validate(content, jobRequiring("Java", "Spring"), profileWithSkills("Java", "Spring"));

        assertThat(warnings).isEmpty();
    }

    @Test
    void validateFlagsBlankTopLevelSections() {
        ResumeContentDTO content = new ResumeContentDTO(
                "", "", List.of(), List.of(), List.of()
        );

        List<String> warnings = AtsChecklistValidator.validate(content, jobRequiring(), profileWithSkills());

        assertThat(warnings)
                .contains("headline nao preenchido")
                .contains("summary nao preenchido")
                .contains("secao skills vazia")
                .contains("secao educations vazia")
                .contains("secao experiences vazia");
    }

    @Test
    void validateFlagsExperienceMissingTitleOrCompany() {
        ResumeContentDTO content = resumeWithOneExperience(new ResumeExperienceDTO(
                "", "", "01/2020", "Present", List.of("bullet")
        ));

        List<String> warnings = AtsChecklistValidator.validate(content, jobRequiring(), profileWithSkills());

        assertThat(warnings).anyMatch(warning -> warning.contains("sem title/company"));
    }

    @Test
    void validateFlagsExperienceWithoutBullets() {
        ResumeContentDTO content = resumeWithOneExperience(new ResumeExperienceDTO(
                "Engineer", "Acme", "01/2020", "Present", List.of()
        ));

        List<String> warnings = AtsChecklistValidator.validate(content, jobRequiring(), profileWithSkills());

        assertThat(warnings).anyMatch(warning -> warning.contains("sem bullets"));
    }

    @Test
    void validateFlagsDatesOutsideMonthYearFormat() {
        ResumeContentDTO content = resumeWithOneExperience(new ResumeExperienceDTO(
                "Engineer", "Acme", "2020", "31/12/2020", List.of("bullet")
        ));

        List<String> warnings = AtsChecklistValidator.validate(content, jobRequiring(), profileWithSkills());

        assertThat(warnings).anyMatch(warning -> warning.contains("startDate"));
        assertThat(warnings).anyMatch(warning -> warning.contains("endDate"));
    }

    @Test
    void validateAcceptsPresentAsACurrentJobMarkerForEndDate() {
        ResumeContentDTO content = resumeWithOneExperience(new ResumeExperienceDTO(
                "Engineer", "Acme", "01/2020", "Present", List.of("bullet")
        ));

        List<String> warnings = AtsChecklistValidator.validate(content, jobRequiring(), profileWithSkills());

        assertThat(warnings).noneMatch(warning -> warning.contains("endDate"));
    }

    @Test
    void validateFlagsAProfileSkillRelevantToTheJobThatIsMissingFromTheGeneratedText() {
        ResumeContentDTO content = new ResumeContentDTO(
                "Headline", "Summary sem mencionar a skill",
                List.of("Java"),
                List.of(new ResumeExperienceDTO("Engineer", "Acme", "01/2020", "Present", List.of("bullet generico"))),
                List.of(new ResumeEducationDTO("UFMG", "Bacharelado", "2015 - 2019"))
        );

        // A vaga pede Kubernetes, o perfil tem Kubernetes, mas o texto gerado nunca menciona.
        List<String> warnings = AtsChecklistValidator.validate(content, jobRequiring("Kubernetes"), profileWithSkills("Kubernetes"));

        assertThat(warnings).anyMatch(warning -> warning.contains("Kubernetes"));
    }

    private ResumeContentDTO resumeWithOneExperience(ResumeExperienceDTO experience) {
        return new ResumeContentDTO(
                "Headline",
                "Summary",
                List.of("Java"),
                List.of(experience),
                List.of(new ResumeEducationDTO("UFMG", "Bacharelado", "2015 - 2019"))
        );
    }

    private Job jobRequiring(String... skillsMentioned) {
        Job job = new Job();
        job.setDescription("Vaga que pede: " + String.join(", ", skillsMentioned));
        return job;
    }

    private Profile profileWithSkills(String... skills) {
        Profile profile = new Profile();
        profile.setSkills(List.of(skills));
        return profile;
    }
}
