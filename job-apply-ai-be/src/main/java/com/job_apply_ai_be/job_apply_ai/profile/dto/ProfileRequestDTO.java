package com.job_apply_ai_be.job_apply_ai.profile.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class ProfileRequestDTO {
    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email is not valid")
    private String email;

    private String headline;

    private String location;

    private String phone;

    private String linkedinUrl;

    private String githubUrl;

    private String portfolioUrl;

    @NotBlank(message = "Description is required")
    private String description;

    @NotEmpty(message = "At least one skill is required")
    private List<@NotBlank(message = "Skill cannot be blank") String> skills;

    /** @Valid faz a validacao descer para dentro de cada item da lista. */
    @NotEmpty(message = "At least one experience is required")
    @Valid
    private List<ExperienceRequestDTO> experiences;

    @NotEmpty(message = "At least one education is required")
    @Valid
    private List<EducationRequestDTO> educations;
}
