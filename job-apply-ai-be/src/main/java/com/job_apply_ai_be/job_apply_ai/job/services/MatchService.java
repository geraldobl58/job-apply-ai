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

        return (matched * 100.0) / skills.size();
    }
}
