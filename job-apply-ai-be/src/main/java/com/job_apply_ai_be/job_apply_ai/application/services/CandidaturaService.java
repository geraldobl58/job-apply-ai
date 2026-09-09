package com.job_apply_ai_be.job_apply_ai.application.services;

import com.job_apply_ai_be.job_apply_ai.application.dto.ApproveBatchRequestDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.BatchApprovalErrorDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.BatchApprovalResultDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.CandidaturaResponseDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.CandidaturaSearchParamsDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.CandidaturaSortField;
import com.job_apply_ai_be.job_apply_ai.application.dto.CoverLetterContentDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.DocxFileDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.ResumeContentDTO;
import com.job_apply_ai_be.job_apply_ai.application.entities.Candidatura;
import com.job_apply_ai_be.job_apply_ai.application.entities.CandidaturaStatus;
import com.job_apply_ai_be.job_apply_ai.application.mapper.IApplicationMapper;
import com.job_apply_ai_be.job_apply_ai.application.repositories.CandidaturaRepository;
import com.job_apply_ai_be.job_apply_ai.application.services.impl.IApplicationImpl;
import com.job_apply_ai_be.job_apply_ai.application.services.impl.ICoverLetterDocxImpl;
import com.job_apply_ai_be.job_apply_ai.application.services.impl.ICoverLetterGenerationImpl;
import com.job_apply_ai_be.job_apply_ai.application.services.impl.IResumeDocxImpl;
import com.job_apply_ai_be.job_apply_ai.application.services.impl.IResumeGenerationImpl;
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

import java.util.ArrayList;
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
    private final IResumeDocxImpl resumeDocxService;
    private final ICoverLetterDocxImpl coverLetterDocxService;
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
    @Transactional
    public CandidaturaResponseDTO submit(UUID jobId) {
        Candidatura candidatura = findCandidaturaOrThrow(jobId);
        if (candidatura.getStatus() != CandidaturaStatus.GERADA) {
            throw new InvalidStatusTransitionException(
                    "Cannot submit Candidatura for job '" + jobId + "' from status " + candidatura.getStatus()
            );
        }
        candidatura.setStatus(CandidaturaStatus.AGUARDANDO_APROVACAO);
        return applicationMapper.toResponse(candidaturaRepository.saveAndFlush(candidatura));
    }

    @Override
    @Transactional
    public CandidaturaResponseDTO approve(UUID jobId) {
        return applicationMapper.toResponse(approveInternal(jobId));
    }

    // Sem @Transactional proprio: chamado tanto por approve() (que ja tem sua propria
    // transacao) quanto por approveBatch, que precisa capturar a excecao por item sem
    // deixar escapar do proxy — self-invocation faria o @Transactional daqui nao valer
    // dentro do loop do approveBatch de qualquer forma (limitacao conhecida do Spring AOP).
    private Candidatura approveInternal(UUID jobId) {
        Candidatura candidatura = findCandidaturaOrThrow(jobId);
        if (candidatura.getStatus() != CandidaturaStatus.AGUARDANDO_APROVACAO) {
            throw new InvalidStatusTransitionException(
                    "Cannot approve Candidatura for job '" + jobId + "' from status " + candidatura.getStatus()
            );
        }
        candidatura.setStatus(CandidaturaStatus.APROVADA);
        return candidaturaRepository.saveAndFlush(candidatura);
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
    public CandidaturaResponseDTO discard(UUID jobId) {
        // Sem checagem de status atual: "descartada a qualquer momento" e regra de negocio do roadmap.
        Candidatura candidatura = findCandidaturaOrThrow(jobId);
        candidatura.setStatus(CandidaturaStatus.DESCARTADA);
        return applicationMapper.toResponse(candidaturaRepository.saveAndFlush(candidatura));
    }

    @Override
    @Transactional(readOnly = true)
    public CandidaturaResponseDTO findByJobId(UUID jobId) {
        return applicationMapper.toResponse(findCandidaturaOrThrow(jobId));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CandidaturaResponseDTO> findAll(CandidaturaSearchParamsDTO params) {
        int page = Math.max(0, params.page());
        int size = Math.min(Math.max(1, params.size()), 100);
        Sort sort = Sort.by(params.direction(), sortProperty(params.sortBy()));
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Candidatura> candidaturas = params.status() == null
                ? candidaturaRepository.findAll(pageable)
                : candidaturaRepository.findByStatus(params.status(), pageable);

        return candidaturas.map(applicationMapper::toResponse);
    }

    private String sortProperty(CandidaturaSortField sortBy) {
        return switch (sortBy) {
            case CREATED_AT -> "createdAt";
            case UPDATED_AT -> "updatedAt";
            case STATUS -> "status";
        };
    }

    @Override
    @Transactional(readOnly = true)
    public DocxFileDTO resumeDocx(UUID jobId) {
        Candidatura candidatura = findCandidaturaOrThrow(jobId);
        Profile profile = findProfileOrThrow();
        ResumeContentDTO content = deserializeResume(candidatura.getResumeContent());

        byte[] docx = resumeDocxService.render(content, profile, candidatura.getJob());
        String filename = FilenameSanitizer.forResume(profile, candidatura.getJob());
        return new DocxFileDTO(filename, docx);
    }

    @Override
    @Transactional(readOnly = true)
    public DocxFileDTO coverLetterDocx(UUID jobId) {
        Candidatura candidatura = findCandidaturaOrThrow(jobId);
        if (candidatura.getCoverLetterContent() == null) {
            throw new NotFoundResourceException(
                    "Cover letter for job '" + jobId + "' not found — gere a carta antes de exportar"
            );
        }
        Profile profile = findProfileOrThrow();
        CoverLetterContentDTO content = deserializeCoverLetter(candidatura.getCoverLetterContent());

        byte[] docx = coverLetterDocxService.render(content, profile, candidatura.getJob());
        String filename = FilenameSanitizer.forCoverLetter(profile, candidatura.getJob());
        return new DocxFileDTO(filename, docx);
    }

    private Candidatura findCandidaturaOrThrow(UUID jobId) {
        return candidaturaRepository.findByJobId(jobId)
                .orElseThrow(() -> new NotFoundResourceException(
                        "Candidatura for job '" + jobId + "' not found"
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
