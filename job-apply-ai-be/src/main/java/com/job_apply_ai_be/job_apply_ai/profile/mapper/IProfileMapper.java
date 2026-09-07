package com.job_apply_ai_be.job_apply_ai.profile.mapper;

import com.job_apply_ai_be.job_apply_ai.profile.dto.*;
import com.job_apply_ai_be.job_apply_ai.profile.entities.Education;
import com.job_apply_ai_be.job_apply_ai.profile.entities.Experience;
import com.job_apply_ai_be.job_apply_ai.profile.entities.Profile;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface IProfileMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Profile toEntity(ProfileRequestDTO profile);

    ProfileResponseDTO toResponse(Profile profile);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "profile", ignore = true)
    Experience toEntity(ExperienceRequestDTO experience);

    ExperienceResponseDTO toResponse(Experience experience);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "profile", ignore = true)
    Education toEntity(EducationRequestDTO education);

    EducationResponseDTO toResponse(Education education);

    /**
     * O MapStruct cria os filhos sem saber a quem pertencem. Este passo roda depois
     * do toEntity(ProfileRequestDTO) e fecha o outro lado da relacao.
     */
    @AfterMapping
    default void linkChildren(@MappingTarget Profile profile) {
        if (profile.getExperiences() != null) {
            profile.getExperiences().forEach(experience -> experience.setProfile(profile));
        }
        if (profile.getEducations() != null) {
            profile.getEducations().forEach(education -> education.setProfile(profile));
        }
    }
}
