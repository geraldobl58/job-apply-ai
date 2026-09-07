package com.job_apply_ai_be.job_apply_ai.profile.dto;

import com.job_apply_ai_be.job_apply_ai.common.enums.WorkMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class ExperienceRequestDTO {
    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Company is required")
    private String company;

    private String location;

    private WorkMode workMode;

    @NotNull(message = "Start date is required")
    @PastOrPresent(message = "Start date cannot be in the future")
    private LocalDate startDate;

    /** Nulo significa emprego atual. */
    @PastOrPresent(message = "End date cannot be in the future")
    private LocalDate endDate;

    @NotEmpty(message = "At least one responsibility is required")
    private List<@NotBlank(message = "Responsibility cannot be blank") String> responsibilities;
}
