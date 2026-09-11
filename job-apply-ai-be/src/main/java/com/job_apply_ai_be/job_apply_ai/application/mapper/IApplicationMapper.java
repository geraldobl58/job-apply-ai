package com.job_apply_ai_be.job_apply_ai.application.mapper;

import com.job_apply_ai_be.job_apply_ai.application.dto.CoverLetterContentDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.JobApplicationResponseDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.ResumeContentDTO;
import com.job_apply_ai_be.job_apply_ai.application.entities.JobApplication;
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

    // resumeContentPt/En vem como TEXT (JSON serializado) na entidade; o parse
    // acontece no @AfterMapping abaixo, porque nao e uma copia de campo direta.
    @Mapping(target = "jobId", source = "job.id")
    @Mapping(target = "resumeContentPt", ignore = true)
    @Mapping(target = "resumeContentEn", ignore = true)
    @Mapping(target = "coverLetterContentPt", ignore = true)
    @Mapping(target = "coverLetterContentEn", ignore = true)
    JobApplicationResponseDTO toResponse(JobApplication jobApplication);

    // resumeContentEn e null pra linhas migradas antes da SPEC 29 que ainda nao
    // foram regeneradas — so faz o parse quando ja tem conteudo salvo, mesma
    // regra do coverLetterContent* abaixo.
    @AfterMapping
    default void parseResumeContent(JobApplication jobApplication, @MappingTarget JobApplicationResponseDTO response) {
        if (jobApplication.getResumeContentPt() != null) {
            response.setResumeContentPt(deserialize(jobApplication.getResumeContentPt()));
        }
        if (jobApplication.getResumeContentEn() != null) {
            response.setResumeContentEn(deserialize(jobApplication.getResumeContentEn()));
        }
    }

    // coverLetterContent* e null ate a 1a geracao da carta (SPEC 07) — so faz o parse quando ja tem conteudo salvo.
    @AfterMapping
    default void parseCoverLetterContent(JobApplication jobApplication, @MappingTarget JobApplicationResponseDTO response) {
        if (jobApplication.getCoverLetterContentPt() != null) {
            response.setCoverLetterContentPt(deserializeCoverLetter(jobApplication.getCoverLetterContentPt()));
        }
        if (jobApplication.getCoverLetterContentEn() != null) {
            response.setCoverLetterContentEn(deserializeCoverLetter(jobApplication.getCoverLetterContentEn()));
        }
    }

    private ResumeContentDTO deserialize(String json) {
        ObjectMapper mapper = JsonMapper.builder().build();
        try {
            return mapper.readValue(json, ResumeContentDTO.class);
        } catch (JacksonException ex) {
            throw new AiGenerationException("Curriculo salvo em formato invalido: " + ex.getMessage());
        }
    }

    private CoverLetterContentDTO deserializeCoverLetter(String json) {
        ObjectMapper mapper = JsonMapper.builder().build();
        try {
            return mapper.readValue(json, CoverLetterContentDTO.class);
        } catch (JacksonException ex) {
            throw new AiGenerationException("Carta de apresentacao salva em formato invalido: " + ex.getMessage());
        }
    }
}
