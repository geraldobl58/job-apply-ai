package com.job_apply_ai_be.job_apply_ai.answerlibrary.services.impl;

import com.job_apply_ai_be.job_apply_ai.answerlibrary.dto.AnswerLibraryItemRequestDTO;
import com.job_apply_ai_be.job_apply_ai.answerlibrary.dto.AnswerLibraryItemResponseDTO;

import java.util.List;
import java.util.UUID;

public interface IAnswerLibraryImpl {

    /** 409 se question ja existir. */
    AnswerLibraryItemResponseDTO create(AnswerLibraryItemRequestDTO request);

    List<AnswerLibraryItemResponseDTO> findAll();

    /** 404 sem o item, 409 se a nova question colidir com a de outro item. */
    AnswerLibraryItemResponseDTO update(UUID id, AnswerLibraryItemRequestDTO request);

    /** 404 sem o item. */
    void delete(UUID id);
}
