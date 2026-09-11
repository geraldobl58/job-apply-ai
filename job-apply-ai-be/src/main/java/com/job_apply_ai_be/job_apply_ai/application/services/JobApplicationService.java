package com.job_apply_ai_be.job_apply_ai.application.services;

import com.job_apply_ai_be.job_apply_ai.application.dto.ApproveBatchRequestDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.BatchApprovalErrorDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.BatchApprovalResultDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.CoverLetterContentDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.DocxFileDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.JobApplicationResponseDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.JobApplicationSearchParamsDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.JobApplicationSortField;
import com.job_apply_ai_be.job_apply_ai.application.dto.ResumeContentDTO;
import com.job_apply_ai_be.job_apply_ai.application.entities.JobApplication;
import com.job_apply_ai_be.job_apply_ai.application.entities.JobApplicationStatus;
import com.job_apply_ai_be.job_apply_ai.application.mapper.IApplicationMapper;
import com.job_apply_ai_be.job_apply_ai.application.repositories.JobApplicationRepository;
import com.job_apply_ai_be.job_apply_ai.application.services.impl.IApplicationImpl;
import com.job_apply_ai_be.job_apply_ai.application.services.impl.ICoverLetterDocxImpl;
import com.job_apply_ai_be.job_apply_ai.application.services.impl.ICoverLetterGenerationImpl;
import com.job_apply_ai_be.job_apply_ai.application.services.impl.IResumeDocxImpl;
import com.job_apply_ai_be.job_apply_ai.application.services.impl.IResumeGenerationImpl;
import com.job_apply_ai_be.job_apply_ai.common.enums.Language;
import com.job_apply_ai_be.job_apply_ai.common.exceptions.AiGenerationException;
import com.job_apply_ai_be.job_apply_ai.common.exceptions.ApiException;
import com.job_apply_ai_be.job_apply_ai.common.exceptions.InvalidStatusTransitionException;
import com.job_apply_ai_be.job_apply_ai.common.exceptions.NotFoundResourceException;
import com.job_apply_ai_be.job_apply_ai.job.entities.Job;
import com.job_apply_ai_be.job_apply_ai.job.repositories.JobRepository;
import com.job_apply_ai_be.job_apply_ai.profile.entities.Profile;
import com.job_apply_ai_be.job_apply_ai.profile.repositories.ProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JobApplicationService implements IApplicationImpl {
    private final JobApplicationRepository jobApplicationRepository;
    private final JobRepository jobRepository;
    private final ProfileRepository profileRepository;
    private final IResumeGenerationImpl resumeGenerationService;
    private final ICoverLetterGenerationImpl coverLetterGenerationService;
    private final IResumeDocxImpl resumeDocxService;
    private final ICoverLetterDocxImpl coverLetterDocxService;
    private final IApplicationMapper applicationMapper;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public JobApplicationResponseDTO generate(UUID jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new NotFoundResourceException("Job with id '" + jobId + "' not found"));

        Profile profile = profileRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new NotFoundResourceException(
                        "No Profile found — cadastre um perfil antes de gerar um curriculo"
                ));

        // SPEC 29: gera as duas versoes de idioma juntas (2 chamadas a Claude) —
        // o usuario nao deveria ter que regenerar so pra trocar de idioma depois.
        ResumeContentDTO contentPt = resumeGenerationService.generate(profile, job, Language.PT);
        ResumeContentDTO contentEn = resumeGenerationService.generate(profile, job, Language.EN);
        List<String> warnings = AtsChecklistValidator.validate(contentPt, job, profile);

        // orElseGet: mesma JobApplication se a vaga ja tinha uma (regenera), nova se nao tinha.
        JobApplication jobApplication = jobApplicationRepository.findByJobId(jobId).orElseGet(JobApplication::new);
        jobApplication.setJob(job);
        jobApplication.setStatus(JobApplicationStatus.GENERATED);
        jobApplication.setResumeContentPt(serialize(contentPt));
        jobApplication.setResumeContentEn(serialize(contentEn));

        // @ElementCollection: clear + addAll, nunca trocar a instancia da lista (mesmo padrao do Profile.skills).
        jobApplication.getAtsWarnings().clear();
        jobApplication.getAtsWarnings().addAll(warnings);

        return applicationMapper.toResponse(jobApplicationRepository.saveAndFlush(jobApplication));
    }

    @Override
    @Transactional
    public JobApplicationResponseDTO generateCoverLetter(UUID jobId) {
        JobApplication jobApplication = jobApplicationRepository.findByJobId(jobId)
                .orElseThrow(() -> new NotFoundResourceException(
                        "JobApplication for job '" + jobId + "' not found — gere o curriculo antes da carta"
                ));

        Profile profile = profileRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new NotFoundResourceException(
                        "No Profile found — cadastre um perfil antes de gerar uma carta de apresentacao"
                ));

        CoverLetterContentDTO contentPt = coverLetterGenerationService.generate(profile, jobApplication.getJob(), Language.PT);
        CoverLetterContentDTO contentEn = coverLetterGenerationService.generate(profile, jobApplication.getJob(), Language.EN);
        jobApplication.setCoverLetterContentPt(serialize(contentPt));
        jobApplication.setCoverLetterContentEn(serialize(contentEn));

        return applicationMapper.toResponse(jobApplicationRepository.saveAndFlush(jobApplication));
    }

    @Override
    @Transactional
    public JobApplicationResponseDTO submit(UUID jobId) {
        JobApplication jobApplication = findJobApplicationOrThrow(jobId);
        if (jobApplication.getStatus() != JobApplicationStatus.GENERATED) {
            throw new InvalidStatusTransitionException(
                    "Cannot submit JobApplication for job '" + jobId + "' from status " + jobApplication.getStatus()
            );
        }
        jobApplication.setStatus(JobApplicationStatus.AWAITING_APPROVAL);
        return applicationMapper.toResponse(jobApplicationRepository.saveAndFlush(jobApplication));
    }

    @Override
    @Transactional
    public JobApplicationResponseDTO approve(UUID jobId) {
        return applicationMapper.toResponse(approveInternal(jobId));
    }

    // Sem @Transactional proprio: chamado tanto por approve() (que ja tem sua propria
    // transacao) quanto por approveBatch, que precisa capturar a excecao por item sem
    // deixar escapar do proxy — self-invocation faria o @Transactional daqui nao valer
    // dentro do loop do approveBatch de qualquer forma (limitacao conhecida do Spring AOP).
    private JobApplication approveInternal(UUID jobId) {
        JobApplication jobApplication = findJobApplicationOrThrow(jobId);
        if (jobApplication.getStatus() != JobApplicationStatus.AWAITING_APPROVAL) {
            throw new InvalidStatusTransitionException(
                    "Cannot approve JobApplication for job '" + jobId + "' from status " + jobApplication.getStatus()
            );
        }
        jobApplication.setStatus(JobApplicationStatus.APPROVED);
        return jobApplicationRepository.saveAndFlush(jobApplication);
    }

    @Override
    @Transactional
    public BatchApprovalResultDTO approveBatch(ApproveBatchRequestDTO request) {
        List<UUID> approved = new ArrayList<>();
        List<BatchApprovalErrorDTO> failed = new ArrayList<>();

        for (UUID jobId : request.jobIds()) {
            try {
                approveInternal(jobId);
                approved.add(jobId);
            } catch (ApiException ex) {
                failed.add(new BatchApprovalErrorDTO(jobId, ex.getMessage()));
            }
        }

        return new BatchApprovalResultDTO(approved, failed);
    }

    @Override
    @Transactional
    public JobApplicationResponseDTO discard(UUID jobId) {
        // Sem checagem de status atual: "descartada a qualquer momento" e regra de negocio do roadmap.
        JobApplication jobApplication = findJobApplicationOrThrow(jobId);
        jobApplication.setStatus(JobApplicationStatus.DISCARDED);
        return applicationMapper.toResponse(jobApplicationRepository.saveAndFlush(jobApplication));
    }

    @Override
    @Transactional
    public JobApplicationResponseDTO markSent(UUID jobId) {
        JobApplication jobApplication = findJobApplicationOrThrow(jobId);
        if (jobApplication.getStatus() != JobApplicationStatus.APPROVED) {
            throw new InvalidStatusTransitionException(
                    "Cannot mark JobApplication for job '" + jobId + "' as sent from status " + jobApplication.getStatus()
            );
        }
        jobApplication.setStatus(JobApplicationStatus.SENT);
        jobApplication.setSentAt(LocalDateTime.now());
        return applicationMapper.toResponse(jobApplicationRepository.saveAndFlush(jobApplication));
    }

    @Override
    @Transactional
    public JobApplicationResponseDTO markResponded(UUID jobId) {
        JobApplication jobApplication = findJobApplicationOrThrow(jobId);
        if (jobApplication.getStatus() != JobApplicationStatus.SENT) {
            throw new InvalidStatusTransitionException(
                    "Cannot mark JobApplication for job '" + jobId + "' as responded from status " + jobApplication.getStatus()
            );
        }
        jobApplication.setStatus(JobApplicationStatus.RESPONDED);
        jobApplication.setRespondedAt(LocalDateTime.now());
        return applicationMapper.toResponse(jobApplicationRepository.saveAndFlush(jobApplication));
    }

    @Override
    @Transactional(readOnly = true)
    public JobApplicationResponseDTO findByJobId(UUID jobId) {
        return applicationMapper.toResponse(findJobApplicationOrThrow(jobId));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<JobApplicationResponseDTO> findAll(JobApplicationSearchParamsDTO params) {
        int page = Math.max(0, params.page());
        int size = Math.min(Math.max(1, params.size()), 100);
        Sort sort = Sort.by(params.direction(), sortProperty(params.sortBy()));
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<JobApplication> jobApplications = params.status() == null
                ? jobApplicationRepository.findAll(pageable)
                : jobApplicationRepository.findByStatus(params.status(), pageable);

        return jobApplications.map(applicationMapper::toResponse);
    }

    private String sortProperty(JobApplicationSortField sortBy) {
        return switch (sortBy) {
            case CREATED_AT -> "createdAt";
            case UPDATED_AT -> "updatedAt";
            case STATUS -> "status";
        };
    }

    @Override
    @Transactional(readOnly = true)
    public DocxFileDTO resumeDocx(UUID jobId, Language language) {
        JobApplication jobApplication = findJobApplicationOrThrow(jobId);
        String resumeJson = language == Language.EN ? jobApplication.getResumeContentEn() : jobApplication.getResumeContentPt();
        if (resumeJson == null) {
            throw new NotFoundResourceException(
                    "Resume for job '" + jobId + "' in language '" + language + "' not found — gere o curriculo antes de exportar"
            );
        }
        Profile profile = findProfileOrThrow();
        ResumeContentDTO content = deserializeResume(resumeJson);

        byte[] docx = resumeDocxService.render(content, profile, jobApplication.getJob());
        String filename = FilenameSanitizer.forResume(profile, jobApplication.getJob());
        return new DocxFileDTO(filename, docx);
    }

    @Override
    @Transactional(readOnly = true)
    public DocxFileDTO coverLetterDocx(UUID jobId, Language language) {
        JobApplication jobApplication = findJobApplicationOrThrow(jobId);
        String coverLetterJson = language == Language.EN
                ? jobApplication.getCoverLetterContentEn()
                : jobApplication.getCoverLetterContentPt();
        if (coverLetterJson == null) {
            throw new NotFoundResourceException(
                    "Cover letter for job '" + jobId + "' in language '" + language + "' not found — gere a carta antes de exportar"
            );
        }
        Profile profile = findProfileOrThrow();
        CoverLetterContentDTO content = deserializeCoverLetter(coverLetterJson);

        byte[] docx = coverLetterDocxService.render(content, profile, jobApplication.getJob());
        String filename = FilenameSanitizer.forCoverLetter(profile, jobApplication.getJob());
        return new DocxFileDTO(filename, docx);
    }

    private JobApplication findJobApplicationOrThrow(UUID jobId) {
        return jobApplicationRepository.findByJobId(jobId)
                .orElseThrow(() -> new NotFoundResourceException(
                        "JobApplication for job '" + jobId + "' not found"
                ));
    }

    private Profile findProfileOrThrow() {
        return profileRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new NotFoundResourceException("No Profile found"));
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

    private ResumeContentDTO deserializeResume(String json) {
        try {
            return objectMapper.readValue(json, ResumeContentDTO.class);
        } catch (JacksonException ex) {
            throw new AiGenerationException("Curriculo salvo em formato invalido: " + ex.getMessage());
        }
    }

    private CoverLetterContentDTO deserializeCoverLetter(String json) {
        try {
            return objectMapper.readValue(json, CoverLetterContentDTO.class);
        } catch (JacksonException ex) {
            throw new AiGenerationException("Carta de apresentacao salva em formato invalido: " + ex.getMessage());
        }
    }
}
