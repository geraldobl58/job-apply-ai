package com.job_apply_ai_be.job_apply_ai.profile.controllers;

import com.job_apply_ai_be.job_apply_ai.common.exceptions.InvalidFileException;
import com.job_apply_ai_be.job_apply_ai.profile.dto.ProfileRequestDTO;
import com.job_apply_ai_be.job_apply_ai.profile.dto.ProfileResponseDTO;
import com.job_apply_ai_be.job_apply_ai.profile.services.impl.IProfileImpl;
import com.job_apply_ai_be.job_apply_ai.profile.services.impl.IProfileParseImpl;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/profile")
@RequiredArgsConstructor
@Tag(name = "Profile", description = "Curriculo mestre: dados pessoais, experiencias, formacao e skills")
public class ProfileController {
    private final IProfileImpl profileService;
    private final IProfileParseImpl profileParseService;

    @PostMapping
    public ResponseEntity<ProfileResponseDTO> create(@Valid @RequestBody ProfileRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(profileService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<ProfileResponseDTO>> findAll() {
        return ResponseEntity.status(HttpStatus.OK).body(profileService.findAll());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProfileResponseDTO> update(
            @PathVariable UUID id,
            @Valid @RequestBody ProfileRequestDTO request) {
        return ResponseEntity.status(HttpStatus.OK).body(profileService.update(id, request));
    }

    /**
     * Extrai o texto do PDF e devolve um ProfileRequestDTO ja estruturado pra
     * preencher o formulario — nao salva nada, quem envia revisa e confirma
     * com o POST/PUT de sempre.
     */
    @PostMapping("/parse-resume")
    public ResponseEntity<ProfileRequestDTO> parseResume(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new InvalidFileException("Arquivo enviado esta vazio");
        }
        if (!"application/pdf".equals(file.getContentType())) {
            throw new InvalidFileException("Envie um arquivo PDF");
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException ex) {
            throw new InvalidFileException("Nao foi possivel ler o arquivo enviado: " + ex.getMessage());
        }

        return ResponseEntity.status(HttpStatus.OK).body(profileParseService.parse(bytes));
    }
}
