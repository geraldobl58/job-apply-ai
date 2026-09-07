package com.job_apply_ai_be.job_apply_ai.job.services.impl;

import com.job_apply_ai_be.job_apply_ai.job.dto.JobRequestDTO;
import com.job_apply_ai_be.job_apply_ai.job.dto.JobResponseDTO;

import java.util.List;
import java.util.UUID;

public interface IJobImpl {
    JobResponseDTO create(JobRequestDTO request);
    List<JobResponseDTO> findAll();
    JobResponseDTO findById(UUID id);
    List<JobResponseDTO> findSaved();
    JobResponseDTO update(UUID id, JobRequestDTO request);
    JobResponseDTO toggleSaved(UUID id);
    void delete(UUID id);
}
