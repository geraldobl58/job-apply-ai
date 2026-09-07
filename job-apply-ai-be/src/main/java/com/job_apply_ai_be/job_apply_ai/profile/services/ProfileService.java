package com.job_apply_ai_be.job_apply_ai.profile.services;

import com.job_apply_ai_be.job_apply_ai.common.exceptions.DuplicateResourceException;
import com.job_apply_ai_be.job_apply_ai.common.exceptions.NotFoundResourceException;
import com.job_apply_ai_be.job_apply_ai.profile.dto.ProfileRequestDTO;
import com.job_apply_ai_be.job_apply_ai.profile.dto.ProfileResponseDTO;
import com.job_apply_ai_be.job_apply_ai.profile.entities.Profile;
import com.job_apply_ai_be.job_apply_ai.profile.mapper.IProfileMapper;
import com.job_apply_ai_be.job_apply_ai.profile.repositories.ProfileRepository;
import com.job_apply_ai_be.job_apply_ai.profile.services.impl.IProfileImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileService implements IProfileImpl {
    private final ProfileRepository profileRepository;
    private final IProfileMapper profileMapper;

    @Override
    @Transactional
    public ProfileResponseDTO create(ProfileRequestDTO request) {
        if (profileRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                    "Profile with email '" + request.getEmail() + "'" + " already exists"
            );
        }

        Profile profile = profileMapper.toEntity(request);
        // saveAndFlush força o INSERT agora: sem isso @CreationTimestamp só é
        // preenchido no commit, e a resposta sairia com createdAt nulo.
        return profileMapper.toResponse(profileRepository.saveAndFlush(profile));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProfileResponseDTO> findAll() {
        return profileRepository.findAll()
                .stream()
                .map(profileMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ProfileResponseDTO update(UUID id, ProfileRequestDTO request) {
        Profile existing = profileRepository
                .findById(id)
                .orElseThrow(() -> new NotFoundResourceException(
                        "Profile with id '" + id + "'" + " not found"
                ));

        if (profileRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
            throw new DuplicateResourceException(
                    "Profile with email '" + request.getEmail() + "'" + " already exists"
            );
        }

        Profile incoming = profileMapper.toEntity(request);

        existing.setName(incoming.getName());
        existing.setEmail(incoming.getEmail());
        existing.setHeadline(incoming.getHeadline());
        existing.setLocation(incoming.getLocation());
        existing.setPhone(incoming.getPhone());
        existing.setLinkedinUrl(incoming.getLinkedinUrl());
        existing.setGithubUrl(incoming.getGithubUrl());
        existing.setPortfolioUrl(incoming.getPortfolioUrl());
        existing.setDescription(incoming.getDescription());

        // Com orphanRemoval a colecao precisa ser mutada, nunca trocada por outra
        // instancia — senao o Hibernate perde a referencia e lanca erro no flush.
        existing.getSkills().clear();
        existing.getSkills().addAll(incoming.getSkills());

        existing.getExperiences().clear();
        incoming.getExperiences().forEach(existing::addExperience);

        existing.getEducations().clear();
        incoming.getEducations().forEach(existing::addEducation);

        return profileMapper.toResponse(profileRepository.saveAndFlush(existing));
    }
}
