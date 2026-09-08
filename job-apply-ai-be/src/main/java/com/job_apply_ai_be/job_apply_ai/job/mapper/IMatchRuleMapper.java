package com.job_apply_ai_be.job_apply_ai.job.mapper;

import com.job_apply_ai_be.job_apply_ai.job.dto.MatchRuleResponseDTO;
import com.job_apply_ai_be.job_apply_ai.job.dto.MatchRuleUpdateDTO;
import com.job_apply_ai_be.job_apply_ai.job.entities.MatchRule;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface IMatchRuleMapper {

    MatchRuleResponseDTO toResponse(MatchRule rule);

    /** Copia o novo threshold por cima da linha unica ja gerenciada pelo JPA. */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(MatchRuleUpdateDTO request, @MappingTarget MatchRule rule);
}
