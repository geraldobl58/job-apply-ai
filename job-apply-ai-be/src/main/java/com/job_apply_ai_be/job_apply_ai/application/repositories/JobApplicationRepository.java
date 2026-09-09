package com.job_apply_ai_be.job_apply_ai.application.repositories;

import com.job_apply_ai_be.job_apply_ai.application.entities.JobApplication;
import com.job_apply_ai_be.job_apply_ai.application.entities.JobApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface JobApplicationRepository extends JpaRepository<JobApplication, UUID> {
    Optional<JobApplication> findByJobId(UUID jobId);

    // status == null usa o findAll(Pageable) que o JpaRepository ja devolve de graca (SPEC 11).
    Page<JobApplication> findByStatus(JobApplicationStatus status, Pageable pageable);
}
