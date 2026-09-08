package com.job_apply_ai_be.job_apply_ai.common.scraping;

import com.job_apply_ai_be.job_apply_ai.common.enums.WorkMode;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.parser.Parser;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/** Normalizacoes de texto compartilhadas pelos clients de ATS. */
public final class JobText {

    // EXCLUDE vence INCLUDE de proposito (SPEC 05): melhor "false"/incerto do
    // que prometer "aceita Brasil" errado quando o texto tem os dois sinais.
    private static final List<String> REMOTE_EXCLUDE_KEYWORDS = List.of(
            "us only", "u.s. only", "usa only", "united states only", "us-based only",
            "must be based in the us", "must be located in the united states",
            "uk only", "united kingdom only", "eu only", "europe only", "emea only",
            "canada only", "within the united states"
    );

    private static final List<String> REMOTE_INCLUDE_KEYWORDS = List.of(
            "latam", "latin america", "america latina", "américa latina",
            "brazil", "brasil", "south america",
            "worldwide", "anywhere", "global", "any location"
    );

    private JobText() {
    }

    /**
     * Converte a descricao HTML da vaga em texto puro.
     *
     * O Greenhouse devolve o HTML escapado dentro do JSON ("&amp;lt;p&amp;gt;"), entao sao
     * duas etapas: desescapar as entidades pra virar HTML de verdade, e so
     * depois extrair o texto. Inverter a ordem devolve a tag literal no texto.
     *
     * Importa pro matching da Fase 3: se as tags sobram, "&lt;li&gt;Java&lt;/li&gt;" nao bate
     * com a skill "Java" do perfil.
     */
    public static String htmlToPlainText(String html) {
        if (html == null || html.isBlank()) {
            return null;
        }

        String unescaped = Parser.unescapeEntities(html, true);
        Document document = Jsoup.parse(unescaped);
        // Sem isso o Jsoup junta tudo numa linha so e a descricao fica ilegivel.
        document.outputSettings().prettyPrint(false);
        document.select("br").append("\\n");
        document.select("p, div, li, h1, h2, h3, h4").prepend("\\n");

        String text = document.text().replace("\\n", "\n").replaceAll("\n{3,}", "\n\n");
        return text.isBlank() ? null : text.trim();
    }

    /**
     * Deduz a modalidade a partir de um texto livre (localizacao, tipo de
     * contrato). Devolve null quando nao da pra afirmar — melhor deixar vazio
     * do que chutar ONSITE e a vaga sumir de um filtro "remote" depois.
     */
    public static WorkMode parseWorkMode(String... candidates) {
        for (String candidate : candidates) {
            if (candidate == null) {
                continue;
            }
            String value = candidate.toLowerCase();
            if (value.contains("remote") || value.contains("remoto")) {
                return WorkMode.REMOTE;
            }
            if (value.contains("hybrid") || value.contains("hibrido")) {
                return WorkMode.HYBRID;
            }
            if (value.contains("onsite") || value.contains("on-site") || value.contains("presencial")) {
                return WorkMode.ONSITE;
            }
        }
        return null;
    }

    /**
     * Deduz se a vaga REMOTE aceita candidatos do Brasil/LATAM a partir de um
     * texto livre (localizacao, descricao). So avalia quando workMode e
     * REMOTE — pra HYBRID/ONSITE a localizacao ja e a fonte da verdade.
     * Devolve null quando nao ha sinal nenhum (incerto, nao e "nao aceita").
     */
    public static Boolean parseRemoteEligibility(WorkMode workMode, String... candidates) {
        if (workMode != WorkMode.REMOTE) {
            return null;
        }

        String combined = Arrays.stream(candidates)
                .filter(candidate -> candidate != null)
                .map(String::toLowerCase)
                .collect(Collectors.joining(" "));

        if (REMOTE_EXCLUDE_KEYWORDS.stream().anyMatch(combined::contains)) {
            return false;
        }
        if (REMOTE_INCLUDE_KEYWORDS.stream().anyMatch(combined::contains)) {
            return true;
        }
        return null;
    }

    /** Corta o texto no limite da coluna, sem estourar o length do @Column. */
    public static String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }
}
