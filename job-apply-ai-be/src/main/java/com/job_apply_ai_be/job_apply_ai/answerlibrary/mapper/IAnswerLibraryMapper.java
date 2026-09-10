package com.job_apply_ai_be.job_apply_ai.answerlibrary.mapper;

import com.job_apply_ai_be.job_apply_ai.answerlibrary.dto.AnswerLibraryItemRequestDTO;
import com.job_apply_ai_be.job_apply_ai.answerlibrary.dto.AnswerLibraryItemResponseDTO;
import com.job_apply_ai_be.job_apply_ai.answerlibrary.entities.AnswerLibraryItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface IAnswerLibraryMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    AnswerLibraryItem toEntity(AnswerLibraryItemRequestDTO request);

    AnswerLibraryItemResponseDTO toResponse(AnswerLibraryItem item);

    /** Copia os campos do request por cima de uma entidade ja gerenciada pelo JPA. */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(AnswerLibraryItemRequestDTO request, @MappingTarget AnswerLibraryItem item);
}
