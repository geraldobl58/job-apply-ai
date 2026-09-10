package com.job_apply_ai_be.job_apply_ai.answerlibrary.services;

import com.job_apply_ai_be.job_apply_ai.answerlibrary.dto.AnswerLibraryItemRequestDTO;
import com.job_apply_ai_be.job_apply_ai.answerlibrary.dto.AnswerLibraryItemResponseDTO;
import com.job_apply_ai_be.job_apply_ai.answerlibrary.entities.AnswerLibraryItem;
import com.job_apply_ai_be.job_apply_ai.answerlibrary.mapper.IAnswerLibraryMapper;
import com.job_apply_ai_be.job_apply_ai.answerlibrary.repositories.AnswerLibraryItemRepository;
import com.job_apply_ai_be.job_apply_ai.answerlibrary.services.impl.IAnswerLibraryImpl;
import com.job_apply_ai_be.job_apply_ai.common.exceptions.DuplicateResourceException;
import com.job_apply_ai_be.job_apply_ai.common.exceptions.NotFoundResourceException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AnswerLibraryService implements IAnswerLibraryImpl {
    private final AnswerLibraryItemRepository answerLibraryItemRepository;
    private final IAnswerLibraryMapper answerLibraryMapper;

    @Override
    @Transactional
    public AnswerLibraryItemResponseDTO create(AnswerLibraryItemRequestDTO request) {
        if (answerLibraryItemRepository.existsByQuestion(request.getQuestion())) {
            throw new DuplicateResourceException(
                    "AnswerLibraryItem with question '" + request.getQuestion() + "'" + " already exists"
            );
        }

        AnswerLibraryItem item = answerLibraryMapper.toEntity(request);
        // saveAndFlush força o INSERT agora: sem isso @CreationTimestamp só é
        // preenchido no commit, e a resposta sairia com createdAt nulo.
        return answerLibraryMapper.toResponse(answerLibraryItemRepository.saveAndFlush(item));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AnswerLibraryItemResponseDTO> findAll() {
        return answerLibraryItemRepository.findAll()
                .stream()
                .map(answerLibraryMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public AnswerLibraryItemResponseDTO update(UUID id, AnswerLibraryItemRequestDTO request) {
        AnswerLibraryItem existing = findOrThrow(id);

        if (answerLibraryItemRepository.existsByQuestionAndIdNot(request.getQuestion(), id)) {
            throw new DuplicateResourceException(
                    "AnswerLibraryItem with question '" + request.getQuestion() + "'" + " already exists"
            );
        }

        answerLibraryMapper.updateEntity(request, existing);
        return answerLibraryMapper.toResponse(answerLibraryItemRepository.saveAndFlush(existing));
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        answerLibraryItemRepository.delete(findOrThrow(id));
    }

    private AnswerLibraryItem findOrThrow(UUID id) {
        return answerLibraryItemRepository.findById(id)
                .orElseThrow(() -> new NotFoundResourceException(
                        "AnswerLibraryItem with id '" + id + "'" + " not found"
                ));
    }
}
