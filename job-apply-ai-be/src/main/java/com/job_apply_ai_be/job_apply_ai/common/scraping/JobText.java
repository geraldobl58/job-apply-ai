package com.job_apply_ai_be.job_apply_ai.common.scraping;

import com.job_apply_ai_be.job_apply_ai.common.enums.WorkMode;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.parser.Parser;

/** Normalizacoes de texto compartilhadas pelos clients de ATS. */
public final class JobText {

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

    /** Corta o texto no limite da coluna, sem estourar o length do @Column. */
    public static String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }
}
