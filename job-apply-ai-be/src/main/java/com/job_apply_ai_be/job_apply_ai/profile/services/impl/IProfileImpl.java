package com.job_apply_ai_be.job_apply_ai.profile.services.impl;

import com.job_apply_ai_be.job_apply_ai.profile.dto.ProfileRequestDTO;
import com.job_apply_ai_be.job_apply_ai.profile.dto.ProfileResponseDTO;

import java.util.List;
import java.util.UUID;

public interface IProfileImpl {
   ProfileResponseDTO create(ProfileRequestDTO request);
   List<ProfileResponseDTO> findAll();
   ProfileResponseDTO update(UUID id, ProfileRequestDTO request);
}
