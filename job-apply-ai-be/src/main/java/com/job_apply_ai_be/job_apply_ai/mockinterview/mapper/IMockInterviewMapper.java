package com.job_apply_ai_be.job_apply_ai.mockinterview.mapper;

import com.job_apply_ai_be.job_apply_ai.common.exceptions.AiGenerationException;
import com.job_apply_ai_be.job_apply_ai.mockinterview.dto.MockInterviewQuestionDTO;
import com.job_apply_ai_be.job_apply_ai.mockinterview.dto.MockInterviewSessionResponseDTO;
import com.job_apply_ai_be.job_apply_ai.mockinterview.entities.MockInterviewSession;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.util.Arrays;

@Mapper(componentModel = "spring")
public interface IMockInterviewMapper {

    // questionsContent vem como TEXT (JSON serializado) na entidade; o parse
    // acontece no @AfterMapping abaixo, porque nao e uma copia de campo direta.
    @Mapping(target = "jobId", source = "job.id")
    @Mapping(target = "questions", ignore = true)
    MockInterviewSessionResponseDTO toResponse(MockInterviewSession session);

    @AfterMapping
    default void parseQuestions(MockInterviewSession session, @MappingTarget MockInterviewSessionResponseDTO response) {
        ObjectMapper mapper = JsonMapper.builder().build();
        try {
            response.setQuestions(Arrays.asList(mapper.readValue(session.getQuestionsContent(), MockInterviewQuestionDTO[].class)));
        } catch (JacksonException ex) {
            throw new AiGenerationException("Sessao de mock interview salva em formato invalido: " + ex.getMessage());
        }
    }
}
