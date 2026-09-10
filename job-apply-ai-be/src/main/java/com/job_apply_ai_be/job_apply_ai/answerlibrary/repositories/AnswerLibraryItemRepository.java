package com.job_apply_ai_be.job_apply_ai.answerlibrary.repositories;

import com.job_apply_ai_be.job_apply_ai.answerlibrary.entities.AnswerLibraryItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AnswerLibraryItemRepository extends JpaRepository<AnswerLibraryItem, UUID> {
    boolean existsByQuestion(String question);

    boolean existsByQuestionAndIdNot(String question, UUID id);
}
