package com.job_apply_ai_be.job_apply_ai.application.dto;

import java.util.List;

/** startDate/endDate como String (formato "MM/yyyy") — a IA pode devolver "Present"/"Atual" no endDate. */
public record ResumeExperienceDTO(
        String title,
        String company,
        String startDate,
        String endDate,
        List<String> bullets
) {
}
