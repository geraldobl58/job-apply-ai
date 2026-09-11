package com.job_apply_ai_be.job_apply_ai.mockinterview.services;

import com.job_apply_ai_be.job_apply_ai.common.exceptions.AiGenerationException;
import com.job_apply_ai_be.job_apply_ai.common.exceptions.InvalidStatusTransitionException;
import com.job_apply_ai_be.job_apply_ai.common.exceptions.NotFoundResourceException;
import com.job_apply_ai_be.job_apply_ai.job.entities.Job;
import com.job_apply_ai_be.job_apply_ai.job.repositories.JobRepository;
import com.job_apply_ai_be.job_apply_ai.mockinterview.dto.AnswerMockInterviewRequestDTO;
import com.job_apply_ai_be.job_apply_ai.mockinterview.dto.MockInterviewQuestionDTO;
import com.job_apply_ai_be.job_apply_ai.mockinterview.dto.MockInterviewSessionResponseDTO;
import com.job_apply_ai_be.job_apply_ai.mockinterview.entities.MockInterviewSession;
import com.job_apply_ai_be.job_apply_ai.mockinterview.entities.MockInterviewSessionStatus;
import com.job_apply_ai_be.job_apply_ai.mockinterview.mapper.IMockInterviewMapper;
import com.job_apply_ai_be.job_apply_ai.mockinterview.repositories.MockInterviewSessionRepository;
import com.job_apply_ai_be.job_apply_ai.mockinterview.services.impl.IMockInterviewGenerationImpl;
import com.job_apply_ai_be.job_apply_ai.mockinterview.services.impl.IMockInterviewImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MockInterviewService implements IMockInterviewImpl {

    private final MockInterviewSessionRepository mockInterviewSessionRepository;
    private final JobRepository jobRepository;
    private final IMockInterviewGenerationImpl mockInterviewGenerationService;
    private final IMockInterviewMapper mockInterviewMapper;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public MockInterviewSessionResponseDTO start(UUID jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new NotFoundResourceException("Job with id '" + jobId + "' not found"));

        List<String> questions = mockInterviewGenerationService.generateQuestions(job);
        List<MockInterviewQuestionDTO> items = questions.stream()
                .map(question -> new MockInterviewQuestionDTO(question, null, null))
                .toList();

        MockInterviewSession session = new MockInterviewSession();
        session.setJob(job);
        session.setStatus(MockInterviewSessionStatus.IN_PROGRESS);
        session.setQuestionsContent(serialize(items));

        return mockInterviewMapper.toResponse(mockInterviewSessionRepository.saveAndFlush(session));
    }

    @Override
    @Transactional
    public MockInterviewSessionResponseDTO answer(UUID sessionId, AnswerMockInterviewRequestDTO request) {
        MockInterviewSession session = findSessionOrThrow(sessionId);
        if (session.getStatus() != MockInterviewSessionStatus.IN_PROGRESS) {
            throw new InvalidStatusTransitionException(
                    "Cannot answer MockInterviewSession '" + sessionId + "' from status " + session.getStatus()
            );
        }

        List<MockInterviewQuestionDTO> questions = deserialize(session.getQuestionsContent());
        List<String> answers = request.answers();

        List<MockInterviewQuestionDTO> withAnswers = new ArrayList<>();
        for (int i = 0; i < questions.size(); i++) {
            withAnswers.add(new MockInterviewQuestionDTO(questions.get(i).question(), answers.get(i), null));
        }

        List<String> feedback = mockInterviewGenerationService.generateFeedback(withAnswers);

        List<MockInterviewQuestionDTO> completed = new ArrayList<>();
        for (int i = 0; i < withAnswers.size(); i++) {
            completed.add(new MockInterviewQuestionDTO(
                    withAnswers.get(i).question(),
                    withAnswers.get(i).answer(),
                    feedback.get(i)
            ));
        }

        session.setQuestionsContent(serialize(completed));
        session.setStatus(MockInterviewSessionStatus.COMPLETED);

        return mockInterviewMapper.toResponse(mockInterviewSessionRepository.saveAndFlush(session));
    }

    @Override
    @Transactional(readOnly = true)
    public MockInterviewSessionResponseDTO findById(UUID sessionId) {
        return mockInterviewMapper.toResponse(findSessionOrThrow(sessionId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MockInterviewSessionResponseDTO> findByJobId(UUID jobId) {
        return mockInterviewSessionRepository.findByJobIdOrderByCreatedAtDesc(jobId).stream()
                .map(mockInterviewMapper::toResponse)
                .toList();
    }

    private MockInterviewSession findSessionOrThrow(UUID sessionId) {
        return mockInterviewSessionRepository.findById(sessionId)
                .orElseThrow(() -> new NotFoundResourceException(
                        "MockInterviewSession with id '" + sessionId + "' not found"
                ));
    }

    private String serialize(List<MockInterviewQuestionDTO> items) {
        try {
            return objectMapper.writeValueAsString(items);
        } catch (JacksonException ex) {
            throw new AiGenerationException("Falha ao serializar a sessao de mock interview: " + ex.getMessage());
        }
    }

    private List<MockInterviewQuestionDTO> deserialize(String json) {
        try {
            return Arrays.asList(objectMapper.readValue(json, MockInterviewQuestionDTO[].class));
        } catch (JacksonException ex) {
            throw new AiGenerationException("Sessao de mock interview salva em formato invalido: " + ex.getMessage());
        }
    }
}
