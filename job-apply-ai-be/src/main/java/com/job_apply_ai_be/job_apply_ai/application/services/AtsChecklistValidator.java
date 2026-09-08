package com.job_apply_ai_be.job_apply_ai.application.services;

import com.job_apply_ai_be.job_apply_ai.application.dto.ResumeContentDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.ResumeExperienceDTO;
import com.job_apply_ai_be.job_apply_ai.common.matching.SkillNormalizer;
import com.job_apply_ai_be.job_apply_ai.job.entities.Job;
import com.job_apply_ai_be.job_apply_ai.profile.entities.Profile;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Checklist de ATS (SPEC 06) — so o subconjunto verificavel num JSON, sem
 * arquivo renderizado: secoes presentes, datas em MM/yyyy, skills relevantes
 * pra vaga presentes no texto gerado. Nunca bloqueia, so vira aviso.
 */
public final class AtsChecklistValidator {

    private static final Pattern MONTH_YEAR = Pattern.compile("^(0[1-9]|1[0-2])/\\d{4}$");
    private static final List<String> CURRENT_JOB_MARKERS = List.of("present", "atual");

    private AtsChecklistValidator() {
    }

    public static List<String> validate(ResumeContentDTO content, Job job, Profile profile) {
        List<String> warnings = new ArrayList<>();

        if (isBlank(content.headline())) {
            warnings.add("headline nao preenchido");
        }
        if (isBlank(content.summary())) {
            warnings.add("summary nao preenchido");
        }
        if (isEmpty(content.skills())) {
            warnings.add("secao skills vazia");
        }
        if (isEmpty(content.educations())) {
            warnings.add("secao educations vazia");
        }

        validateExperiences(content.experiences(), warnings);
        validateJobKeywords(content, job, profile, warnings);

        return warnings;
    }

    private static void validateExperiences(List<ResumeExperienceDTO> experiences, List<String> warnings) {
        if (isEmpty(experiences)) {
            warnings.add("secao experiences vazia");
            return;
        }

        for (int i = 0; i < experiences.size(); i++) {
            ResumeExperienceDTO experience = experiences.get(i);
            String label = "experiencia " + (i + 1);

            if (isBlank(experience.title()) || isBlank(experience.company())) {
                warnings.add(label + " sem title/company");
            }
            if (isEmpty(experience.bullets())) {
                warnings.add(label + " sem bullets");
            }
            if (!isValidDate(experience.startDate())) {
                warnings.add(label + ": startDate '" + experience.startDate() + "' fora do formato MM/yyyy");
            }
            if (!isCurrentJobMarker(experience.endDate()) && !isValidDate(experience.endDate())) {
                warnings.add(label + ": endDate '" + experience.endDate() + "' fora do formato MM/yyyy");
            }
        }
    }

    /** Skills do Profile que aparecem na descricao da vaga tem que aparecer no curriculo gerado. */
    private static void validateJobKeywords(ResumeContentDTO content, Job job, Profile profile, List<String> warnings) {
        String jobDescription = SkillNormalizer.normalize(job.getDescription());
        String generatedText = SkillNormalizer.normalize(flattenText(content));

        for (String skill : profile.getSkills()) {
            String normalizedSkill = SkillNormalizer.normalize(skill);
            boolean relevantToJob = jobDescription.contains(normalizedSkill);
            if (relevantToJob && !generatedText.contains(normalizedSkill)) {
                warnings.add("skill '" + skill + "' e relevante pra vaga mas nao aparece no curriculo gerado");
            }
        }
    }

    private static String flattenText(ResumeContentDTO content) {
        StringBuilder text = new StringBuilder();
        text.append(content.headline()).append(' ').append(content.summary()).append(' ');
        if (content.experiences() != null) {
            content.experiences().forEach(experience -> {
                if (experience.bullets() != null) {
                    experience.bullets().forEach(bullet -> text.append(bullet).append(' '));
                }
            });
        }
        return text.toString();
    }

    private static boolean isValidDate(String value) {
        return value != null && MONTH_YEAR.matcher(value).matches();
    }

    private static boolean isCurrentJobMarker(String value) {
        return value != null && CURRENT_JOB_MARKERS.contains(value.toLowerCase());
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static boolean isEmpty(List<?> list) {
        return list == null || list.isEmpty();
    }
}
