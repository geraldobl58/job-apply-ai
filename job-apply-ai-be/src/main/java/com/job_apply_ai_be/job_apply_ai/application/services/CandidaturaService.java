package com.job_apply_ai_be.job_apply_ai.application.services;

import com.job_apply_ai_be.job_apply_ai.application.dto.CandidaturaResponseDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.CoverLetterContentDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.ResumeContentDTO;
import com.job_apply_ai_be.job_apply_ai.application.entities.Candidatura;
import com.job_apply_ai_be.job_apply_ai.application.entities.CandidaturaStatus;
import com.job_apply_ai_be.job_apply_ai.application.mapper.IApplicationMapper;
import com.job_apply_ai_be.job_apply_ai.application.repositories.CandidaturaRepository;
import com.job_apply_ai_be.job_apply_ai.application.services.impl.IApplicationImpl;
import com.job_apply_ai_be.job_apply_ai.application.services.impl.ICoverLetterGenerationImpl;
import com.job_apply_ai_be.job_apply_ai.application.services.impl.IResumeGenerationImpl;
import com.job_apply_ai_be.job_apply_ai.common.exceptions.AiGenerationException;
import com.job_apply_ai_be.job_apply_ai.common.exceptions.NotFoundResourceException;
import com.job_apply_ai_be.job_apply_ai.job.entities.Job;
import com.job_apply_ai_be.job_apply_ai.job.repositories.JobRepository;
import com.job_apply_ai_be.job_apply_ai.profile.entities.Profile;
import com.job_apply_ai_be.job_apply_ai.profile.repositories.ProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CandidaturaService implements IApplicationImpl {
    private final CandidaturaRepository candidaturaRepository;
    private final JobRepository jobRepository;
    private final ProfileRepository profileRepository;
    private final IResumeGenerationImpl resumeGenerationService;
    private final ICoverLetterGenerationImpl coverLetterGenerationService;
    private final IApplicationMapper applicationMapper;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public CandidaturaResponseDTO generate(UUID jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new NotFoundResourceException("Job with id '" + jobId + "' not found"));

        Profile profile = profileRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new NotFoundResourceException(
                        "No Profile found — cadastre um perfil antes de gerar um curriculo"
                ));

        ResumeContentDTO content = resumeGenerationService.generate(profile, job);
        List<String> warnings = AtsChecklistValidator.validate(content, job, profile);

        // orElseGet: mesma Candidatura se a vaga ja tinha uma (regenera), nova se nao tinha.
        Candidatura candidatura = candidaturaRepository.findByJobId(jobId).orElseGet(Candidatura::new);
        candidatura.setJob(job);
        candidatura.setStatus(CandidaturaStatus.GERADA);
        candidatura.setResumeContent(serialize(content));

        // @ElementCollection: clear + addAll, nunca trocar a instancia da lista (mesmo padrao do Profile.skills).
        candidatura.getAtsWarnings().clear();
        candidatura.getAtsWarnings().addAll(warnings);

        return applicationMapper.toResponse(candidaturaRepository.saveAndFlush(candidatura));
    }

    @Override
    @Transactional
    public CandidaturaResponseDTO generateCoverLetter(UUID jobId) {
        Candidatura candidatura = candidaturaRepository.findByJobId(jobId)
                .orElseThrow(() -> new NotFoundResourceException(
                        "Candidatura for job '" + jobId + "' not found — gere o curriculo antes da carta"
                ));

        Profile profile = profileRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new NotFoundResourceException(
                        "No Profile found — cadastre um perfil antes de gerar uma carta de apresentacao"
                ));

        CoverLetterContentDTO content = coverLetterGenerationService.generate(profile, candidatura.getJob());
        candidatura.setCoverLetterContent(serialize(content));

        return applicationMapper.toResponse(candidaturaRepository.saveAndFlush(candidatura));
    }

    @Override
    @Transactional(readOnly = true)
    public CandidaturaResponseDTO findByJobId(UUID jobId) {
        Candidatura candidatura = candidaturaRepository.findByJobId(jobId)
                .orElseThrow(() -> new NotFoundResourceException(
                        "Candidatura for job '" + jobId + "' not found"
                ));
        return applicationMapper.toResponse(candidatura);
    }

    private String serialize(ResumeContentDTO content) {
        try {
            return objectMapper.writeValueAsString(content);
        } catch (JacksonException ex) {
            throw new AiGenerationException("Falha ao serializar o curriculo gerado: " + ex.getMessage());
        }
    }

    private String serialize(CoverLetterContentDTO content) {
        try {
            return objectMapper.writeValueAsString(content);
        } catch (JacksonException ex) {
            throw new AiGenerationException("Falha ao serializar a carta de apresentacao gerada: " + ex.getMessage());
        }
    }
}
