package com.job_apply_ai_be.job_apply_ai.mockinterview.repositories;

import com.job_apply_ai_be.job_apply_ai.mockinterview.entities.MockInterviewSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MockInterviewSessionRepository extends JpaRepository<MockInterviewSession, UUID> {
    List<MockInterviewSession> findByJobIdOrderByCreatedAtDesc(UUID jobId);
}
