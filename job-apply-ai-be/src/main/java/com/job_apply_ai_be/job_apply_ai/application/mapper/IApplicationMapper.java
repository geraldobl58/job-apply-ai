package com.job_apply_ai_be.job_apply_ai.application.mapper;

import com.job_apply_ai_be.job_apply_ai.application.dto.CandidaturaResponseDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.ResumeContentDTO;
import com.job_apply_ai_be.job_apply_ai.application.entities.Candidatura;
import com.job_apply_ai_be.job_apply_ai.common.exceptions.AiGenerationException;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

@Mapper(componentModel = "spring")
public interface IApplicationMapper {

    // resumeContent vem como TEXT (JSON serializado) na entidade; o parse acontece
    // no @AfterMapping abaixo, porque nao e uma copia de campo direta.
    @Mapping(target = "jobId", source = "job.id")
    @Mapping(target = "resumeContent", ignore = true)
    CandidaturaResponseDTO toResponse(Candidatura candidatura);

    @AfterMapping
    default void parseResumeContent(Candidatura candidatura, @MappingTarget CandidaturaResponseDTO response) {
        response.setResumeContent(deserialize(candidatura.getResumeContent()));
    }

    private ResumeContentDTO deserialize(String json) {
        ObjectMapper mapper = JsonMapper.builder().build();
        try {
            return mapper.readValue(json, ResumeContentDTO.class);
        } catch (JacksonException ex) {
            throw new AiGenerationException("Curriculo salvo em formato invalido: " + ex.getMessage());
        }
    }
}
