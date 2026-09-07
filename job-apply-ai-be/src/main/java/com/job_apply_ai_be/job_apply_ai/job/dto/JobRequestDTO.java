package com.job_apply_ai_be.job_apply_ai.job.dto;

import com.job_apply_ai_be.job_apply_ai.common.enums.JobSource;
import com.job_apply_ai_be.job_apply_ai.common.enums.WorkMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDate;

@Data
public class JobRequestDTO {
    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Company is required")
    private String company;

    @NotBlank(message = "Description is required")
    private String description;

    @NotBlank(message = "URL is required")
    @URL(message = "URL is not valid")
    private String url;

    @NotNull(message = "Source is required")
    private JobSource source;

    private String externalId;

    private String location;

    private WorkMode workMode;

    @PastOrPresent(message = "Posted date cannot be in the future")
    private LocalDate postedAt;
}
