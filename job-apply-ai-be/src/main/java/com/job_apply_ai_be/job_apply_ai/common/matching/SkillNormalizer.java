package com.job_apply_ai_be.job_apply_ai.common.matching;

import java.util.Map;
import java.util.regex.Pattern;

/**
 * Normaliza uma skill (ou a description de uma vaga) pra permitir comparacao
 * por ocorrencia: lowercase, remove tudo que nao for letra/numero/'+'/'#',
 * depois resolve sinonimos conhecidos pra uma forma canonica.
 *
 * Vive em common porque duas features precisam dela: job (matching da SPEC 04)
 * e application (checklist de ATS da SPEC 06) — mesmo raciocinio do WorkMode/JobSource.
 */
public final class SkillNormalizer {

    private static final Pattern NON_ALPHANUMERIC = Pattern.compile("[^a-z0-9+#]");

    // Chave e valor ja normalizados (lowercase, sem pontuacao) antes de entrar aqui.
    // Lista pequena e estavel por design (ver SPEC 04) — expandir conforme skills
    // do perfil nao baterem com a descricao da vaga por variacao de escrita.
    private static final Map<String, String> SYNONYMS = Map.ofEntries(
            Map.entry("reactjs", "react"),
            Map.entry("nodejs", "node"),
            Map.entry("nextjs", "next"),
            Map.entry("vuejs", "vue"),
            Map.entry("angularjs", "angular"),
            Map.entry("expressjs", "express"),
            Map.entry("golang", "go"),
            Map.entry("postgresql", "postgres"),
            Map.entry("springboot", "spring")
    );

    private SkillNormalizer() {
    }

    public static String normalize(String value) {
        if (value == null) {
            return "";
        }

        String cleaned = NON_ALPHANUMERIC.matcher(value.toLowerCase()).replaceAll("");
        return SYNONYMS.getOrDefault(cleaned, cleaned);
    }
}
