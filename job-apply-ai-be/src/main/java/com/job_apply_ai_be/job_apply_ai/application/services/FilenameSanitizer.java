package com.job_apply_ai_be.job_apply_ai.application.services;

import com.job_apply_ai_be.job_apply_ai.job.entities.Job;
import com.job_apply_ai_be.job_apply_ai.profile.entities.Profile;

import java.text.Normalizer;
import java.util.regex.Pattern;

/**
 * Monta o nome de arquivo padronizado Nome_Sobrenome_Cargo(.docx) do
 * checklist de ATS do roadmap (SPEC 10). So o feature application usa isso,
 * por isso fica aqui e nao em common.
 */
public final class FilenameSanitizer {

    private static final Pattern NON_ALPHANUMERIC = Pattern.compile("[^A-Za-z0-9]+");
    private static final Pattern DIACRITICS = Pattern.compile("\\p{M}");
    private static final int MAX_LENGTH = 150;

    private FilenameSanitizer() {
    }

    public static String forResume(Profile profile, Job job) {
        return build(profile, job, null);
    }

    public static String forCoverLetter(Profile profile, Job job) {
        return build(profile, job, "Carta");
    }

    private static String build(Profile profile, Job job, String suffix) {
        StringBuilder base = new StringBuilder(nameAndSurname(profile.getName()))
                .append('_')
                .append(sanitize(job.getTitle()));
        if (suffix != null) {
            base.append('_').append(suffix);
        }

        String filename = base.toString();
        if (filename.length() > MAX_LENGTH) {
            filename = filename.substring(0, MAX_LENGTH);
        }
        return filename + ".docx";
    }

    // "Geraldo Barbosa Luiz" -> "Geraldo_Luiz" — primeiro + ultimo token,
    // leitura literal do padrao Nome_Sobrenome do roadmap (nao o nome completo).
    private static String nameAndSurname(String fullName) {
        String[] tokens = sanitize(fullName).split("_");
        return tokens.length == 1 ? tokens[0] : tokens[0] + "_" + tokens[tokens.length - 1];
    }

    private static String sanitize(String value) {
        String normalized = Normalizer.normalize(value, Normalizer.Form.NFD);
        String withoutDiacritics = DIACRITICS.matcher(normalized).replaceAll("");
        String withUnderscores = NON_ALPHANUMERIC.matcher(withoutDiacritics).replaceAll("_");
        return trim(withUnderscores);
    }

    private static String trim(String value) {
        int start = 0;
        int end = value.length();
        while (start < end && value.charAt(start) == '_') {
            start++;
        }
        while (end > start && value.charAt(end - 1) == '_') {
            end--;
        }
        return value.substring(start, end);
    }
}
