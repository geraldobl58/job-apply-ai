package com.job_apply_ai_be.job_apply_ai.job.services;

import com.job_apply_ai_be.job_apply_ai.common.exceptions.DuplicateResourceException;
import com.job_apply_ai_be.job_apply_ai.job.dto.JobRequestDTO;
import com.job_apply_ai_be.job_apply_ai.job.dto.JobResponseDTO;
import com.job_apply_ai_be.job_apply_ai.job.dto.JobSearchParamsDTO;
import com.job_apply_ai_be.job_apply_ai.job.dto.JobSortField;
import com.job_apply_ai_be.job_apply_ai.job.dto.MatchRuleResponseDTO;
import com.job_apply_ai_be.job_apply_ai.job.entities.Job;
import com.job_apply_ai_be.job_apply_ai.job.mapper.IJobMapper;
import com.job_apply_ai_be.job_apply_ai.job.repositories.JobRepository;
import com.job_apply_ai_be.job_apply_ai.job.services.impl.IMatchImpl;
import com.job_apply_ai_be.job_apply_ai.job.services.impl.IMatchRuleImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JobServiceTest {

    @Mock
    private JobRepository jobRepository;
    @Mock
    private IJobMapper jobMapper;
    @Mock
    private IMatchImpl matchService;
    @Mock
    private IMatchRuleImpl matchRuleService;

    private JobService jobService;

    @BeforeEach
    void setUp() {
        jobService = new JobService(jobRepository, jobMapper, matchService, matchRuleService);
    }

    @Test
    void createRejectsADuplicateUrl() {
        JobRequestDTO request = new JobRequestDTO();
        request.setUrl("https://boards.greenhouse.io/acme/jobs/1");
        when(jobRepository.existsByUrl(request.getUrl())).thenReturn(true);

        assertThatThrownBy(() -> jobService.create(request))
                .isInstanceOf(DuplicateResourceException.class);

        verify(jobRepository, never()).saveAndFlush(any());
    }

    @Test
    void createComputesTheMatchScoreBeforeSaving() {
        JobRequestDTO request = new JobRequestDTO();
        request.setUrl("https://boards.greenhouse.io/acme/jobs/1");
        Job mapped = new Job();
        mapped.setDescription("Vaga de Java");

        when(jobRepository.existsByUrl(request.getUrl())).thenReturn(false);
        when(jobMapper.toEntity(request)).thenReturn(mapped);
        when(matchService.calculateScore(mapped)).thenReturn(75.0);
        when(jobRepository.saveAndFlush(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(jobMapper.toResponse(any())).thenReturn(new JobResponseDTO());

        jobService.create(request);

        ArgumentCaptor<Job> saved = ArgumentCaptor.forClass(Job.class);
        verify(jobRepository).saveAndFlush(saved.capture());
        assertThat(saved.getValue().getMatchScore()).isEqualTo(75.0);
    }

    @Test
    void findAllUsesTheExplicitMinScoreWhenGiven() {
        JobSearchParamsDTO params = new JobSearchParamsDTO(
                80, null, null, null, null, null, null, 0, 20, JobSortField.CREATED_AT, Sort.Direction.DESC
        );
        when(jobRepository.findFiltered(
                eq(80.0), anyBoolean(), any(), any(), any(), any(), any(), any(Pageable.class)
        )).thenReturn(emptyPage());

        jobService.findAll(params);

        verify(jobRepository).findFiltered(eq(80.0), anyBoolean(), any(), any(), any(), any(), any(), any());
        verify(matchRuleService, never()).getOrCreate();
    }

    @Test
    void findAllFallsBackToTheMatchRuleThresholdWhenMinScoreIsNotGiven() {
        JobSearchParamsDTO params = new JobSearchParamsDTO(
                null, null, null, null, null, null, null, 0, 20, JobSortField.CREATED_AT, Sort.Direction.DESC
        );
        MatchRuleResponseDTO matchRule = new MatchRuleResponseDTO();
        matchRule.setThresholdPercentage(50);
        when(matchRuleService.getOrCreate()).thenReturn(matchRule);
        when(jobRepository.findFiltered(
                anyDouble(), anyBoolean(), any(), any(), any(), any(), any(), any(Pageable.class)
        )).thenReturn(emptyPage());

        jobService.findAll(params);

        verify(jobRepository).findFiltered(eq(50.0), anyBoolean(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void recalculateScoresUpdatesEveryJobAndReportsHowMany() {
        Job jobA = new Job();
        Job jobB = new Job();
        when(jobRepository.findAll()).thenReturn(List.of(jobA, jobB));
        when(matchService.calculateScore(any())).thenReturn(42.0);

        var result = jobService.recalculateScores();

        assertThat(result.updated()).isEqualTo(2);
        assertThat(jobA.getMatchScore()).isEqualTo(42.0);
        assertThat(jobB.getMatchScore()).isEqualTo(42.0);
        verify(jobRepository).saveAll(List.of(jobA, jobB));
    }

    private Page<Job> emptyPage() {
        return new PageImpl<>(List.of());
    }
}
