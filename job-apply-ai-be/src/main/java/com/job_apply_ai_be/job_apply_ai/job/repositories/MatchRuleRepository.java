package com.job_apply_ai_be.job_apply_ai.job.repositories;

import com.job_apply_ai_be.job_apply_ai.job.entities.MatchRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface MatchRuleRepository extends JpaRepository<MatchRule, UUID> {
}
