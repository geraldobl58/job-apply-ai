package com.job_apply_ai_be.job_apply_ai.answerlibrary.controllers;

import com.job_apply_ai_be.job_apply_ai.answerlibrary.dto.AnswerLibraryItemRequestDTO;
import com.job_apply_ai_be.job_apply_ai.answerlibrary.dto.AnswerLibraryItemResponseDTO;
import com.job_apply_ai_be.job_apply_ai.answerlibrary.services.impl.IAnswerLibraryImpl;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/answer-library")
@RequiredArgsConstructor
@Tag(name = "Answer Library", description = "Biblioteca pessoal de perguntas/respostas padrao de formulario")
public class AnswerLibraryController {
    private final IAnswerLibraryImpl answerLibraryService;

    @PostMapping
    public ResponseEntity<AnswerLibraryItemResponseDTO> create(@Valid @RequestBody AnswerLibraryItemRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(answerLibraryService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<AnswerLibraryItemResponseDTO>> findAll() {
        return ResponseEntity.status(HttpStatus.OK).body(answerLibraryService.findAll());
    }

    @PutMapping("/{id}")
    public ResponseEntity<AnswerLibraryItemResponseDTO> update(
            @PathVariable UUID id,
            @Valid @RequestBody AnswerLibraryItemRequestDTO request) {
        return ResponseEntity.status(HttpStatus.OK).body(answerLibraryService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        answerLibraryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
