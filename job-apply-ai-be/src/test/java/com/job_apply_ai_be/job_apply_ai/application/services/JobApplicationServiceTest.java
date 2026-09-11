package com.job_apply_ai_be.job_apply_ai.application.services;

import com.job_apply_ai_be.job_apply_ai.application.dto.ApproveBatchRequestDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.BatchApprovalResultDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.CoverLetterContentDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.DocxFileDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.JobApplicationResponseDTO;
import com.job_apply_ai_be.job_apply_ai.application.dto.ResumeContentDTO;
import com.job_apply_ai_be.job_apply_ai.application.entities.JobApplication;
import com.job_apply_ai_be.job_apply_ai.application.entities.JobApplicationStatus;
import com.job_apply_ai_be.job_apply_ai.application.mapper.IApplicationMapper;
import com.job_apply_ai_be.job_apply_ai.application.repositories.JobApplicationRepository;
import com.job_apply_ai_be.job_apply_ai.application.services.impl.ICoverLetterDocxImpl;
import com.job_apply_ai_be.job_apply_ai.application.services.impl.ICoverLetterGenerationImpl;
import com.job_apply_ai_be.job_apply_ai.application.services.impl.IResumeDocxImpl;
import com.job_apply_ai_be.job_apply_ai.application.services.impl.IResumeGenerationImpl;
import com.job_apply_ai_be.job_apply_ai.common.enums.Language;
import com.job_apply_ai_be.job_apply_ai.common.exceptions.InvalidStatusTransitionException;
import com.job_apply_ai_be.job_apply_ai.common.exceptions.NotFoundResourceException;
import com.job_apply_ai_be.job_apply_ai.job.entities.Job;
import com.job_apply_ai_be.job_apply_ai.job.repositories.JobRepository;
import com.job_apply_ai_be.job_apply_ai.profile.entities.Profile;
import com.job_apply_ai_be.job_apply_ai.profile.repositories.ProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JobApplicationServiceTest {

    @Mock
    private JobApplicationRepository jobApplicationRepository;
    @Mock
    private JobRepository jobRepository;
    @Mock
    private ProfileRepository profileRepository;
    @Mock
    private IResumeGenerationImpl resumeGenerationService;
    @Mock
    private ICoverLetterGenerationImpl coverLetterGenerationService;
    @Mock
    private IResumeDocxImpl resumeDocxService;
    @Mock
    private ICoverLetterDocxImpl coverLetterDocxService;
    @Mock
    private IApplicationMapper applicationMapper;

    private JobApplicationService jobApplicationService;

    private final UUID jobId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = JsonMapper.builder().build();
        jobApplicationService = new JobApplicationService(
                jobApplicationRepository, jobRepository, profileRepository,
                resumeGenerationService, coverLetterGenerationService,
                resumeDocxService, coverLetterDocxService,
                applicationMapper, objectMapper
        );
        // lenient: nem todo teste chega a salvar/mapear (os que testam 404/409
        // ou os caminhos de leitura de .docx nunca passam por aqui) — as
        // asserções destes testes olham pro estado da entidade capturada, nao
        // pro DTO de resposta (isso e responsabilidade do IApplicationMapper).
        lenient().when(applicationMapper.toResponse(any())).thenReturn(new JobApplicationResponseDTO());
        lenient().when(jobApplicationRepository.saveAndFlush(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void generateThrowsNotFoundWhenJobDoesNotExist() {
        when(jobRepository.findById(jobId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> jobApplicationService.generate(jobId))
                .isInstanceOf(NotFoundResourceException.class);
    }

    @Test
    void generateThrowsNotFoundWhenNoProfileExists() {
        when(jobRepository.findById(jobId)).thenReturn(Optional.of(new Job()));
        when(profileRepository.findAll()).thenReturn(List.of());

        assertThatThrownBy(() -> jobApplicationService.generate(jobId))
                .isInstanceOf(NotFoundResourceException.class);
    }

    @Test
    void generateCreatesBothLanguagesInASingleCallAndMarksStatusGenerated() {
        Job job = new Job();
        job.setDescription("Vaga de Java");
        when(jobRepository.findById(jobId)).thenReturn(Optional.of(job));
        when(profileRepository.findAll()).thenReturn(List.of(profileWithSkills()));
        when(jobApplicationRepository.findByJobId(jobId)).thenReturn(Optional.empty());

        ResumeContentDTO ptContent = resumeContent("Headline PT");
        ResumeContentDTO enContent = resumeContent("Headline EN");
        when(resumeGenerationService.generate(any(), any(), eq(Language.PT))).thenReturn(ptContent);
        when(resumeGenerationService.generate(any(), any(), eq(Language.EN))).thenReturn(enContent);

        jobApplicationService.generate(jobId);

        verify(resumeGenerationService).generate(any(), any(), eq(Language.PT));
        verify(resumeGenerationService).generate(any(), any(), eq(Language.EN));

        ArgumentCaptor<JobApplication> saved = ArgumentCaptor.forClass(JobApplication.class);
        verify(jobApplicationRepository).saveAndFlush(saved.capture());
        assertThat(saved.getValue().getStatus()).isEqualTo(JobApplicationStatus.GENERATED);
        assertThat(saved.getValue().getResumeContentPt()).contains("Headline PT");
        assertThat(saved.getValue().getResumeContentEn()).contains("Headline EN");
    }

    @Test
    void generateOnAnExistingJobApplicationOverwritesItInsteadOfCreatingASecondOne() {
        Job job = new Job();
        job.setDescription("Vaga de Java");
        JobApplication existing = new JobApplication();
        existing.setStatus(JobApplicationStatus.DISCARDED);

        when(jobRepository.findById(jobId)).thenReturn(Optional.of(job));
        when(profileRepository.findAll()).thenReturn(List.of(profileWithSkills()));
        when(jobApplicationRepository.findByJobId(jobId)).thenReturn(Optional.of(existing));
        when(resumeGenerationService.generate(any(), any(), any())).thenReturn(resumeContent("H"));

        jobApplicationService.generate(jobId);

        ArgumentCaptor<JobApplication> saved = ArgumentCaptor.forClass(JobApplication.class);
        verify(jobApplicationRepository).saveAndFlush(saved.capture());
        assertThat(saved.getValue()).isSameAs(existing);
        assertThat(saved.getValue().getStatus()).isEqualTo(JobApplicationStatus.GENERATED);
    }

    @Test
    void generateCoverLetterThrowsNotFoundWhenResumeWasNeverGenerated() {
        when(jobApplicationRepository.findByJobId(jobId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> jobApplicationService.generateCoverLetter(jobId))
                .isInstanceOf(NotFoundResourceException.class);
    }

    @Test
    void generateCoverLetterCreatesBothLanguages() {
        JobApplication jobApplication = new JobApplication();
        jobApplication.setJob(new Job());
        when(jobApplicationRepository.findByJobId(jobId)).thenReturn(Optional.of(jobApplication));
        when(profileRepository.findAll()).thenReturn(List.of(profileWithSkills()));
        when(coverLetterGenerationService.generate(any(), any(), eq(Language.PT)))
                .thenReturn(new CoverLetterContentDTO(List.of("Paragrafo PT")));
        when(coverLetterGenerationService.generate(any(), any(), eq(Language.EN)))
                .thenReturn(new CoverLetterContentDTO(List.of("Paragrafo EN")));

        jobApplicationService.generateCoverLetter(jobId);

        ArgumentCaptor<JobApplication> saved = ArgumentCaptor.forClass(JobApplication.class);
        verify(jobApplicationRepository).saveAndFlush(saved.capture());
        assertThat(saved.getValue().getCoverLetterContentPt()).contains("Paragrafo PT");
        assertThat(saved.getValue().getCoverLetterContentEn()).contains("Paragrafo EN");
    }

    @Test
    void submitMovesFromGeneratedToAwaitingApproval() {
        JobApplication jobApplication = applicationWithStatus(JobApplicationStatus.GENERATED);
        when(jobApplicationRepository.findByJobId(jobId)).thenReturn(Optional.of(jobApplication));

        jobApplicationService.submit(jobId);

        assertThat(jobApplication.getStatus()).isEqualTo(JobApplicationStatus.AWAITING_APPROVAL);
    }

    @Test
    void submitFromAnyOtherStatusIsRejected() {
        JobApplication jobApplication = applicationWithStatus(JobApplicationStatus.APPROVED);
        when(jobApplicationRepository.findByJobId(jobId)).thenReturn(Optional.of(jobApplication));

        assertThatThrownBy(() -> jobApplicationService.submit(jobId))
                .isInstanceOf(InvalidStatusTransitionException.class);
        verify(jobApplicationRepository, never()).saveAndFlush(any());
    }

    @Test
    void approveMovesFromAwaitingApprovalToApproved() {
        JobApplication jobApplication = applicationWithStatus(JobApplicationStatus.AWAITING_APPROVAL);
        when(jobApplicationRepository.findByJobId(jobId)).thenReturn(Optional.of(jobApplication));

        jobApplicationService.approve(jobId);

        assertThat(jobApplication.getStatus()).isEqualTo(JobApplicationStatus.APPROVED);
    }

    @Test
    void approveFromAnyOtherStatusIsRejected() {
        JobApplication jobApplication = applicationWithStatus(JobApplicationStatus.GENERATED);
        when(jobApplicationRepository.findByJobId(jobId)).thenReturn(Optional.of(jobApplication));

        assertThatThrownBy(() -> jobApplicationService.approve(jobId))
                .isInstanceOf(InvalidStatusTransitionException.class);
    }

    @Test
    void discardWorksFromAnyStatusWithoutPrecondition() {
        JobApplication jobApplication = applicationWithStatus(JobApplicationStatus.SENT);
        when(jobApplicationRepository.findByJobId(jobId)).thenReturn(Optional.of(jobApplication));

        jobApplicationService.discard(jobId);

        assertThat(jobApplication.getStatus()).isEqualTo(JobApplicationStatus.DISCARDED);
    }

    @Test
    void markSentMovesFromApprovedToSentAndStampsSentAt() {
        JobApplication jobApplication = applicationWithStatus(JobApplicationStatus.APPROVED);
        when(jobApplicationRepository.findByJobId(jobId)).thenReturn(Optional.of(jobApplication));

        jobApplicationService.markSent(jobId);

        assertThat(jobApplication.getStatus()).isEqualTo(JobApplicationStatus.SENT);
        assertThat(jobApplication.getSentAt()).isNotNull();
    }

    @Test
    void markSentFromAnyOtherStatusIsRejected() {
        JobApplication jobApplication = applicationWithStatus(JobApplicationStatus.GENERATED);
        when(jobApplicationRepository.findByJobId(jobId)).thenReturn(Optional.of(jobApplication));

        assertThatThrownBy(() -> jobApplicationService.markSent(jobId))
                .isInstanceOf(InvalidStatusTransitionException.class);
    }

    @Test
    void markRespondedMovesFromSentToRespondedAndStampsRespondedAt() {
        JobApplication jobApplication = applicationWithStatus(JobApplicationStatus.SENT);
        when(jobApplicationRepository.findByJobId(jobId)).thenReturn(Optional.of(jobApplication));

        jobApplicationService.markResponded(jobId);

        assertThat(jobApplication.getStatus()).isEqualTo(JobApplicationStatus.RESPONDED);
        assertThat(jobApplication.getRespondedAt()).isNotNull();
    }

    @Test
    void markRespondedFromAnyOtherStatusIsRejected() {
        JobApplication jobApplication = applicationWithStatus(JobApplicationStatus.APPROVED);
        when(jobApplicationRepository.findByJobId(jobId)).thenReturn(Optional.of(jobApplication));

        assertThatThrownBy(() -> jobApplicationService.markResponded(jobId))
                .isInstanceOf(InvalidStatusTransitionException.class);
    }

    @Test
    void approveBatchApprovesValidItemsAndCollectsErrorsForInvalidOnesWithoutAborting() {
        UUID okJobId = UUID.randomUUID();
        UUID invalidJobId = UUID.randomUUID();
        when(jobApplicationRepository.findByJobId(okJobId))
                .thenReturn(Optional.of(applicationWithStatus(JobApplicationStatus.AWAITING_APPROVAL)));
        when(jobApplicationRepository.findByJobId(invalidJobId))
                .thenReturn(Optional.of(applicationWithStatus(JobApplicationStatus.GENERATED)));

        BatchApprovalResultDTO result = jobApplicationService.approveBatch(
                new ApproveBatchRequestDTO(List.of(okJobId, invalidJobId)));

        assertThat(result.approved()).containsExactly(okJobId);
        assertThat(result.failed()).hasSize(1);
        assertThat(result.failed().getFirst().jobId()).isEqualTo(invalidJobId);
    }

    @Test
    void resumeDocxThrowsNotFoundWhenThatLanguageWasNeverGenerated() {
        JobApplication jobApplication = applicationWithStatus(JobApplicationStatus.GENERATED);
        jobApplication.setResumeContentPt("{}");
        jobApplication.setJob(new Job());
        when(jobApplicationRepository.findByJobId(jobId)).thenReturn(Optional.of(jobApplication));

        assertThatThrownBy(() -> jobApplicationService.resumeDocx(jobId, Language.EN))
                .isInstanceOf(NotFoundResourceException.class);
    }

    @Test
    void resumeDocxRendersTheContentInTheRequestedLanguage() {
        JobApplication jobApplication = applicationWithStatus(JobApplicationStatus.GENERATED);
        jobApplication.setResumeContentPt(resumeJson("Headline PT"));
        jobApplication.setResumeContentEn(resumeJson("Headline EN"));
        Job job = new Job();
        job.setTitle("Engenheiro de Software");
        jobApplication.setJob(job);
        when(jobApplicationRepository.findByJobId(jobId)).thenReturn(Optional.of(jobApplication));
        when(profileRepository.findAll()).thenReturn(List.of(profileWithSkills()));

        ArgumentCaptor<ResumeContentDTO> rendered = ArgumentCaptor.forClass(ResumeContentDTO.class);
        when(resumeDocxService.render(rendered.capture(), any(), any())).thenReturn(new byte[]{1, 2, 3});

        DocxFileDTO file = jobApplicationService.resumeDocx(jobId, Language.EN);

        assertThat(rendered.getValue().headline()).isEqualTo("Headline EN");
        assertThat(file.content()).containsExactly(1, 2, 3);
    }

    @Test
    void coverLetterDocxThrowsNotFoundWhenThatLanguageWasNeverGenerated() {
        JobApplication jobApplication = applicationWithStatus(JobApplicationStatus.GENERATED);
        jobApplication.setJob(new Job());
        when(jobApplicationRepository.findByJobId(jobId)).thenReturn(Optional.of(jobApplication));

        assertThatThrownBy(() -> jobApplicationService.coverLetterDocx(jobId, Language.PT))
                .isInstanceOf(NotFoundResourceException.class);
    }

    private JobApplication applicationWithStatus(JobApplicationStatus status) {
        JobApplication jobApplication = new JobApplication();
        jobApplication.setStatus(status);
        return jobApplication;
    }

    private Profile profileWithSkills() {
        Profile profile = new Profile();
        profile.setName("Geraldo Luiz");
        profile.setSkills(List.of("Java"));
        return profile;
    }

    private ResumeContentDTO resumeContent(String headline) {
        return new ResumeContentDTO(headline, "Summary", List.of("Java"), List.of(), List.of());
    }

    private String resumeJson(String headline) {
        return "{\"headline\":\"" + headline + "\",\"summary\":\"S\",\"skills\":[],\"experiences\":[],\"educations\":[]}";
    }
}
