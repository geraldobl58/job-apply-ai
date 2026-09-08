package com.job_apply_ai_be.job_apply_ai.job.services;

import com.job_apply_ai_be.job_apply_ai.common.exceptions.DuplicateResourceException;
import com.job_apply_ai_be.job_apply_ai.common.exceptions.NotFoundResourceException;
import com.job_apply_ai_be.job_apply_ai.common.scraping.JobText;
import com.job_apply_ai_be.job_apply_ai.job.dto.JobRequestDTO;
import com.job_apply_ai_be.job_apply_ai.job.dto.JobResponseDTO;
import com.job_apply_ai_be.job_apply_ai.job.dto.MatchResultDTO;
import com.job_apply_ai_be.job_apply_ai.job.dto.RegionReprocessResultDTO;
import com.job_apply_ai_be.job_apply_ai.job.entities.Job;
import com.job_apply_ai_be.job_apply_ai.job.mapper.IJobMapper;
import com.job_apply_ai_be.job_apply_ai.job.repositories.JobRepository;
import com.job_apply_ai_be.job_apply_ai.job.services.impl.IJobImpl;
import com.job_apply_ai_be.job_apply_ai.job.services.impl.IMatchImpl;
import com.job_apply_ai_be.job_apply_ai.job.services.impl.IMatchRuleImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JobService implements IJobImpl {
    private final JobRepository jobRepository;
    private final IJobMapper jobMapper;
    private final IMatchImpl matchService;
    private final IMatchRuleImpl matchRuleService;

    @Override
    @Transactional
    public JobResponseDTO create(JobRequestDTO request) {
        if (jobRepository.existsByUrl(request.getUrl())) {
            throw new DuplicateResourceException(
                    "Job with url '" + request.getUrl() + "'" + " already exists"
            );
        }

        Job job = jobMapper.toEntity(request);
        job.setMatchScore(matchService.calculateScore(job));
        job.setRemoteEligibleLatam(
                JobText.parseRemoteEligibility(job.getWorkMode(), job.getLocation(), job.getDescription())
        );
        return jobMapper.toResponse(jobRepository.saveAndFlush(job));
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobResponseDTO> findAll(Integer minScore, Boolean remoteOnly) {
        double threshold = minScore != null
                ? minScore
                : matchRuleService.getOrCreate().getThresholdPercentage();

        return jobRepository.findAllByMinScoreAndRemoteOnly(threshold, Boolean.TRUE.equals(remoteOnly))
                .stream()
                .map(jobMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public JobResponseDTO findById(UUID id) {
        return jobMapper.toResponse(findOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobResponseDTO> findSaved() {
        return jobRepository.findBySavedTrueOrderByCreatedAtDesc()
                .stream()
                .map(jobMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public JobResponseDTO update(UUID id, JobRequestDTO request) {
        Job job = findOrThrow(id);

        // A url é unique: so barra se ela mudou e a nova ja pertence a outra vaga.
        if (!job.getUrl().equals(request.getUrl()) && jobRepository.existsByUrl(request.getUrl())) {
            throw new DuplicateResourceException(
                    "Job with url '" + request.getUrl() + "'" + " already exists"
            );
        }

        jobMapper.updateEntity(request, job);
        return jobMapper.toResponse(jobRepository.saveAndFlush(job));
    }

    @Override
    @Transactional
    public JobResponseDTO toggleSaved(UUID id) {
        Job job = findOrThrow(id);
        job.setSaved(!job.isSaved());
        return jobMapper.toResponse(jobRepository.saveAndFlush(job));
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        jobRepository.delete(findOrThrow(id));
    }

    @Override
    @Transactional
    public MatchResultDTO recalculateScores() {
        List<Job> jobs = jobRepository.findAll();
        jobs.forEach(job -> job.setMatchScore(matchService.calculateScore(job)));
        jobRepository.saveAll(jobs);
        return new MatchResultDTO(jobs.size());
    }

    @Override
    @Transactional
    public RegionReprocessResultDTO reprocessRegion() {
        List<Job> jobs = jobRepository.findAll();
        jobs.forEach(job -> job.setRemoteEligibleLatam(
                JobText.parseRemoteEligibility(job.getWorkMode(), job.getLocation(), job.getDescription())
        ));
        jobRepository.saveAll(jobs);
        return new RegionReprocessResultDTO(jobs.size());
    }

    private Job findOrThrow(UUID id) {
        return jobRepository
                .findById(id)
                .orElseThrow(() -> new NotFoundResourceException(
                        "Job with id '" + id + "'" + " not found"
                ));
    }
}
