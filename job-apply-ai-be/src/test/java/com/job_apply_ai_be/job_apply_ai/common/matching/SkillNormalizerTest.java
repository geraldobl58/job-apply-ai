package com.job_apply_ai_be.job_apply_ai.common.matching;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class SkillNormalizerTest {

    @Test
    void normalizeNullReturnsEmptyString() {
        assertThat(SkillNormalizer.normalize(null)).isEmpty();
    }

    @Test
    void normalizeLowercasesAndStripsPunctuation() {
        // "springboot" tambem e sinonimo conhecido de "spring" (ver tabela abaixo).
        assertThat(SkillNormalizer.normalize("Docker-Compose!")).isEqualTo("dockercompose");
    }

    @Test
    void normalizeKeepsPlusAndHash() {
        assertThat(SkillNormalizer.normalize("C++")).isEqualTo("c++");
        assertThat(SkillNormalizer.normalize("C#")).isEqualTo("c#");
    }

    @ParameterizedTest
    @CsvSource({
            "React.js, react",
            "ReactJS, react",
            "Node.js, node",
            "Next.js, next",
            "Vue.js, vue",
            "AngularJS, angular",
            "Express.js, express",
            "Golang, go",
            "PostgreSQL, postgres",
            "Spring Boot, spring",
    })
    void normalizeResolvesKnownSynonymsToACanonicalForm(String input, String expected) {
        assertThat(SkillNormalizer.normalize(input)).isEqualTo(expected);
    }

    @Test
    void normalizeOfAnUnknownTermIsJustCleanedUp() {
        assertThat(SkillNormalizer.normalize("Kubernetes")).isEqualTo("kubernetes");
    }
}
