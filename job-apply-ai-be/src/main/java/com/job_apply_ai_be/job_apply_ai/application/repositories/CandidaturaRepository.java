package com.job_apply_ai_be.job_apply_ai.application.repositories;

import com.job_apply_ai_be.job_apply_ai.application.entities.Candidatura;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CandidaturaRepository extends JpaRepository<Candidatura, UUID> {
    Optional<Candidatura> findByJobId(UUID jobId);
}
