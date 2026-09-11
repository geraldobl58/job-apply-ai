package com.job_apply_ai_be.job_apply_ai.job.services;

import com.job_apply_ai_be.job_apply_ai.common.matching.SkillNormalizer;
import com.job_apply_ai_be.job_apply_ai.job.entities.Job;
import com.job_apply_ai_be.job_apply_ai.job.services.impl.IMatchImpl;
import com.job_apply_ai_be.job_apply_ai.profile.entities.Profile;
import com.job_apply_ai_be.job_apply_ai.profile.repositories.ProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MatchService implements IMatchImpl {

    /**
     * Teto do denominador (SPEC 38). Dividir pelo total de skills do Profile
     * (`skills.size()`) penalizava profiles com stack ampla: com 34 skills
     * cadastradas, nenhuma vaga individual chegava perto de 50% (o maximo
     * real observado foi 22.8%, ver SPEC 34). Nao existe vaga que exija a
     * carreira inteira de alguem — 10 e uma aproximacao de quantas skills uma
     * unica vaga costuma pedir, entao o % passa a refletir "cobri a maior
     * parte do que essa vaga pede" em vez de "cobri minha stack inteira".
     */
    private static final int RELEVANT_SKILLS_CAP = 10;

    private final ProfileRepository profileRepository;

    /**
     * App e single-user: pega o primeiro (e unico) Profile cadastrado.
     * Sem Profile ainda, nao tem contra o que comparar — retorna null.
     */
    @Override
    @Transactional(readOnly = true)
    public Double calculateScore(Job job) {
        Optional<Profile> profile = profileRepository.findAll().stream().findFirst();
        if (profile.isEmpty()) {
            return null;
        }

        List<String> skills = profile.get().getSkills();
        if (skills.isEmpty()) {
            return null;
        }

        String normalizedDescription = SkillNormalizer.normalize(job.getDescription());

        long matched = skills.stream()
                .map(SkillNormalizer::normalize)
                .filter(normalizedDescription::contains)
                .count();

        int denominator = Math.min(skills.size(), RELEVANT_SKILLS_CAP);
        return Math.min(100.0, (matched * 100.0) / denominator);
    }
}
