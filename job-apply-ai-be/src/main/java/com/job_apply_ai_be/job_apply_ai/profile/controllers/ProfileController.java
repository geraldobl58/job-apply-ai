package com.job_apply_ai_be.job_apply_ai.profile.controllers;

import com.job_apply_ai_be.job_apply_ai.profile.dto.ProfileRequestDTO;
import com.job_apply_ai_be.job_apply_ai.profile.dto.ProfileResponseDTO;
import com.job_apply_ai_be.job_apply_ai.profile.services.impl.IProfileImpl;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/profile")
@RequiredArgsConstructor
@Tag(name = "Profile", description = "Curriculo mestre: dados pessoais, experiencias, formacao e skills")
public class ProfileController {
    private final IProfileImpl profileService;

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

}
