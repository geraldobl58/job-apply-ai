package com.job_apply_ai_be.job_apply_ai.profile.dto;

import com.job_apply_ai_be.job_apply_ai.common.enums.WorkMode;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Data
public class ExperienceResponseDTO {
    private UUID id;
    private String title;
    private String company;
    private String location;
    private WorkMode workMode;
    private LocalDate startDate;
    private LocalDate endDate;

    /** Campos derivados, calculados na entidade — o front nao precisa formatar nada. */
    private boolean current;
    private String duration;

    private List<String> responsibilities;
}
