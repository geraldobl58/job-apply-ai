package com.job_apply_ai_be.job_apply_ai.job.services.impl;

import com.job_apply_ai_be.job_apply_ai.job.entities.Job;

public interface IMatchImpl {
    Double calculateScore(Job job);
}
